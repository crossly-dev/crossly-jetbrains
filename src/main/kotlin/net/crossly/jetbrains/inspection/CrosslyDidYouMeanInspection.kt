package net.crossly.jetbrains.inspection

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.json.psi.JsonArray
import com.intellij.json.psi.JsonElementGenerator
import com.intellij.json.psi.JsonElementVisitor
import com.intellij.json.psi.JsonFile
import com.intellij.json.psi.JsonObject
import com.intellij.json.psi.JsonProperty
import com.intellij.json.psi.JsonStringLiteral
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import net.crossly.jetbrains.CrosslyFileKind

/**
 * "Did you mean" for Crossly recipes: a mistyped trigger/condition/action `type`, config key or recipe key
 * gets the closest valid name and a quick fix (`"listing.sol"` -> `listing.sold`). The JSON Schema
 * inspection still reports the underlying schema error; this adds the suggestion.
 */
class CrosslyDidYouMeanInspection : LocalInspectionTool() {
    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        val file = holder.file.originalFile.virtualFile ?: holder.file.virtualFile
            ?: return PsiElementVisitor.EMPTY_VISITOR
        val kind = CrosslyFileKind.of(file)
        if (kind != CrosslyFileKind.RECIPE && kind != CrosslyFileKind.BUNDLE) return PsiElementVisitor.EMPTY_VISITOR

        return object : JsonElementVisitor() {
            override fun visitObject(o: JsonObject) {
                if (!isRecipeObject(o, kind)) return
                val keys = RecipeSchema.recipeKeys
                if (keys.isEmpty()) return
                for (p in o.propertyList) {
                    val name = p.name
                    if (name in keys) continue
                    val suggestion = didYouMean(name, keys) ?: continue
                    holder.registerProblem(
                        p.nameElement,
                        "Unknown recipe key \"$name\". Did you mean \"$suggestion\"?",
                        ProblemHighlightType.GENERIC_ERROR_OR_WARNING,
                        RenameKeyFix(suggestion),
                    )
                }
            }

            override fun visitProperty(o: JsonProperty) {
                val slot = o.name
                if (slot !in RecipeSchema.slots) return
                val block = o.value as? JsonObject ?: return
                if (!isRecipeObject(o.parent, kind)) return

                val typeLiteral = block.findProperty("type")?.value as? JsonStringLiteral ?: return
                val type = typeLiteral.value
                val types = RecipeSchema.types(slot)
                if (type !in types) {
                    val suggestion = didYouMean(type, types) ?: return
                    holder.registerProblem(
                        typeLiteral,
                        "Unknown $slot type \"$type\". Did you mean \"$suggestion\"?",
                        ProblemHighlightType.GENERIC_ERROR_OR_WARNING,
                        ReplaceStringFix(suggestion),
                    )
                    return
                }

                val known = RecipeSchema.configKeys(slot, type) ?: return
                val config = block.findProperty("config")?.value as? JsonObject ?: return
                for (p in config.propertyList) {
                    val name = p.name
                    if (name in known) continue
                    val suggestion = didYouMean(name, known) ?: continue
                    holder.registerProblem(
                        p.nameElement,
                        "Unknown config key \"$name\" for $type. Did you mean \"$suggestion\"?",
                        ProblemHighlightType.GENERIC_ERROR_OR_WARNING,
                        RenameKeyFix(suggestion),
                    )
                }
            }
        }
    }

    /** The recipe itself: the top-level object, or an entry of a bundle's "recipes" array. */
    private fun isRecipeObject(element: PsiElement?, kind: CrosslyFileKind?): Boolean {
        val obj = element as? JsonObject ?: return false
        val parent = obj.parent
        if (parent is JsonFile) return kind == CrosslyFileKind.RECIPE
        return parent is JsonArray && (parent.parent as? JsonProperty)?.name == "recipes"
    }
}

private class ReplaceStringFix(private val replacement: String) : LocalQuickFix {
    override fun getName(): String = "Change to \"$replacement\""

    override fun getFamilyName(): String = "Replace with the suggested Crossly name"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val literal = descriptor.psiElement as? JsonStringLiteral ?: return
        literal.replace(JsonElementGenerator(project).createStringLiteral(replacement))
    }
}

private class RenameKeyFix(private val replacement: String) : LocalQuickFix {
    override fun getName(): String = "Rename to \"$replacement\""

    override fun getFamilyName(): String = "Rename to the suggested Crossly key"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val property = descriptor.psiElement?.parent as? JsonProperty ?: return
        property.setName(replacement)
    }
}
