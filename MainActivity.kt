package com.example.lab42

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    private lateinit var playerView: PlayerView
    private lateinit var tvFileName: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnPlay: Button
    private lateinit var btnPause: Button
    private lateinit var btnStop: Button
    private lateinit var btnPickAudio: Button
    private lateinit var btnPickVideo: Button
    private lateinit var btnLoadUrl: Button
    private lateinit var etUrl: EditText

    private var exoPlayer: ExoPlayer? = null
    private var currentMode = ""

    private val pickAudioLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                currentMode = "audio"
                playerView.visibility = android.view.View.GONE
                tvFileName.text = "Аудіо: ${it.lastPathSegment}"
                loadMedia(it)
                setStatus("Аудіо вибрано. Натисни ▶ Грати")
            }
        }

    private val pickVideoLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                currentMode = "video"
                playerView.visibility = android.view.View.VISIBLE
                tvFileName.text = "Відео: ${it.lastPathSegment}"
                loadMedia(it)
                setStatus("Відео вибрано. Натисни ▶ Грати")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView  = findViewById(R.id.playerView)
        tvFileName  = findViewById(R.id.tvFileName)
        tvStatus    = findViewById(R.id.tvStatus)
        btnPlay     = findViewById(R.id.btnPlay)
        btnPause    = findViewById(R.id.btnPause)
        btnStop     = findViewById(R.id.btnStop)
        btnPickAudio = findViewById(R.id.btnPickAudio)
        btnPickVideo = findViewById(R.id.btnPickVideo)
        btnLoadUrl  = findViewById(R.id.btnLoadUrl)
        etUrl       = findViewById(R.id.etUrl)

        requestPermissions()
        initPlayer()

        btnPickAudio.setOnClickListener {
            stopMedia()
            pickAudioLauncher.launch("audio/*")
        }

        btnPickVideo.setOnClickListener {
            stopMedia()
            pickVideoLauncher.launch("video/*")
        }

        btnLoadUrl.setOnClickListener {
            val url = etUrl.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, "Введіть URL!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            currentMode = if (url.contains(".mp3") || url.contains(".aac") ||
                url.contains(".wav")) "audio" else "video"
            playerView.visibility = if (currentMode == "video")
                android.view.View.VISIBLE else android.view.View.GONE
            loadMedia(Uri.parse(url))
            tvFileName.text = "URL: $url"
            setStatus("URL завантажено. Натисни ▶ Грати")
        }

        btnPlay.setOnClickListener {
            exoPlayer?.play()
            setStatus("▶ Відтворюється")
        }

        btnPause.setOnClickListener {
            exoPlayer?.pause()
            setStatus("⏸ Пауза")
        }

        btnStop.setOnClickListener {
            stopMedia()
        }
    }

    private fun initPlayer() {
        exoPlayer = ExoPlayer.Builder(this).build()
        playerView.player = exoPlayer
    }

    private fun loadMedia(uri: Uri) {
        val mediaItem = MediaItem.fromUri(uri)
        exoPlayer?.apply {
            setMediaItem(mediaItem)
            prepare()
        }
    }

    private fun stopMedia() {
        exoPlayer?.apply {
            stop()
            clearMediaItems()
        }
        setStatus("⏹ Зупинено")
    }

    private fun setStatus(msg: String) {
        tvStatus.text = "Статус: $msg"
    }

    private fun requestPermissions() {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        val notGranted = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, notGranted.toTypedArray(), 100)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
        exoPlayer = null
    }
}