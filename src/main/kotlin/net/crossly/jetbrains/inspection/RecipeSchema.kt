package net.crossly.jetbrains.inspection

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.InputStreamReader

/** The trigger/condition/action types and their config keys, read once from the bundled recipe schema. */
object RecipeSchema {
    val slots: List<String> = listOf("trigger", "condition", "action")

    private class Data(
        val recipeKeys: Set<String>,
        val types: Map<String, List<String>>,
        val configKeys: Map<String, Map<String, Set<String>>>,
    )

    private val data: Data by lazy { load() }

    /** Keys a recipe object may have. */
    val recipeKeys: Set<String> get() = data.recipeKeys

    /** Every `type` the slot accepts, in schema order. */
    fun types(slot: String): List<String> = data.types[slot].orEmpty()

    /** The config keys of a type, or null when the type is unknown. */
    fun configKeys(slot: String, type: String): Set<String>? = data.configKeys[slot]?.get(type)

    private fun load(): Data {
        val stream = RecipeSchema::class.java.getResourceAsStream("/schemas/automation-recipe-v1.json")
            ?: return Data(emptySet(), emptyMap(), emptyMap())
        val root = InputStreamReader(stream, Charsets.UTF_8).use { JsonParser.parseReader(it) }.asJsonObject
        val properties = root.obj("properties")
        val types = HashMap<String, List<String>>()
        val configKeys = HashMap<String, Map<String, Set<String>>>()
        for (slot in slots) {
            val names = ArrayList<String>()
            val keys = HashMap<String, Set<String>>()
            val oneOf = properties?.obj(slot)?.get("oneOf")
            if (oneOf != null && oneOf.isJsonArray) {
                for (branch in oneOf.asJsonArray) {
                    if (!branch.isJsonObject) continue
                    val branchProps = branch.asJsonObject.obj("properties") ?: continue
                    val name = branchProps.obj("type")?.string("const") ?: continue
                    names.add(name)
                    keys[name] = branchProps.obj("config")?.obj("properties")?.keySet()?.toSet() ?: emptySet()
                }
            }
            types[slot] = names
            configKeys[slot] = keys
        }
        return Data(properties?.keySet()?.toSet() ?: emptySet(), types, configKeys)
    }

    private fun JsonObject.obj(key: String): JsonObject? {
        val v: JsonElement? = get(key)
        return if (v != null && v.isJsonObject) v.asJsonObject else null
    }

    private fun JsonObject.string(key: String): String? {
        val v: JsonElement? = get(key)
        return if (v != null && v.isJsonPrimitive && v.asJsonPrimitive.isString) v.asString else null
    }
}

/** The closest candidate to [input] by edit distance, if it is close enough to be a plausible typo. */
fun didYouMean(input: String, candidates: Collection<String>): String? {
    if (input.isEmpty()) return null
    var best: String? = null
    var bestDistance = Int.MAX_VALUE
    for (c in candidates) {
        val d = editDistance(input.lowercase(), c.lowercase())
        if (d < bestDistance) {
            bestDistance = d
            best = c
        }
    }
    val limit = maxOf(2, input.length / 3)
    if (best != null && bestDistance <= limit) return best
    // A prefix such as "listing.sol" for "listing.sold" or "price" for "price_drop".
    return candidates.firstOrNull { it.startsWith(input) && input.length >= 3 }
}

private fun editDistance(a: String, b: String): Int {
    var prev = IntArray(b.length + 1) { it }
    var cur = IntArray(b.length + 1)
    for (i in 1..a.length) {
        cur[0] = i
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
        }
        val t = prev
        prev = cur
        cur = t
    }
    return prev[b.length]
}
