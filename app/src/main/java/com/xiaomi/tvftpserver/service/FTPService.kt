package com.xiaomi.tvftpserver.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.xiaomi.tvftpserver.R
import com.xiaomi.tvftpserver.model.ServerConfig
import com.xiaomi.tvftpserver.model.ServerStatus
import org.apache.ftpserver.FtpServer
import org.apache.ftpserver.FtpServerFactory
import org.apache.ftpserver.ftplet.Authority
import org.apache.ftpserver.ftplet.UserManager
import org.apache.ftpserver.listener.ListenerFactory
import org.apache.ftpserver.usermanager.impl.BaseUser
import org.apache.ftpserver.usermanager.impl.WritePermission
import java.io.File

/**
 * Foreground service that manages the FTP server lifecycle
 */
class FTPService : Service() {

    companion object {
        private const val TAG = "FTPService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "ftp_server_channel"

        const val ACTION_START_SERVER = "com.xiaomi.tvftpserver.START_SERVER"
        const val ACTION_STOP_SERVER = "com.xiaomi.tvftpserver.STOP_SERVER"
        const val EXTRA_SERVER_CONFIG = "server_config"
    }

    private val binder = FTPServiceBinder()
    private var ftpServer: FtpServer? = null
    private var serverConfig: ServerConfig? = null
    private var startTime: Long = 0
    private var statusListener: ((ServerStatus) -> Unit)? = null

    inner class FTPServiceBinder : Binder() {
        fun getService(): FTPService = this@FTPService
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "FTPService created")
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_SERVER -> {
                val config = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_SERVER_CONFIG, ServerConfig::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_SERVER_CONFIG)
                } ?: ServerConfig()

                startFtpServer(config)
            }
            ACTION_STOP_SERVER -> {
                stopFtpServer()
                stopSelf()
            }
        }
        return START_STICKY
    }

    /**
     * Start the FTP server with given configuration
     */
    fun startFtpServer(config: ServerConfig) {
        if (ftpServer?.isStopped == false) {
            Log.w(TAG, "FTP server is already running")
            return
        }

        try {
            Log.d(TAG, "Starting FTP server on port ${config.port}")
            serverConfig = config

            // Create server factory
            val serverFactory = FtpServerFactory()

            // Configure listener
            val listenerFactory = ListenerFactory()
            listenerFactory.port = config.port
            serverFactory.addListener("default", listenerFactory.createListener())

            // Configure user
            val userManager = serverFactory.userManager
            val user = BaseUser()
            user.name = if (config.authenticationEnabled) config.username else "anonymous"
            user.password = if (config.authenticationEnabled) config.password else ""
            user.homeDirectory = config.homeDirectory

            // Set write permission
            val authorities = mutableListOf<Authority>(WritePermission())
            user.authorities = authorities

            // Ensure home directory exists
            val homeDir = File(config.homeDirectory)
            if (!homeDir.exists()) {
                homeDir.mkdirs()
                Log.d(TAG, "Created home directory: ${config.homeDirectory}")
            }

            userManager.save(user)

            // Create and start server
            ftpServer = serverFactory.createServer()
            ftpServer?.start()
            startTime = System.currentTimeMillis()

            Log.i(TAG, "FTP server started successfully on port ${config.port}")

            // Start foreground service
            startForeground(NOTIFICATION_ID, createNotification(config))

            // Notify listener
            notifyStatusChanged()

        } catch (e: Exception) {
            Log.e(TAG, "Failed to start FTP server", e)
            stopSelf()
        }
    }

    /**
     * Stop the FTP server
     */
    fun stopFtpServer() {
        try {
            ftpServer?.stop()
            ftpServer = null
            startTime = 0
            Log.i(TAG, "FTP server stopped")
            notifyStatusChanged()
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping FTP server", e)
        }
    }

    /**
     * Get current server status
     */
    fun getServerStatus(ipAddress: String?): ServerStatus {
        val isRunning = ftpServer?.isStopped == false
        val uptime = if (isRunning && startTime > 0) {
            System.currentTimeMillis() - startTime
        } else {
            0
        }

        return ServerStatus(
            isRunning = isRunning,
            ipAddress = ipAddress,
            port = serverConfig?.port ?: 2121,
            activeConnections = 0, // TODO: Implement connection tracking
            uptime = uptime
        )
    }

    /**
     * Set status change listener
     */
    fun setStatusListener(listener: (ServerStatus) -> Unit) {
        statusListener = listener
    }

    private fun notifyStatusChanged() {
        statusListener?.invoke(getServerStatus(null))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "FTP Server Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "FTP Server running in background"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(config: ServerConfig): Notification {
        val contentText = getString(R.string.service_notification_text, "Port ${config.port}")

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.service_notification_title))
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        Log.d(TAG, "FTPService destroyed")
        stopFtpServer()
        super.onDestroy()
    }
}
