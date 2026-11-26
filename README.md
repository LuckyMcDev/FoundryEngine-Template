# FoundryEngine Test Bundle

This bundle runs side-aware smoke tests against FoundryEngine's documented Groovy APIs. Each `*FeatureTest.groovy` file owns one feature area and executes its checks from `onLoad()`. Results are written to the game log as `[TestBundle] PASS`, `[TestBundle] FAIL`, or `[TestBundle] SKIP` when an optional module is disabled; `UNLOADED` entries confirm the bundle lifecycle reached `onUnload()`.

The checks cover bundle discovery and scripting, item and block builders, recipes, tags, sounds, particles, block entities and menus, event subscriptions, spatial areas, dialogues, progression stages, cutscenes, runtime worlds, waypoints, game sessions, the editor, post-processing, and UI widgets. Area manager entries and dialogue trees used in tests are removed after their checks. Runtime-world coverage creates a uniquely named temporary dimension and queues its deletion immediately.

Run the game with the bundle installed and inspect the log for failures. Registry content is created by the test bundle and requires a game restart after changes; bundle reload alone does not re-register it.

Custom packet registration is Java-extension-only, so this bundle cannot exercise it. Rendering, input, event delivery, and actual gameplay integration still require in-game manual checks; a passing model or manager check does not claim those end-to-end paths passed.