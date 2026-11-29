# Scannable TFC Compat

Adds a **Fuel Scanner** to [Scannable](https://github.com/MightyPirates/Scannable).
It behaves like the regular scanner — same modules, ranges, sounds, cooldowns
and scan rendering — but instead of energy it consumes fuel from a dedicated
fuel slot in its container UI (Shift + right click).

## Configuration

Common config (`config/scannable_tfc_compat-common.toml`):

| Key | Default | Description |
| --- | --- | --- |
| `fuelPerScan` | `1` | Fuel items consumed by one scan (1-64). |
| `fuelItems` | `[]` | Item IDs accepted as fuel. |
| `fuelItemTags` | `["minecraft:coals"]` | Item tags accepted as fuel. |

TFC overrides `minecraft:coals` with its own coal items, so TFC coals work out
of the box. Add for example `tfc:firepit_fuel` or `tfc:peat` to `fuelItemTags`
if you want other TFC fuels to work too. Creative mode does not consume fuel,
matching Scannable's behaviour.

The fuel scanner has five active module slots (Scannable's scanner has three)
and its fuel slot sits on a third row, below the module rows.

## Downward Scan Module

A modifier module that lowers the lower boundary of the scanned area by
`downwardScanDepth` (default `30`) blocks per installed copy. It can be used in
the fuel scanner and in Scannable's own scanner, and applies to block scans as
well as entity scans.

Because Scannable's scan area is a sphere, the extension keeps that round shape:
the lowest point of the scanned area drops by the configured depth per module
and tapers back to the normal radius towards the sides.

| Key | Default | Description |
| --- | --- | --- |
| `downwardScanDepth` | `30` | Blocks the lower boundary is lowered per module (0-512). |

## Implementation notes

The downward extension is implemented with mixins into Scannable's block and
entity scan result providers (`scannable_tfc_compat.mixins.json`). The container
background `textures/gui/container/fuel_scanner.png` is derived from Scannable's
scanner texture (MIT) with one extra slot row.
