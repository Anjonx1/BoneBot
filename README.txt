BONEBOT — Fabric client mod starter for Minecraft Java 1.21.11
===============================================================

REQUIREMENTS
- Minecraft Java 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API 0.141.6+1.21.11
- Java 21 (for building)

IMPORTANT LIMITATION
This project is a buildable starter, not a finished server-specific bot yet.
Your Python script uses pixel coordinates. A Fabric mod uses menu slot IDs.
The shop menu layout and DropAll implementation are controlled by your server/
plugins, so those IDs cannot be inferred from the Python coordinates.

The code currently:
- Registers F6 Start and F7 Stop.
- Sends /shop mobdrops.
- Has a timed shop workflow with configurable slot IDs.
- Stops safely when the server-specific DropAll control is reached.

TO CONFIGURE
Open:
src/main/java/dev/bonebot/BoneBotClient.java

Set:
BONE_CATEGORY_SLOT = -1;
BUY_MORE_SLOT = -1;
BUY_36_STACKS_SLOT = -1;

Replace -1 with the actual slot indices for your server's shop GUI.
The DropAll control also needs its actual slot/button action. Do not guess it.

BUILD ON WINDOWS
1. Install JDK 21.
2. Install Gradle 8.14+ (or open the folder in IntelliJ IDEA and use its Gradle support).
3. Open CMD in this folder.
4. Run:
   gradle build
5. The mod jar will be in:
   build/libs/

INSTALL
Copy the built bonebot-1.0.0.jar into:
%appdata%\.minecraft\mods

Also install Fabric API 0.141.6+1.21.11 in the same mods folder.

CONTROLS
F6 = Start
F7 = Stop

ESC is deliberately not overridden; use F7 to stop so normal Minecraft ESC menus still work.

NEXT STEP TO FINISH THE SERVER-SPECIFIC AUTOMATION
Provide screenshots of:
1. The /shop mobdrops menu.
2. The Bone category page.
3. The Buy More page.
4. The inventory screen showing DropAll.

With those screenshots, the exact menu slot IDs and DropAll action can be identified and added.
