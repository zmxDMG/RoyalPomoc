<div align="center">

[![Release](https://img.shields.io/github/v/release/zmxDMG/RoyalPomoc?label=Download)](https://github.com/zmxDMG/RoyalPomoc/releases/latest)
[![Paper](https://img.shields.io/badge/Paper-26.2-2ea44f)](https://papermc.io)
[![License](https://img.shields.io/badge/License-All_Rights_Reserved-red)](LICENSE)

</div>

# RoyalPomoc

Simple help menu (`/pomoc`, `/help`) as a chest GUI, configured in yml files.

<img src="assets/menu.png" width="345"> <img src="assets/hover.png" width="408"> <img src="assets/commands.png" width="355">

## 🔻 Download

Grab the jar from [Releases](https://github.com/zmxDMG/RoyalPomoc/releases/latest) and put it in `plugins/`. Needs Paper 26.2 and Java 25.

## ⚙️ Config

Every file in `plugins/RoyalPomoc/menus/` is a menu, open it with `/pomoc <file name>`.

```yaml
title: "<dark_gray>Server help"
rows: 3
filler: BLACK_STAINED_GLASS_PANE

items:
  commands:
    slot: 11
    material: BOOK
    name: "<yellow>Commands"
    lore:
      - "<gray>The most useful commands"
    actions:
      - "[sound] minecraft:ui.button.click"
      - "[menu] commands"
  me:
    slot: 13
    head: "%player%"
    name: "<gold>Hi <player>!"
```

Actions: `[menu]`, `[back]`, `[close]`, `[player]`, `[console]`, `[message]`, `[sound]`.<br>
Reload with `/pomoc reload`. `/pomoc <menu> <player>` opens a menu for someone else (console, NPCs), needs `pomoc.others`.

## 🛠 Building

```shell
mvn package
```

---

_Uses [bStats](https://bstats.org/plugin/bukkit/RoyalPomoc/36120), can be turned off in config.yml. All rights reserved, see [LICENSE](LICENSE)._
