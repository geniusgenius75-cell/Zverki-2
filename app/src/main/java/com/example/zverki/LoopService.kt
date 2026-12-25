package com.example.zverki

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class LoopService : Service() {

    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var loopJob: Job? = null

    inner class LocalBinder : Binder() {
        fun getService(): LoopService = this@LoopService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val interval = intent.getIntExtra(EXTRA_INTERVAL, _intervalSeconds.value)
                _intervalSeconds.value = interval
                startLoop()
            }
            ACTION_STOP -> {
                stopLoop()
            }
            ACTION_SET_INTERVAL -> {
                val interval = intent.getIntExtra(EXTRA_INTERVAL, 5)
                _intervalSeconds.value = interval
            }
        }
        return START_STICKY
    }

    fun startLoop() {
        if (_isRunning.value) return

        _isRunning.value = true
        val notification = createNotification("Цикл запущен")
        startForeground(NOTIFICATION_ID, notification)

        loopJob?.cancel()
        loopJob = serviceScope.launch {
            while (_isRunning.value) {
                generateAndOpenLink()
                val currentDelay = _intervalSeconds.value.coerceAtLeast(1) * 1000L
                delay(currentDelay)
            }
        }
    }

    fun stopLoop() {
        _isRunning.value = false
        loopJob?.cancel()
        loopJob = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    fun setDelaySeconds(seconds: Int) {
        _intervalSeconds.value = seconds.coerceIn(1, 60)
    }

    private fun generateRandomCode(length: Int = 6): String {
        val charPool = ('a'..'z') + ('A'..'Z') + ('0'..'9')
        return (1..length)
            .map { charPool.random() }
            .joinToString("")
    }

    fun generateAndOpenLink(): String {
        val code = generateRandomCode(6)
        val url = "https://market.yandex.ru/cc/$code"

        _generatedCount.value += 1
        _lastGeneratedUrl.value = url
        _history.value = (listOf(url) + _history.value).take(100)

        updateNotification("Сгенерировано ссылок: ${_generatedCount.value}")

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return url
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Автоматический цикл Зверьки",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Уведомление активного цикла генерации ссылок Яндекс Маркет"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(contentText: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Зверьки — Автоматический цикл")
            .setContentText(contentText)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(contentText: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, createNotification(contentText))
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val CHANNEL_ID = "zverki_loop_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.example.zverki.ACTION_START"
        const val ACTION_STOP = "com.example.zverki.ACTION_STOP"
        const val ACTION_SET_INTERVAL = "com.example.zverki.ACTION_SET_INTERVAL"
        const val EXTRA_INTERVAL = "extra_interval"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        private val _generatedCount = MutableStateFlow(0)
        val generatedCount: StateFlow<Int> = _generatedCount.asStateFlow()

        private val _intervalSeconds = MutableStateFlow(5)
        val intervalSeconds: StateFlow<Int> = _intervalSeconds.asStateFlow()

        private val _lastGeneratedUrl = MutableStateFlow("")
        val lastGeneratedUrl: StateFlow<String> = _lastGeneratedUrl.asStateFlow()

        private val _history = MutableStateFlow<List<String>>(emptyList())
        val history: StateFlow<List<String>> = _history.asStateFlow()

        fun startService(context: Context, intervalSeconds: Int = 5) {
            val intent = Intent(context, LoopService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_INTERVAL, intervalSeconds)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, LoopService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}