package com.shipwheel;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Finds every block connected to the anchor block (face-to-face, flood fill) and shifts the
 * whole group one block in a direction, together with block entities (chests etc.) and
 * the entities standing on it.
 */
public final class ShipMover {
    public static final int MAX_BLOCKS = 2048;

    // notify clients, force the state, and flag as "moved" so nothing pops off / drops items
    private static final int FLAGS = Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.MOVED;

    public record Result(boolean ok, String message) {}

    private ShipMover() {}

    public static Result move(ServerWorld world, BlockPos anchor, Direction dir) {
        // 1) flood fill: everything touching the anchor block becomes part of the ship
        Set<BlockPos> ship = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        ship.add(anchor);
        queue.add(anchor);

        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.offset(d);
                if (ship.contains(n)) continue;
                BlockState s = world.getBlockState(n);
                if (s.isAir() || s.getBlock() instanceof FluidBlock) continue;
                if (s.getHardness(world, n) < 0) {
                    return new Result(false, "Ship is touching an unbreakable block.");
                }
                ship.add(n);
                if (ship.size() > MAX_BLOCKS) {
                    return new Result(false, "Too big or attached to the ground (max " + MAX_BLOCKS + " blocks).");
                }
                queue.add(n);
            }
        }

        // 2) check that the destination is free
        for (BlockPos p : ship) {
            BlockPos t = p.offset(dir);
            if (ship.contains(t)) continue;
            if (world.isOutOfHeightLimit(t)) {
                return new Result(false, "Can't move any further that way.");
            }
            BlockState ts = world.getBlockState(t);
            if (!ts.isAir() && !ts.isReplaceable() && !(ts.getBlock() instanceof FluidBlock)) {
                return new Result(false, "Something is blocking the way!");
            }
        }

        // 3) capture everything we need before touching the world
        Map<BlockPos, BlockState> states = new HashMap<>();
        Map<BlockPos, NbtCompound> blockEntities = new HashMap<>();
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : ship) {
            states.put(p, world.getBlockState(p));
            BlockEntity be = world.getBlockEntity(p);
            if (be != null) {
                blockEntities.put(p, be.createNbtWithIdentifyingData());
            }
            minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
            minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
            minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
        }

        Box area = new Box(minX - 0.5, minY - 0.5, minZ - 0.5, maxX + 1.5, maxY + 3, maxZ + 1.5);
        List<Entity> riders = new ArrayList<>(world.getOtherEntities(null, area, e -> {
            BlockPos bp = e.getBlockPos();
            return ship.contains(bp) || ship.contains(bp.down()) || ship.contains(bp.up());
        }));

        // 4) remove the old blocks
        for (BlockPos p : ship) {
            world.removeBlockEntity(p);
        }
        for (BlockPos p : ship) {
            world.setBlockState(p, Blocks.AIR.getDefaultState(), FLAGS);
        }

        // 5) place them one block further
        Set<BlockPos> newPositions = new HashSet<>();
        for (Map.Entry<BlockPos, BlockState> e : states.entrySet()) {
            BlockPos t = e.getKey().offset(dir);
            newPositions.add(t);
            world.setBlockState(t, e.getValue(), FLAGS);
        }
        for (Map.Entry<BlockPos, NbtCompound> e : blockEntities.entrySet()) {
            BlockPos t = e.getKey().offset(dir);
            BlockEntity be = world.getBlockEntity(t);
            if (be != null) {
                be.readNbt(e.getValue());
                be.markDirty();
            }
        }

        // 6) let water etc. flow into the space the ship left behind
        for (BlockPos p : ship) {
            if (!newPositions.contains(p)) {
                world.updateNeighbors(p, Blocks.AIR);
            }
        }

        // 7) carry the passengers
        for (Entity e : riders) {
            Vec3d np = e.getPos().add(dir.getOffsetX(), dir.getOffsetY(), dir.getOffsetZ());
            if (e instanceof ServerPlayerEntity sp) {
                sp.networkHandler.requestTeleport(np.x, np.y, np.z, sp.getYaw(), sp.getPitch());
            } else {
                e.refreshPositionAfterTeleport(np);
            }
        }

        world.playSound(null, anchor.offset(dir), SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 1.0f, 0.8f);
        return new Result(true, "Sailing " + dir.getName() + " (" + ship.size() + " blocks)");
    }
}
