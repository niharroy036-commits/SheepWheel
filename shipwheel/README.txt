SHIP WHEEL MOD  (Fabric, Minecraft 1.20.1, Java 17)

HOW IT WORKS IN-GAME
 1. Craft the Ship Wheel (sticks + planks + 1 iron ingot, 3x3 ring) or take it from the Creative "Functional Blocks" tab.
 2. Place it on the SIDE of any block of your ship. That block is the anchor.
 3. Right-click the wheel: every block connected to the anchor moves 1 block in the direction you are looking
    (look up/down to go up/down). Blocks, chests and everyone standing on the ship move with it.
 4. Break the wheel and the ship can't be moved anymore.
 Note: if the ship touches the ground / is bigger than 2048 blocks it will refuse to move.

HOW TO BUILD THE .JAR
 - Install JDK 17 and Gradle 8.5+  (or open this folder in IntelliJ IDEA - it sets everything up).
 - In this folder run:   gradle wrapper      (once)
                         ./gradlew build      (Windows: gradlew.bat build)
 - The mod is created in build/libs/shipwheel-1.0.0.jar  (NOT the -sources one).
 - Put it in your .minecraft/mods folder together with Fabric Loader 0.15+ and Fabric API for 1.20.1.

BUILD ONLINE WITH GITHUB (no install needed)
 1. Make a free account at github.com and create a new repository (+ > New repository).
 2. Click "uploading an existing file" and drag in everything INSIDE the shipwheel folder
    (including the .github folder), then Commit.
 3. Open the "Actions" tab, wait for "Build mod" to finish (green tick, ~3-5 min).
 4. Click the run, scroll down to "Artifacts", download shipwheel-jar, unzip it: that is your mod jar.
