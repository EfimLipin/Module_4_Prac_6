package com.example.module_4_prac_6

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private lateinit var etSeconds: TextInputEditText
    private lateinit var btnStartTimer: MaterialButton
    private lateinit var tvStatus: TextView

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startTimerFromInput()
        } else {
            Toast.makeText(
                this,
                "Разрешение на уведомления отклонено",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etSeconds = findViewById(R.id.etSeconds)
        btnStartTimer = findViewById(R.id.btnStartTimer)
        tvStatus = findViewById(R.id.tvStatus)
    }

    private fun setupClickListeners() {
        btnStartTimer.setOnClickListener {
            checkNotificationPermissionAndStart()
        }
    }

    private fun checkNotificationPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    startTimerFromInput()
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            startTimerFromInput()
        }
    }

    private fun startTimerFromInput() {
        val input = etSeconds.text.toString().trim()

        if (input.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_input, Toast.LENGTH_SHORT).show()
            return
        }

        val seconds = input.toIntOrNull()
        if (seconds == null || seconds <= 0) {
            Toast.makeText(this, R.string.error_invalid_input, Toast.LENGTH_SHORT).show()
            return
        }

        startTimerService(seconds)
    }

    private fun startTimerService(seconds: Int) {
        val intent = Intent(this, TimerService::class.java).apply {
            putExtra(TimerService.EXTRA_SECONDS, seconds)
        }

        startService(intent)

        tvStatus.text = getString(R.string.timer_running, seconds)

        Toast.makeText(
            this,
            getString(R.string.timer_running, seconds),
            Toast.LENGTH_SHORT
        ).show()
    }
}
