package com.eightbp.offline.developer

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.eightbp.offline.R
import com.eightbp.offline.storage.LocalStorageManager
import com.eightbp.offline.storage.OfflineCacheManager
import android.webkit.WebView
import android.widget.FrameLayout
import java.io.File

class DeveloperOverlay(
    private val context: Context,
    private val storageManager: LocalStorageManager,
    private val cacheManager: OfflineCacheManager,
    private val webView: WebView,
    private val onClose: () -> Unit
) : FrameLayout(context) {

    private val inputUserId: EditText
    private val inputPhotoUrl: EditText
    private val inputCurrentAvatar: EditText
    private val inputScore: EditText
    private val inputCue: EditText
    private val recyclerAvatars: RecyclerView
    private val txtStatus: TextView

    init {
        val view = LayoutInflater.from(context).inflate(R.layout.overlay_developer, this, true)

        inputUserId = view.findViewById(R.id.inputUserId)
        inputPhotoUrl = view.findViewById(R.id.inputPhotoUrl)
        inputCurrentAvatar = view.findViewById(R.id.inputCurrentAvatar)
        inputScore = view.findViewById(R.id.inputScore)
        inputCue = view.findViewById(R.id.inputCue)
        recyclerAvatars = view.findViewById(R.id.recyclerAvatars)
        txtStatus = view.findViewById(R.id.txtStatus)

        // Cargar valores actuales
        val profile = storageManager.getProfile()
        inputUserId.setText(profile.USER_ID)
        inputPhotoUrl.setText(profile.PHOTO_URL)
        inputCurrentAvatar.setText(profile.CURRENT_AVATAR)
        inputScore.setText(profile.QUICKFIRE_LOCAL_BEST_SCORE.toString())
        inputCue.setText(profile.CURRENT_CUE ?: "")

        // Botones
        view.findViewById<ImageButton>(R.id.btnClose).setOnClickListener { onClose() }

        view.findViewById<Button>(R.id.btnInject).setOnClickListener { injectProfile() }
        view.findViewById<Button>(R.id.btnReload).setOnClickListener {
            webView.reload()
            showStatus("Página recargada")
        }

        view.findViewById<Button>(R.id.btnClearCache).setOnClickListener {
            cacheManager.clearCache()
            showStatus("Caché offline eliminada")
        }

        view.findViewById<Button>(R.id.btnExportCache).setOnClickListener {
            exportCache()
        }

        setupAvatarGrid()
    }

    private fun setupAvatarGrid() {
        val avatars = storageManager.getSavedAvatars()
        recyclerAvatars.layoutManager = GridLayoutManager(context, 4)
        recyclerAvatars.adapter = AvatarGridAdapter(avatars) { photoUrl, avatarId ->
            // Aplicar avatar seleccionado
            inputPhotoUrl.setText(photoUrl)
            inputCurrentAvatar.setText(avatarId)
            injectProfile()
            showStatus("Avatar aplicado: $avatarId")
        }
    }

    private fun injectProfile() {
        try {
            val scoreText = inputScore.text.toString().trim()
            val score = if (scoreText.isBlank()) 400 else scoreText.toInt()

            val cueText = inputCue.text.toString().trim()
            val cue = if (cueText.isBlank()) null else cueText

            val profile = LocalStorageManager.Profile(
                USER_ID = inputUserId.text.toString().trim().ifBlank { "3331797567163364563375" },
                PHOTO_URL = inputPhotoUrl.text.toString().trim(),
                QUICKFIRE_LOCAL_BEST_SCORE = score,
                CURRENT_CUE = cue,
                CURRENT_AVATAR = inputCurrentAvatar.text.toString().trim()
            )

            // Validación básica
            if (profile.USER_ID.length < 10) {
                showStatus("USER_ID demasiado corto", error = true)
                return
            }

            storageManager.saveProfile(profile)
            storageManager.injectIntoWebView(webView, profile)

            // Guardar también en la lista de avatares
            if (profile.PHOTO_URL.isNotBlank()) {
                storageManager.saveAvatar(profile.PHOTO_URL, profile.CURRENT_AVATAR)
                setupAvatarGrid() // refrescar
            }

            showStatus("LocalStorage inyectado correctamente ✓")
        } catch (e: Exception) {
            showStatus("Error al inyectar: ${e.message}", error = true)
        }
    }

    private fun exportCache() {
        val cacheRoot = cacheManager.getCacheRoot()
        val exportDir = File(context.getExternalFilesDir(null), "pool_export_${System.currentTimeMillis()}")
        exportDir.mkdirs()

        try {
            cacheRoot.copyRecursively(exportDir, overwrite = true)
            showStatus("Exportado a:\n${exportDir.absolutePath}")
        } catch (e: Exception) {
            showStatus("Error al exportar: ${e.message}", error = true)
        }
    }

    private fun showStatus(msg: String, error: Boolean = false) {
        txtStatus.text = msg
        txtStatus.setTextColor(if (error) 0xFFFF5252.toInt() else 0xFF4CAF50.toInt())
    }
}
