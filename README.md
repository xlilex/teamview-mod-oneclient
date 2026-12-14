# TeamView (Forge 1.8.9)

## Build the jar
Option A (easiest): push this folder to a GitHub repo -> Actions tab -> "Build TeamView"
-> download the `TeamView-jar` artifact (use the file WITHOUT "-sources").

Option B (local): JDK 8 + Gradle 2.14.1, then
    gradle setupDecompWorkspace build
Jar ends up in build/libs/. Drop it in .minecraft/mods with Forge 1.8.9 (11.15.1.2318).

## Config  (config/teamview.cfg, reload in-game with /tv reload)
  arrowColor            hex RRGGBB, or "auto"
  arrowSize / arrowEnabled
  detectByArmorColor    match dyed leather armor color to yours
  armorColorTolerance   0 = exact match
  detectByScoreboardTeam / detectByNameColor
  showNametags / showHud

## Commands (/tv)
  add <p> | remove <p> | list | clear | auto | tags | hud | reload
