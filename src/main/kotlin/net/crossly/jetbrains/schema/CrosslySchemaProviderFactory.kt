package net.crossly.jetbrains.schema

import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.jetbrains.jsonSchema.extension.JsonSchemaFileProvider
import com.jetbrains.jsonSchema.extension.JsonSchemaProviderFactory
import com.jetbrains.jsonSchema.extension.SchemaType
import com.jetbrains.jsonSchema.impl.JsonSchemaVersion
import net.crossly.jetbrains.CrosslyFileKind

/**
 * Maps *.crossly-recipe.json, *.crossly-recipes.json and *.crossly-workflow.json to the schemas bundled
 * in the plugin, so validation, completion and quick documentation work offline.
 */
class CrosslySchemaProviderFactory : JsonSchemaProviderFactory, DumbAware {
    override fun getProviders(project: Project): List<JsonSchemaFileProvider> =
        CrosslyFileKind.values().map { CrosslySchemaProvider(it) }
}

class CrosslySchemaProvider(private val kind: CrosslyFileKind) : JsonSchemaFileProvider {
    override fun isAvailable(file: VirtualFile): Boolean = CrosslyFileKind.of(file) == kind

    override fun getName(): String = kind.displayName

    override fun getPresentableName(): String = kind.displayName

    override fun getSchemaFile(): VirtualFile? =
        JsonSchemaProviderFactory.getResourceFile(CrosslySchemaProvider::class.java, kind.schemaResource)

    override fun getSchemaType(): SchemaType = SchemaType.embeddedSchema

    // The bundled schemas are draft 2020-12 but only use keywords draft 7 already has (const, oneOf, $ref).
    override fun getSchemaVersion(): JsonSchemaVersion = JsonSchemaVersion.SCHEMA_7

    // Lets a "$schema": "https://crossly.net/schemas/..." reference resolve to the bundled copy.
    override fun getRemoteSource(): String = kind.schemaUrl
}
