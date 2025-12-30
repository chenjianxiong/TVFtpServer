package com.xiaomi.tvftpserver

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.KeyEvent
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.xiaomi.tvftpserver.model.ServerConfig
import com.xiaomi.tvftpserver.model.ServerStatus
import com.xiaomi.tvftpserver.service.FTPService
import com.xiaomi.tvftpserver.util.NetworkManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/**
 * Main activity for TV FTP Server
 * Displays server status, IP address, and handles user interactions
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
        private const val REQUEST_PERMISSIONS = 100
        private const val REQUEST_MANAGE_STORAGE = 101
        
        private val REQUIRED_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    }

    // UI Elements
    private var statusIndicator: TextView? = null
    private var statusText: TextView? = null
    private var serverAddressText: TextView? = null
    private var homeDirectoryText: TextView? = null
    private var changeDirectoryButton: TextView? = null

    // Components
    private lateinit var networkManager: NetworkManager
    private var ftpService: FTPService? = null
    private var serviceBound = false

    // Configuration
    private lateinit var serverConfig: ServerConfig

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            Log.d(TAG, "onServiceConnected")
            val binder = service as FTPService.FTPServiceBinder
            ftpService = binder.getService()
            serviceBound = true

            // Set status listener
            ftpService?.setStatusListener { status ->
                updateServerStatus(status)
            }

            // Update UI with current status
            updateUI()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            serviceBound = false
            ftpService = null
            Log.d(TAG, "Service disconnected")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        try {
            setContentView(R.layout.activity_main)

            initializeViews()
            initializeComponents()

            // Check and request permissions
            handlePermissions()
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate", e)
        }
    }

    private fun initializeViews() {
        statusIndicator = findViewById(R.id.statusIndicator)
        statusText = findViewById(R.id.statusText)
        serverAddressText = findViewById(R.id.serverAddressText)
        homeDirectoryText = findViewById(R.id.homeDirectoryText)
        changeDirectoryButton = findViewById(R.id.changeDirectoryButton)

        changeDirectoryButton?.setOnClickListener {
            Toast.makeText(this, "Directory selection coming in Phase 2", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initializeComponents() {
        networkManager = NetworkManager(this)
        serverConfig = ServerConfig(
            homeDirectory = getDefaultHomeDirectory(),
            port = 2121,
            authenticationEnabled = false
        )
        homeDirectoryText?.text = serverConfig.homeDirectory
    }

    private fun getDefaultHomeDirectory(): String {
        val sdcard = Environment.getExternalStorageDirectory()
        return File(sdcard, "FTPServer").absolutePath
    }

    private fun handlePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Log.d(TAG, "Requesting All Files Access (Android 11+)")
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                    intent.addCategory("android.intent.category.DEFAULT")
                    intent.data = Uri.parse("package:${applicationContext.packageName}")
                    startActivityForResult(intent, REQUEST_MANAGE_STORAGE)
                } catch (e: Exception) {
                    val intent = Intent()
                    intent.action = Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
                    startActivityForResult(intent, REQUEST_MANAGE_STORAGE)
                }
            } else {
                checkAndRequestStandardPermissions()
            }
        } else {
            checkAndRequestStandardPermissions()
        }
    }

    private fun checkAndRequestStandardPermissions() {
        val missingPermissions = REQUIRED_PERMISSIONS.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isEmpty()) {
            startServer()
        } else {
            Log.d(TAG, "Requesting missing permissions: $missingPermissions")
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), REQUEST_PERMISSIONS)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_MANAGE_STORAGE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (Environment.isExternalStorageManager()) {
                    Log.d(TAG, "All Files Access granted")
                    checkAndRequestStandardPermissions()
                } else {
                    Log.e(TAG, "All Files Access denied")
                    Toast.makeText(this, "Full storage access is required for FTP", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startServer()
            } else {
                Log.e(TAG, "Standard permissions denied")
                Toast.makeText(this, "Storage permissions required", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun startServer() {
        Log.d(TAG, "Ensuring home directory exists")
        try {
            val homeDir = File(serverConfig.homeDirectory)
            if (!homeDir.exists()) {
                val created = homeDir.mkdirs()
                Log.d(TAG, "Directory created: $created at ${homeDir.absolutePath}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error creating directory", e)
        }

        val intent = Intent(this, FTPService::class.java).apply {
            action = FTPService.ACTION_START_SERVER
            putExtra(FTPService.EXTRA_SERVER_CONFIG, serverConfig)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        bindService(Intent(this, FTPService::class.java), serviceConnection, Context.BIND_AUTO_CREATE)
        startUIUpdateLoop()
    }

    private fun stopServer() {
        if (serviceBound) {
            unbindService(serviceConnection)
            serviceBound = false
        }
        val intent = Intent(this, FTPService::class.java).apply {
            action = FTPService.ACTION_STOP_SERVER
        }
        startService(intent)
    }

    private fun startUIUpdateLoop() {
        lifecycleScope.launch {
            while (true) {
                updateUI()
                delay(1000)
            }
        }
    }

    private fun updateUI() {
        val ipAddress = networkManager.getLocalIpAddress()
        serverAddressText?.text = if (ipAddress != null) "$ipAddress:${serverConfig.port}" else getString(R.string.no_network)
        if (serviceBound) {
            ftpService?.getServerStatus(ipAddress)?.let { updateServerStatus(it) }
        }
    }

    private fun updateServerStatus(status: ServerStatus) {
        runOnUiThread {
            if (status.isRunning) {
                statusIndicator?.setTextColor(getColor(R.color.tv_success))
                statusText?.text = getString(R.string.status_running)
            } else {
                statusIndicator?.setTextColor(getColor(R.color.tv_error))
                statusText?.text = getString(R.string.status_stopped)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_HOME, KeyEvent.KEYCODE_BACK -> {
                exitApplication()
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    private fun exitApplication() {
        stopServer()
        finish()
    }

    override fun onDestroy() {
        if (serviceBound) unbindService(serviceConnection)
        super.onDestroy()
    }
}
