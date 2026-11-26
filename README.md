# FoundryEngine Test Bundle

This bundle runs side-aware smoke tests against FoundryEngine's documented Groovy APIs. Each `*FeatureTest.groovy` file owns one feature area and executes its checks from `onLoad()`. Results are written to the game log as `[TestBundle] PASS`, `[TestBundle] FAIL`, or `[TestBundle] SKIP` when an optional module is disabled; `UNLOADED` entries confirm the bundle lifecycle reached `onUnload()`.

The checks cover bundle discovery and scripting, item and block builders, recipes, tags, sounds, particles, block entities and menus, event subscriptions, spatial areas, dialogues, progression stages, cutscenes, runtime worlds, waypoints, game sessions, the editor, post-processing, and UI widgets. Area manager entries and dialogue trees used in tests are removed after their checks. Runtime-world coverage creates a uniquely named temporary dimension and queues its deletion immediately.

In a world, the client displays a `TestBundle Environment`