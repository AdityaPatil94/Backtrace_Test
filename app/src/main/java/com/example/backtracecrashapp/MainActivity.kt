package com.example.backtracecrashapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        init {
            System.loadLibrary("backtracecrashapp")
        }
    }

    private external fun stringFromJNI(): String
    private external fun triggerNativeCrash()

    private lateinit var backtraceClient: backtraceio.library.BacktraceClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Step 1 — Init Backtrace first
        initBacktrace()

        // Step 2 — Set UI text from native
        findViewById<TextView>(R.id.sample_text).text = stringFromJNI()

        // Step 3 — Crash button
        findViewById<Button>(R.id.crash_button).setOnClickListener {
            triggerNativeCrash()
        }
    }

    private fun initBacktrace() {
        val credentials = backtraceio.library.BacktraceCredentials(
            "https://submit.backtrace.io/interviewtest/d06d2c71d1336d3bad40dbd400ec616ac894de9406d16af1bcbd8ebb5982cfcd/json"
        )

        val database = backtraceio.library.BacktraceDatabase(
            applicationContext,
            filesDir.absolutePath
        )

        backtraceClient = backtraceio.library.BacktraceClient(
            applicationContext,
            credentials,
            database
        )

        // Upload any pending crash reports from previous session
        database.start()

        // THIS enables native NDK crash capture going forward
        database.setupNativeIntegration(backtraceClient, credentials)
    }
}