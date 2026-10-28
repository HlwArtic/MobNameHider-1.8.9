# Mob Name Hider (Forge 1.8.9)

Client-side Forge mod that hides the name tags of the mobs you choose.
Works with OptiFine. Nothing is sent to the server.

## Using it
* `/mobnames` (aliases `/mnh`, `/mobnamehider`) opens the settings screen.
* Rules decide whose name is hidden. Three kinds:
  * **Type** - an entity id: `Zombie`, `Creeper`, `Villager`, `ArmorStand`, `Player`, ...
  * **Name** - the name contains some text (colour codes are ignored), e.g. `Lv`
  * **Regex** - the name matches a regular expression, e.g. `^\[Lv\d+\]`
* Add rules by typing in the box, with **Add looked-at** (mob under your crosshair),
  or with **Nearby...** (pick from what is loaded around you).
* Click a rule's ON/OFF, its kind, `Aa` (match case) or `X` (remove). Mouse wheel scrolls.

Settings in the screen: master switch, mode (hide listed / hide all but listed),
apply to players / armor stands / other mobs, only custom-named, min and max distance.
Two optional key bindings (Options > Controls > Mob Name Hider): toggle, open menu.

Many servers draw mob names and health bars as *armor stands* above the mob,
so use a **Name** or **Regex** rule for those (the Nearby > Names tab shows them).

## Commands
    /mobnames                       open the GUI
    /mobnames toggle | on | off
    /mobnames list
    /mobnames add type Zombie
    /mobnames add name Lv
    /mobnames add regex ^\[Lv\d+\]
    /mobnames addlook               add the type of the mob under your crosshair
    /mobnames remove <number>       number from /mobnames list
    /mobnames clear | reload

## Config file
`.minecraft/config/mobnamehider.json` (created on first start, editable by hand, `/mobnames reload` re-reads it).

## Building the jar
Needs JDK 8 and Gradle 2.14.1 (ForgeGradle 2.1 does not work with newer Gradle).

    gradle setupDecompWorkspace
    gradle build

The finished mod is `build/libs/MobNameHider-1.0.0.jar` (not the `-sources` jar).
Drop it in `.minecraft/mods` next to Forge 1.8.9 (11.15.1.2318) and OptiFine.
