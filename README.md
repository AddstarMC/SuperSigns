# SuperSigns

Builds large text signs out of blocks in the world, using block fonts. Signs can be named and saved, edited later, animated with transition effects, and driven by simple scripts.

Requires Paper 1.21.4 or newer and Java 21.

## Commands

The root command is `/signmaker`, with the aliases `/supersigns` and `/ssigns`. Run `/signmaker help` in game for the same list.

| Command | Who can use it | Permission | What it does |
|---|---|---|---|
| `/signmaker write <font> <justification> <material> <text>` (alias `writetext`) | Players | `signmaker.write` | Writes text at your location without saving it as a sign. |
| `/signmaker undo` | Players | `signmaker.undo` | Undoes your last `write` or `create`. |
| `/signmaker create <name> <justification> [<font> <material> <text>]` | Players | `signmaker.create` | Creates a named sign at your location. Font, material and text are optional and can be set later. |
| `/signmaker remove <name>` | Players | `signmaker.remove` | Removes a named sign. |
| `/signmaker text <name> <text>` | Anyone | `signmaker.set.text` | Sets the text on a sign. |
| `/signmaker font <name> <font>` | Anyone | `signmaker.set.font` | Sets the font of a sign. |
| `/signmaker justification <name> <justification>` (alias `align`) | Anyone | `signmaker.set.justification` | Sets the justification of a sign. |
| `/signmaker material <name> <material>` | Anyone | `signmaker.set.material` | Sets the block material of a sign. |
| `/signmaker redraw <name>` | Anyone | `signmaker.redraw` | Redraws a sign in the world. |
| `/signmaker change <name> <effect> <speed> <text>` (aliases `changetext`, `transition`) | Anyone | `signmaker.transition` | Changes the text using a transition effect. Speed is the number of ticks between steps, so lower is faster (minimum 1). |
| `/signmaker cancel <name>` | Players | `signmaker.transition` | Cancels a running transition. |
| `/signmaker fonts` | Anyone | `signmaker.list.fonts` | Lists the available fonts and their heights. |
| `/signmaker play <file>` | Anyone | `signmaker.play` | Runs a script from `plugins/SuperSigns/scripts/`. |
| `/signmaker help` | Anyone | none | Shows the command list. |

"Anyone" means players, the console and command blocks.

- Justification: `Left`, `Center` or `Right`.
- Transition effects: `None`, `ScrollDown`, `ScrollUp`, `CoverDown`, `CoverUp`, `RevealDown`, `RevealUp`.
- Material: a full, solid block that isn't affected by gravity.
- In sign text, `&v` starts a new line.

## Permissions

All permissions default to op.

| Permission | Grants |
|---|---|
| `signmaker.*` | Every permission below. |
| `signmaker.write` | `write`, and also `signmaker.undo`. |
| `signmaker.undo` | `undo`. |
| `signmaker.create` | `create`, and also `signmaker.undo`. |
| `signmaker.remove` | `remove`. |
| `signmaker.set.text` | `text`. |
| `signmaker.set.font` | `font`. |
| `signmaker.set.justification` | `justification`. |
| `signmaker.set.material` | `material`. |
| `signmaker.redraw` | `redraw`. |
| `signmaker.transition` | `change` and `cancel`. |
| `signmaker.list.fonts` | `fonts`. |
| `signmaker.play` | `play`. |

## Configuration and data files

There is no `config.yml`. The plugin uses three folders in `plugins/SuperSigns/`:

- `signs/` holds one file per named sign. These are written by the commands, not edited by hand.
- `fonts/` holds custom fonts. A custom font with the same name as a built-in one replaces it. Fonts load at startup.
- `scripts/` holds scripts for `/signmaker play`.

### Fonts

The built-in fonts are `Small`, `Hive` and `BlocksType` (see `src/main/resources/fonts/`). A font file starts with `<name>|<height>`, followed by one block per character. Each block is a header line of the characters it covers and their width (for example `Aa|3`), then the rows of the character.

### Scripts

A script is a text file run line by line:

- Lines starting with `#` are comments, and blank lines are ignored.
- `@<milliseconds>` starts a new group of actions that runs that long after the previous group.
- `<sign> text <text>` sets the text, and `<sign> change <effect> <speed> <text>` changes it with a transition.
- `<sign> clear` clears the sign, and `<sign> draw` redraws it.
- `<sign> font <font>`, `<sign> material <material>` and `<sign> align <justification>` change the sign's settings.
- `exec <command>` runs a console command.
- A line ending in `\` continues onto the next line.

## Integrations

ColorMatch uses SuperSigns, when it's installed, to show the colour name for each round. It updates signs named `colormatch_<minigame><number>`, starting from 1, up to the "Super Sign Count" set in the game's ColorMatch settings.

## Building

```
mvn clean package
```

Jenkins sets the build number with `-Dbuild.number=<n>`, which makes the plugin version `1.2.0-SNAPSHOT-<n>`.
