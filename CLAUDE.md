# Strait of Hormuz — Project Guide

## What this is

A 2D top-down arcade game for Android. The player defends a naval chokepoint:
shoot down incoming drones, clear sea mines, and hold territory.

- **Engine:** Godot 4.x
- **Language:** GDScript (no C#, no GDExtension)
- **Target:** Android phone, portrait orientation, touch input only
- **Renderer:** Mobile (not Forward+)
- **Scope:** Solo hobby project. Ship something playable over something perfect.

## Build order

Mechanics land in this order. Do not start a later one until the earlier one is
playable end-to-end:

1. **Drone defense** — waves spawn, player aims and shoots, difficulty ramps, game over screen
2. **Mine clearing** — stationary hazards, proximity damage, sonar sweep to reveal them
3. **Territory map** — meta layer that consumes results from 1 and 2

## Commands

```bash
# Run the main scene
godot --path . 

# Run a specific scene
godot --path . scenes/main.tscn

# Headless script check (fast syntax/parse validation)
godot --headless --path . --quit

# Export a debug APK (requires export preset named "Android")
godot --headless --path . --export-debug "Android" build/game.apk
```

## Directory layout

```
scenes/        # .tscn files
scripts/       # .gd files, mirrors scenes/ structure
assets/
  sprites/
  audio/
  fonts/
export_presets.cfg
project.godot
```

One script per scene, same name, mirrored path. `scenes/enemies/drone.tscn`
pairs with `scripts/enemies/drone.gd`.

## Code conventions

- Files and directories: `snake_case`. Node names in the scene tree: `PascalCase`.
- **Always use static typing.** `var speed: float = 200.0`, not `var speed = 200.0`.
  Typed GDScript is meaningfully faster and catches errors at parse time.
- Signals for anything crossing a scene boundary. Never reach up the tree with
  `get_parent().get_parent()` — that breaks the moment a scene is reused.
- Export tunable values so they're editable in the inspector:
  `@export var fire_rate: float = 0.25`
- Constants for anything that appears twice. No magic numbers in logic.
- Comments explain *why*, not *what*. Skip comments that restate the code.

## Godot 4 gotchas — check these before writing code

- This is **Godot 4**, not 3. `instance()` is now `instantiate()`. `KinematicBody2D`
  is now `CharacterBody2D`. `yield` is now `await`. Signal connection is
  `sig.connect(callable)`, not `connect("sig", self, "method")`.
- Movement goes in `_physics_process(delta)`, never `_process(delta)`.
- `CharacterBody2D` uses the `velocity` property plus `move_and_slide()` with no
  arguments.
- Always `queue_free()`, never `free()`.
- Bullets and particles must free themselves when offscreen — use
  `VisibleOnScreenNotifier2D`. Leaked nodes are the #1 cause of mobile frame drops.
- Preload scenes at the top of the file with `const Drone = preload(...)`, not
  inside a spawn function.

## Mobile-specific rules

- **Touch input only.** No keyboard, no mouse-button assumptions. Use
  `InputEventScreenTouch` and `InputEventScreenDrag`, or map actions in the input
  map so both work in the editor.
- Tap targets: minimum 48x48 dp. Thumbs are imprecise.
- Nothing critical in the bottom center — that's where the gesture bar sits.
- Object pooling for bullets and enemies once spawn counts go above ~20.
- Test at 60fps on a mid-range device, not just in the editor.

## How to help me

- **Small, working increments.** One feature per change. I would rather have a
  janky thing that runs than an elegant thing that doesn't.
- When adding a system, write the minimum version first. Ask before adding
  configuration, abstraction layers, or "we might need this later" hooks.
- If a Godot 4 API detail is uncertain, check the docs rather than guessing.
  Godot 3 answers are everywhere online and they will not work here.
- Explain new Godot concepts briefly when they come up — I'm learning the engine
  as I go.
- Don't refactor working code unless I ask.
