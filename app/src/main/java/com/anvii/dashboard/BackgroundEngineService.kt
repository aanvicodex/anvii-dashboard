package com.anvii.dashboard

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.chaquo.python.Python
import com.chaquo.python.Python.Companion.isStarted
import com.chaquo.python.Python.Companion.start
import com.chaquo.python.PyObject

class BackgroundEngineService : Service() {

    private lateinit var notificationManager: NotificationManagerCompat
    private val CHANNEL_ID = "anvii_background_channel"
    private val CHANNEL_NAME = "Anvii Background Engine"
    private val NOTIFICATION_ID = 1001

    // Engine state
    private var isRunning = false
    private var botsCount = 0
    private var guildId = ""
    private var server = "IND"

    override fun onCreate() {
        super.onCreate()
        notificationManager = NotificationManagerCompat.from(this)
        createNotificationChannel()

        // Initialize Python
        if (!isStarted) {
            start()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ""

        when (action) {
            "START_ENGINE" -> {
                botsCount = intent?.getIntExtra("BOTS_COUNT", 8) ?: 8
                guildId = intent?.getStringExtra("GUILD_ID") ?: ""
                server = intent?.getStringExtra("SERVER") ?: "IND"

                if (!isRunning) {
                    isRunning = true
                    startForeground(NOTIFICATION_ID, buildNotification("Running", "Engine started with $botsCount bots"))
                    runEngineInBackground()
                }
            }

            "STOP_ENGINE" -> {
                isRunning = false
                stopForeground(true)
                stopSelf()
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        isRunning = false
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Anvii Dashboard background engine notifications"
                enableLights(true)
                lightColor = 0xFF6200EE
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, text: String): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun updateNotification(title: String, text: String) {
        notificationManager.notify(NOTIFICATION_ID, buildNotification(title, text))
    }

    private fun runEngineInBackground() {
        // Run on a separate thread so it doesn't block the service
        Thread {
            try {
                val py = Python.getInstance()

                // Load main module
                val mainModule: PyObject? = try {
                    py.getModule("main")
                } catch (e: Exception) {
                    println("[Anvii BG] Module 'main' not found")
                    null
                }

                if (mainModule != null) {
                    try {
                        val initFunc = mainModule.getAttr("init_engine")
                        initFunc.call("/sdcard/AnviiData")
                        println("[Anvii BG] Engine initialized.")
                        updateNotification("Running", "Engine initialized")
                    } catch (e: Exception) {
                        println("[Anvii BG] init_engine error: ${e.message}")
                    }

                    try {
                        val registerFunc = mainModule.getAttr("register_guest_only")
                        for (i in 1..botsCount) {
                            if (!isRunning) break
                            val result = registerFunc.call(server)
                            println("[Anvii BG] Bot $i/$botsCount: $result")
                            updateNotification("Running", "Bot $i/$botsCount created")
                            Thread.sleep(500) // small delay between bots
                        }
                    } catch (e: Exception) {
                        println("[Anvii BG] register error: ${e.message}")
                    }
                }

                isRunning = false
                stopForeground(true)
                stopSelf()
            } catch (e: Exception) {
                println("[Anvii BG] Fatal: ${e.message}")
                isRunning = false
                stopForeground(true)
                stopSelf()
            }
        }.start()
    }
}

/** ==================== COMPANION HELPERS ==================== */
object BackgroundEngineServiceHelper {

    fun startService(context: Context, bots: Int, guild: String, server: String) {
        val intent = Intent(context, BackgroundEngineService::class.java).apply {
            action = "START_ENGINE"
            putExtra("BOTS_COUNT", bots)
            putExtra("GUILD_ID", guild)
            putExtra("SERVER", server)
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopService(context: Context) {
        val intent = Intent(context, BackgroundEngineService::class.java).apply {
            action = "STOP_ENGINE"
        }
        context.stopService(intent)
    }
}
