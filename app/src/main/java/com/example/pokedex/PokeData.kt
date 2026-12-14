package com.example.pokedex

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class Pokemon(val id: Int, val name: String) {
    val image = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}

data class Detail(val types: List<String>, val height: Double, val weight: Double)

/** Repositorio: usa la caché si tiene menos de 24 h; si no hay red, usa la caché antigua. */
class PokeRepository(context: Context) {
    private val dir = context.filesDir

    private fun get(path: String, force: Boolean = false): JSONObject {
        val file = File(dir, path.replace(Regex("[^a-z0-9]"), "_") + ".json")
        val fresh = file.exists() && System.currentTimeMillis() - file.lastModified() < 86_400_000
        if (fresh && !force) return JSONObject(file.readText())
        return try {
            val c = URL("https://pokeapi.co/api/v2/$path").openConnection() as HttpURLConnection
            c.connectTimeout = 8000
            c.readTimeout = 8000
            val text = c.inputStream.bufferedReader().use { it.readText() }
            file.writeText(text)
            JSONObject(text)
        } catch (e: Exception) {
            if (file.exists()) JSONObject(file.readText()) else throw e
        }
    }

    private fun idOf(url: String) = url.trimEnd('/').substringAfterLast('/').toInt()

    fun pokemon(force: Boolean): List<Pokemon> {
        val a = get("pokemon?limit=151", force).getJSONArray("results")
        return List(a.length()) {
            val o = a.getJSONObject(it)
            Pokemon(idOf(o.getString("url")), o.getString("name"))
        }
    }

    fun types(): List<String> {
        val a = get("type").getJSONArray("results")
        return List(a.length()) { a.getJSONObject(it).getString("name") }
            .filter { it != "unknown" && it != "stellar" && it != "shadow" }
    }

    fun idsOfType(type: String): Set<Int> {
        val a = get("type/$type").getJSONArray("pokemon")
        return List(a.length()) { idOf(a.getJSONObject(it).getJSONObject("pokemon").getString("url")) }.toSet()
    }

    fun detail(id: Int): Detail {
        val o = get("pokemon/$id")
        val t = o.getJSONArray("types")
        return Detail(
            List(t.length()) { t.getJSONObject(it).getJSONObject("type").getString("name") },
            o.getInt("height") / 10.0,
            o.getInt("weight") / 10.0
        )
    }
}
