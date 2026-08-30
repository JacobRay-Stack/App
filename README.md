# Strait of Hormuz

A 2D top-down arcade game for Android. You defend a naval chokepoint: shoot down
incoming drones, clear sea mines, and hold territory.

- **Engine:** Godot 4.x
- **Language:** GDScript
- **Target:** Android phone, portrait, touch input only

## Build order

1. **Drone defense** — waves spawn, player aims and shoots, difficulty ramps, game over screen
2. **Mine clearing** — stationary hazards, proximity damage, sonar sweep to reveal them
3. **Territory map** — meta layer that consumes results from 1 and 2

Each step ships playable end-to-end before the next one starts.

## Running it

```bash
godot --path .                              # run the main scene
godot --headless --path . --quit            # fast parse check
```

`export_presets.cfg` is intentionally untracked — it can contain keystore paths
and signing passwords. Create your own via **Project → Export** in the editor,
naming the Android preset `Android`.

See [CLAUDE.md](CLAUDE.md) for the full project guide and code conventions.
