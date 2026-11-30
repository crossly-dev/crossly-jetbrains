package net.crossly.jetbrains

import com.intellij.openapi.vfs.VirtualFile

/** The Crossly JSON document kinds, matched by file name exactly like crossly-vscode's jsonValidation. */
enum class CrosslyFileKind(val schemaResource: String, val schemaUrl: String, val displayName: String) {
    RECIPE(
        "/schemas/automation-recipe-v1.json",
        "https://crossly.net/schemas/automation-recipe-v1.json",
        "Crossly automation recipe",
    ),
    BUNDLE(
        "/schemas/automation-recipe-bundle-v1.json",
        "https://crossly.net/schemas/automation-recipe-bundle-v1.json",
        "Crossly automation recipe bundle",
    ),
    WORKFLOW(
        "/schemas/workflow-v1.json",
        "https://crossly.net/schemas/workflow-v1.json",
        "Crossly workflow",
    );

    companion object {
        private const val RECIPES_DIR = "/crossly-recipes/recipes/"

        fun of(file: VirtualFile): CrosslyFileKind? = of(file.name, file.path)

        fun of(name: String, path: String): CrosslyFileKind? {
            val lower = name.lowercase()
            if (lower.endsWith(".crossly-recipe.json")) return RECIPE
            if (lower.endsWith(".crossly-recipes.json")) return BUNDLE
            if (lower.endsWith(".crossly-workflow.json")) return WORKFLOW
            // A checkout of crossly-dev/crossly-recipes: recipes/**/*.json are recipes, recipes/all.json the bundle.
            val unixPath = path.replace('\\', '/')
            if (lower.endsWith(".json") && unixPath.contains(RECIPES_DIR)) {
                return if (unixPath.endsWith(RECIPES_DIR + "all.json")) BUNDLE else RECIPE
            }
            return null
        }
    }
}
