package com.example.pedalbeat

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {
    private lateinit var statusView: TextView
    private var nativeStarted = false
    private var startNs = 0L
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            if (!nativeStarted) return
            val elapsed = (System.nanoTime() - startNs) / 1e9
            val rate = oscillatingRate(elapsed)
            nativeSetPlaybackRate(rate)
            statusView.text = "Playback rate: %.2f (%.1f–%.1f sine, 10s period)".format(rate)
            handler.postDelayed(this, 50)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusView = TextView(this)
        setContentView(statusView)
        val audioFile = copyAssetToFiles("tropical-breeze.mp3")
        nativeStart(audioFile.absolutePath)
        nativeStarted = true
        startNs = System.nanoTime()
        handler.post(tick)
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        if (nativeStarted) nativeStop()
        nativeStarted = false
        super.onDestroy()
    }

    private fun copyAssetToFiles(name: String): File {
        val destination = File(filesDir, name)
        if (!destination.exists() || destination.length() == 0L) assets.open(name).use { input -> destination.outputStream().use { output -> input.copyTo(output) } }
        return destination
    }

    private external fun nativeStart(audioPath: String)
    private external fun nativeSetPlaybackRate(rate: Double)
    private external fun nativeStop()

    companion object {
        init { System.loadLibrary("pedalbeat") }
    }
}
