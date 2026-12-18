# Homes

A homes module for [ShaCore](https://github.com/brandonlea/ShaCore). Players set homes where they stand, then get back to them with a command or a menu. Give ranks different home limits with permissions.

## Features

- `/home` to teleport, with tab completion for your own homes
- A paginated menu: left-click to teleport, shift-right-click to delete, with a confirm screen
- Home limits by permission, such as `homes.limit.5` for a VIP rank
- An icon for each home, set from the item in your hand
- A teleport delay that cancels on moving or taking damage, with a bypass permission
- Worlds where homes can't be set
- Every message and the menu text are editable in `config.yml`
- `%home_count%` and `%home_limit%` placeholders for ShaCore menus

## Installing

1. Install [ShaCore](https://github.com/brandonlea/ShaCore/releases) 1.0.0 or newer in your `plugins` folder.
2. Put `Homes-1.0.0.jar` in `plugins/ShaCore/modules/`. **Not** in `plugins/`.
3. Restart the server.

If another plugin such as EssentialsX also has `/home`, use `/homes:home` for this one.

## Commands

All of these need `homes.use`, which every player has by default.

| Command | Description |
|---|---|
| `/home [name]` | Teleports to a home. With no name, it goes to your only home, or opens the menu if you have several |
| `/homes` | Opens the homes menu |
| `/sethome [name]` | Sets a home where you stand, or moves an existing one. With no name, it's called `home` |
| `/delhome <name>` | Deletes a home |
| `/sethomeicon <name>` | Uses the type of item in your hand as the home's menu icon |

## Permissions

| Permission | Default | Description |
|---|---|---|
| `homes.use` | Everyone | Use every homes command |
| `homes.limit.<number>` | Nobody | How many homes the player can have. The highest one counts |
| `homes.limit.unlimited` | Operators | No limit |
| `homes.delay.bypass` | Operators | Teleports instantly, skipping the delay |

Players without a limit permission get `homes.default-limit` from the config. Lowering a limit never deletes homes. The player keeps them, but can't set new ones until they're under the limit.

## Config

`plugins/ShaCore/modules/Homes/config.yml`:

| Setting | Default | Meaning |
|---|---|---|
| `homes.default-limit` | `1` | Homes for players without a limit permission |
| `homes.default-name` | `home` | The name `/sethome` uses with no name |
| `homes.disabled-worlds` | `[]` | Worlds where homes can't be set |
| `teleport.delay` | `3` | Seconds before teleporting. `0` teleports instantly |
| `teleport.cancel-on-move` | `true` | Cancels the teleport if the player moves to another block |
| `teleport.cancel-on-damage` | `true` | Cancels the teleport if the player takes damage |
| `teleport.sound` | `entity.enderman.teleport` | The sound played on arrival. Leave empty for none |
| `menu.title`, `menu.rows` | `&8Your homes`, `4` | The menu's title and size, from 2 to 6 rows |
| `menu.default-icon` | `RED_BED` | The icon for homes without their own |

Menu names and lore can use `{home}`, `{world}`, `{x}`, `{y}` and `{z}`. All messages are under `messages:`.

Homes are saved in each player's own ShaCore file, `plugins/ShaCore/players/<uuid>.yml`.

## Building

```bash
mvn package
```

This runs the tests and creates the jar in `target/`. To build against a local copy of ShaCore instead of JitPack, run `mvn install` in the ShaCore folder, then `mvn package -Plocal`.

## License

[MIT](LICENSE)
