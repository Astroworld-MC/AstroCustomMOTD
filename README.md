# AstroCustomMOTD

Custom server list MOTD plugin for Paper 1.20+ servers. Supports random MOTD rotation, hex colors, placeholders, and a maintenance mode toggle.

## Features

- Multiple MOTDs with random rotation on server list ping
- Hex color support (`&#RRGGBB`) and standard `&` color codes
- `%online%` and `%max%` placeholders
- Maintenance mode with dedicated MOTD
- Toggle maintenance from in-game or config
- Hot-reload without restart

## Installation

1. Download `AstroCustomMOTD-1.0.0.jar`
2. Drop the JAR into your server's `plugins/` folder
3. Restart the server
4. Edit `plugins/AstroCustomMOTD/config.yml` to add your MOTDs

## Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/motd reload` | Reload the MOTD config | `astromotd.reload` |
| `/motd maintenance` | Toggle maintenance mode | `astromotd.maintenance` |

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `astromotd.reload` | Allows reloading MOTD config | OP |
| `astromotd.maintenance` | Allows toggling maintenance mode | OP |

## Configuration

```yaml
# List of MOTDs - randomly selected on each ping
motds:
  - "&a&lAstroworld &7- &fEconomy Survival\n&7%online%/%max% players online"
  - "&b&lAstroworld &7- &fJoin the adventure!\n&eNew season now live!"

# MOTD shown during maintenance
maintenance-motd: "&c&l[MAINTENANCE] &fAstroworld\n&7We'll be back shortly!"

# Maintenance mode toggle
maintenance-enabled: false
```

## Links

Built by [Astroworld](https://astroworldmc.com) - Minecraft Economy Survival Server

Need hosting? Try [Astroworld Hosting](https://hosting.astroworldmc.com)

## License

MIT License
