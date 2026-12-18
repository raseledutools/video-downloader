package com.raseledutools.videodownloader

import android.Manifest
import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.inputmethod.InputType
import android.webkit.URLUtil
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var urlInput: EditText
    private lateinit var status: TextView
    private var pendingUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val padding = (20 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(padding, padding, padding, padding)
        }

        val title = TextView(this).apply {
            text = "Video Downloader"
            textSize = 24f
        }
        layout.addView(title)

        val instructions = TextView(this).apply {
            text = "Paste a direct video-file URL. Only download videos you own or are authorized to save."
            textSize = 16f
            setPadding(0, padding / 2, 0, padding)
        }
        layout.addView(instructions)

        urlInput = EditText(this).apply {
            hint = "https://example.com/video.mp4"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            maxLines = 2
        }
        layout.addView(urlInput, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val downloadButton = Button(this).apply {
            text = "Download"
            setOnClickListener { startFromInput() }
        }
        layout.addView(downloadButton)

        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, padding / 2, 0, 0)
        }
        layout.addView(status)

        setContentView(layout)
    }

    private fun startFromInput() {
        val url = urlInput.text.toString().trim()
        val uri = runCatching { Uri.parse(url) }.getOrNull()
        if (!URLUtil.isValidUrl(url) || uri?.host.isNullOrBlank() ||
            uri?.scheme?.lowercase() !in setOf("http", "https")
        ) {
            status.text = "Enter a valid direct HTTP(S) video URL. Webpage links are not supported."
            return
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingUrl = url
            requestPermissions(
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                STORAGE_PERMISSION_REQUEST
            )
            return
        }

        enqueueDownload(url)
    }

    @Deprecated("Deprecated in Android 6.0; retained for devices that need storage permission")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != STORAGE_PERMISSION_REQUEST) return

        val url = pendingUrl
        pendingUrl = null
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED && url != null) {
            enqueueDownload(url)
        } else {
            status.text = "Storage permission is required to save the download."
        }
    }

    private fun enqueueDownload(url: String) {
        val fileName = URLUtil.guessFileName(url, null, null)
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "video-${System.currentTimeMillis()}.mp4" }

        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(fileName)
                .setDescription("Downloading to Downloads")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)

            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            status.text = "Download started. Check the Downloads notification."
        } catch (_: IllegalArgumentException) {
            status.text = "This URL could not be used for a download. Check the link and try again."
        }
    }

    private companion object {
        const val STORAGE_PERMISSION_REQUEST = 1001
    }
}
