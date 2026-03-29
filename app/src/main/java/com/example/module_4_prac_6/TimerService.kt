package com.example.module_4_prac_6

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

class TimerService : Service() {

    companion object {
        const val EXTRA_SECONDS = "extra_seconds"
        private const val TAG = "TimerService"
    }

    private val handler = Handler(Looper.getMainLooper())

    private var timerRunnable: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: Сервис создан")
        NotificationHelper.createNotificationChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val seconds = intent?.getIntExtra(EXTRA_SECONDS, 0) ?: 0
        Log.d(TAG, "onStartCommand: Таймер запущен на $seconds секунд")

        timerRunnable = Runnable {
            Log.d(TAG, "Таймер завершён")
            NotificationHelper.showTimerFinishedNotification(this)
            stopSelf()
        }

        handler.postDelayed(timerRunnable!!, seconds * 1000L)

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Сервис уничтожен")
        timerRunnable?.let { handler.removeCallbacks(it) }
    }
}
