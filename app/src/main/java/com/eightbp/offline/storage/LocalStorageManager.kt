package com.eightbp.offline.storage

import android.content.Context
import android.webkit.WebView
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser

class LocalStorageManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("pool_local_storage", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val KEY = "pool_web_profile"

    data class Profile(
        var USER_ID: String = "3331797567163364563375",
        var PHOTO_URL: String = "img/Avatar_Dog_Life.05df9d56.png",
        var QUICKFIRE_LOCAL_BEST_SCORE: Int = 400,
        var CURRENT_CUE: String? = null,
        var CURRENT_AVATAR: String = "com.miniclip.8bp.messenger.doglife.avatar"
    )

    fun getProfile(): Profile {
        val json = prefs.getString(KEY, null) ?: return Profile()
        return try {
            gson.fromJson(json, Profile::class.java)
        } catch (e: Exception) {
            Profile()
        }
    }

    fun saveProfile(profile: Profile) {
        prefs.edit().putString(KEY, gson.toJson(profile)).apply()
    }

    fun injectIntoWebView(webView: WebView, profile: Profile) {
        val json = gson.toJson(profile)
        val js = """
            localStorage.setItem('$KEY', '$json');
            console.log('LocalStorage injectado correctamente');
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    fun readFromWebView(webView: WebView, callback: (Profile?) -> Unit) {
        webView.evaluateJavascript("localStorage.getItem('$KEY');") { result ->
            try {
                val clean = result?.trim('"')?.replace("\\\"", "\"")
                if (clean.isNullOrBlank() || clean == "null") {
                    callback(null)
                } else {
                    callback(gson.fromJson(clean, Profile::class.java))
                }
            } catch (e: Exception) {
                callback(null)
            }
        }
    }

    // Avatares guardados
    fun saveAvatar(photoUrl: String, avatarId: String) {
        val list = getSavedAvatars().toMutableList()
        if (list.none { it.first == photoUrl }) {
            list.add(0, photoUrl to avatarId)
            if (list.size > 30) list.removeLast()
            prefs.edit().putString("saved_avatars", gson.toJson(list)).apply()
        }
    }

    fun getSavedAvatars(): List<Pair<String, String>> {
        val json = prefs.getString("saved_avatars", "[]") ?: "[]"
        return try {
            val type = object : com.google.gson.reflect.TypeToken<List<Pair<String, String>>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
