# Changelog

## [Unreleased]

## [0.1.1] - 2026-11-30

### Added

- Plugin recommendations: the IDE suggests the Crossly plugin in projects that depend on a Crossly npm package (`@crossly/sdk`, `@crossly/mcp`, `@crossly/cli`, `@crossly/embed`, the React/Vue/Next/Nuxt/Svelte/Angular/React Native components and the buyer packages) or the `crossly` / `crossly-buyer` Python packages.

## [0.1.0] - 2026-11-30

### Added

- JSON Schema validation, completion and quick documentation for `*.crossly-recipe.json`, `*.crossly-recipes.json`, `crossly-recipes/recipes/**` and `*.crossly-workflow.json`, from schemas bundled in the plugin (works offline).
- "Did you mean" inspection with quick fixes for mistyped trigger, condition and action types, config keys and recipe keys.
- Live templates: `crossly-recipe`, `crossly-recipe-condition`, `crossly-bundle`, `crossly-trigger`, `crossly-condition`, `crossly-action`.
- Tools | Crossly: Open Crossly Docs, Create API Token, Add Crossly MCP Server (config for JetBrains AI Assistant).

[Unreleased]: https://github.com/crossly-dev/crossly-jetbrains/compare/v0.1.1...HEAD
[0.1.1]: https://github.com/crossly-dev/crossly-jetbrains/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/crossly-dev/crossly-jetbrains/commits/v0.1.0
