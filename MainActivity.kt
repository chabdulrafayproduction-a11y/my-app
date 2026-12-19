package com.roshni.recorder

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val requestCapture = 4101
    private val requestMic = 4102
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 4103)
        }
    }

    private fun buildScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 32, 28, 32)
            contentDescription = "Roshni Recorder main screen"
        }
        val heading = TextView(this).apply {
            text = "ROSHNI RECORDER"
            textSize = 26f
            gravity = Gravity.CENTER
            contentDescription = "Roshni Recorder"
        }
        status = TextView(this).apply {
            text = "Ready to record"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(8, 28, 8, 28)
            liveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        val start = Button(this).apply {
            text = "Start screen recording"
            textSize = 18f
            minHeight = 64
            setOnClickListener { beginRecording() }
        }
        val stop = Button(this).apply {
            text = "Stop recording"
            textSize = 18f
            minHeight = 64
            setOnClickListener {
                stopService(Intent(this@MainActivity, RecordingService::class.java))
                announce("Recording stopped")
                status.text = "Recording stopped. Check Movies/RoshniRecorder."
            }
        }
        val language = Button(this).apply {
            text = "Voice guidance: English"
            textSize = 18f
            minHeight = 64
            setOnClickListener {
                val next = if (VoicePrefs.isUrdu(this@MainActivity)) "English" else "Urdu"
                VoicePrefs.setUrdu(this@MainActivity, next == "Urdu")
                text = "Voice guidance: $next"
                announce(if (next == "Urdu") "وائس گائیڈنس اردو میں منتخب کر لی گئی ہے" else "English voice guidance selected")
            }
        }
        layout.addView(heading)
        layout.addView(status)
        layout.addView(start, match())
        layout.addView(stop, match())
        layout.addView(language, match())
        setContentView(layout)
    }

    private fun match() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { setMargins(0, 12, 0, 12) }

    private fun beginRecording() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestMic)
            return
        }
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        @Suppress("DEPRECATION")
        startActivityForResult(manager.createScreenCaptureIntent(), requestCapture)
    }

    @Deprecated("Android activity result API kept simple for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestCapture && resultCode == RESULT_OK && data != null) {
            val service = Intent(this, RecordingService::class.java).apply {
                action = RecordingService.ACTION_START
                putExtra(RecordingService.EXTRA_RESULT_CODE, resultCode)
                putExtra(RecordingService.EXTRA_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service) else startService(service)
            status.text = "Recording started"
            announce("Screen recording started")
        } else if (requestCode == requestCapture) {
            announce("Screen recording permission was not granted")
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == requestMic && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            beginRecording()
        } else if (requestCode == requestMic) {
            announce("Microphone permission is required for this starter recorder")
        }
    }

    private fun announce(message: String) {
        if (ttsReady) {
            val text = if (VoicePrefs.isUrdu(this)) {
                when (message) {
                    "Screen recording started" -> "اسکرین ریکارڈنگ شروع ہو گئی ہے"
                    "Recording stopped" -> "ریکارڈنگ بند ہو گئی ہے"
                    else -> message
                }
            } else message
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "roshni_notice")
        }
        status.text = message
    }

    override fun onInit(statusCode: Int) {
        ttsReady = statusCode == TextToSpeech.SUCCESS
        if (ttsReady) tts?.language = if (VoicePrefs.isUrdu(this)) Locale("ur", "PK") else Locale.US
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
