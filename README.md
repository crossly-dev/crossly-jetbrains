# Crossly for JetBrains IDEs

[![build](https://github.com/crossly-dev/crossly-jetbrains/actions/workflows/build.yml/badge.svg)](https://github.com/crossly-dev/crossly-jetbrains/actions/workflows/build.yml) [![release](https://github.com/crossly-dev/crossly-jetbrains/actions/workflows/release.yml/badge.svg)](https://github.com/crossly-dev/crossly-jetbrains/actions/workflows/release.yml) [![license](https://img.shields.io/badge/license-MIT-blue)](https://github.com/crossly-dev/crossly-jetbrains/blob/main/LICENSE)

The [Crossly](https://crossly.net) plugin for IntelliJ IDEA, WebStorm, PyCharm, GoLand, PhpStorm, Rider, RubyMine, CLion, DataGrip, RustRover and Android Studio (every IntelliJ-platform IDE, 2024.2 and later). It is the JetBrains counterpart of [crossly-vscode](https://github.com/crossly-dev/crossly-vscode).

<!-- Plugin description -->
Write **Crossly automation recipes** and **workflow files** with the IDE checking them as you type. [Crossly](https://crossly.net) is the crosslisting platform for resellers: list once, then crosspost, reprice, relist and delist across eBay, Poshmark, Mercari, Depop, Grailed, Facebook Marketplace, Vinted, Whatnot, Shopify and more. A recipe is a JSON automation rule (a trigger, an optional condition, an action) that you import into Crossly or share in [crossly-recipes](https://github.com/crossly-dev/crossly-recipes).

- **JSON Schema validation and completion**, offline: `*.crossly-recipe.json` and any `.json` under `crossly-recipes/recipes/` against `automation-recipe-v1.json` (all 29 triggers, 7 conditions, 42 actions); bundles in `*.crossly-recipes.json` entry by entry; `*.crossly-workflow.json` (what **Export JSON** in the Crossly workflow editor downloads) against `workflow-v1.json`.
- **Did you mean**: a mistyped trigger, condition or action type, config key or recipe key gets the closest valid name and a quick fix (`listing.sol` to `listing.sold`).
- **Quick documentation**: press Ctrl+Q (F1 on macOS) on a type or key for its description, straight from the schema.
- **Live templates**: `crossly-recipe`, `crossly-recipe-condition`, `crossly-bundle`, and `crossly-trigger` / `crossly-condition` / `crossly-action` with a pick list of every type.
- **Tools | Crossly**: open the Crossly API docs, create an API token, and add the Crossly MCP server (`npx -y @crossly/mcp`) to JetBrains AI Assistant so the AI can manage your listings, orders and automations.

Validation, completion and templates never touch the network or your account. New to Crossly? [Create a free account](https://crossly.net/register), then read the [developer docs](https://crossly.net/docs).
<!-- Plugin description end -->

## Install

In the IDE: **Settings | Plugins | Marketplace**, search for **Crossly**. Or download the zip from the [latest release](https://github.com/crossly-dev/crossly-jetbrains/releases/latest) and use **Settings | Plugins | ⚙ | Install Plugin from Disk...**.

Every release zip has [build provenance](https://github.com/crossly-dev/crossly-jetbrains/attestations); check it before installing with:

```sh
gh attestation verify crossly-jetbrains-0.1.0.zip -R crossly-dev/crossly-jetbrains
```

## Files it recognises

| File | Schema |
|---|---|
| `*.crossly-recipe.json`, `crossly-recipes/recipes/**/*.json` | [`automation-recipe-v1.json`](https://crossly.net/schemas/automation-recipe-v1.json) |
| `*.crossly-recipes.json`, `crossly-recipes/recipes/all.json` | [`automation-recipe-bundle-v1.json`](https://crossly.net/schemas/automation-recipe-bundle-v1.json) |
| `*.crossly-workflow.json` | [`workflow-v1.json`](https://crossly.net/schemas/workflow-v1.json) |

The schemas ship inside the plugin. A file with `"$schema": "https://crossly.net/schemas/automation-recipe-v1.json"` resolves to the bundled copy too.

## Crossly MCP server in AI Assistant

**Tools | Crossly | Add Crossly MCP Server...** shows the config and copies it. In **Settings | Tools | AI Assistant | Model Context Protocol (MCP)**, click **Add** and paste:

```json
{
  "mcpServers": {
    "crossly": {
      "command": "npx",
      "args": ["-y", "@crossly/mcp"],
      "env": { "CROSSLY_PAT": "<your Crossly API token>" }
    }
  }
}
```

Create the token at [crossly.net/settings/api/tokens/new](https://crossly.net/settings/api/tokens/new). Node.js 20+ is required.

## Development

Builds run on GitHub Actions (`.github/workflows/build.yml`): `buildPlugin`, then `verifyPlugin` (IntelliJ Plugin Verifier against every IDE release since 2024.2). Locally:

```sh
./gradlew buildPlugin        # build/distributions/crossly-jetbrains-<version>.zip
./gradlew verifyPlugin
./gradlew runIde             # a sandbox IDE with the plugin
node scripts/gen-live-templates.js   # regenerate live templates after a schema update
```

Releases: bump `pluginVersion` in `gradle.properties`, add a `CHANGELOG.md` section, push a `v<version>` tag. The release workflow builds, signs, attests and attaches the zip to a GitHub Release, and publishes to JetBrains Marketplace when `PUBLISH_TOKEN` is set.

## Related

- [crossly-vscode](https://github.com/crossly-dev/crossly-vscode): the same features for VS Code
- [crossly-playground](https://crossly-dev.github.io/crossly-playground/): validate a recipe in the browser
- [crossly-recipes](https://github.com/crossly-dev/crossly-recipes): shared automation recipes

## Links

- [Create a free Crossly account](https://crossly.net/register)
- [Crossly docs](https://crossly.net/docs)
- [All Crossly developer tools](https://github.com/crossly-dev)

## License

[MIT](https://github.com/crossly-dev/crossly-jetbrains/blob/main/LICENSE)
