package com.xiaomi.tvftpserver

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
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
    private lateinit var statusIndicator: TextView
    private lateinit var statusText: TextView
    private lateinit var serverAddressText: TextView
    private lateinit var homeDirectoryText: TextView
    private lateinit var changeDirectoryButton: TextView

    // Components
    private lateinit var networkManager: NetworkManager
    private var ftpService: FTPService? = null
    private var serviceBound = false

    // Configuration
    private lateinit var serverConfig: ServerConfig

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as FTPService.FTPServiceBinder
            ftpService = binder.getService()
            serviceBound = true

            // Set status listener
            ftpService?.setStatusListener { status ->
                updateServerStatus(status)
            }

            // Update UI with current status
            updateUI()

            Log.d(TAG, "Service connected")
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            serviceBound = false
            ftpService = null
            Log.d(TAG, "Service disconnected")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        initializeComponents()

        // Check permissions
        if (checkPermissions()) {
            startServer()
        } else {
            requestPermissions()
        }
    }

    private fun initializeViews() {
        statusIndicator = findViewById(R.id.statusIndicator)
        statusText = findViewById(R.id.statusText)
        serverAddressText = findViewById(R.id.serverAddressText)
        homeDirectoryText = findViewById(R.id.homeDirectoryText)
        changeDirectoryButton = findViewById(R.id.changeDirectoryButton)

        // Set up click listener for directory change (Phase 2)
        changeDirectoryButton.setOnClickListener {
            Toast.makeText(this, "Directory selection coming in Phase 2", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initializeComponents() {
        networkManager = NetworkManager(this)

        // Load configuration (currently using defaults)
        serverConfig = ServerConfig(
            homeDirectory = getDefaultHomeDirectory(),
            port = 2121,
            authenticationEnabled = false
        )

        // Ensure home directory exists
        val homeDir = File(serverConfig.homeDirectory)
        if (!homeDir.exists()) {
            homeDir.mkdirs()
            Log.d(TAG, "Created home directory: ${serverConfig.homeDirectory}")
        }

        // Display home directory
        homeDirectoryText.text = serverConfig.homeDirectory
    }

    private fun getDefaultHomeDirectory(): String {
        // Try external storage first
        val externalDir = getExternalFilesDir(null)
        return if (externalDir != null) {
            "${externalDir.parent}/FTPServer"
        } else {
            "/storage/emulated/0/FTPServer"
        }
    }

    private fun checkPermissions(): Boolean {
        return REQUIRED_PERMISSIONS.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_PERMISSIONS)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startServer()
            } else {
                Toast.makeText(
                    this,
                    "Permissions required to run FTP server",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }

    private fun startServer() {
        // Bind to service
        val intent = Intent(this, FTPService::class.java).apply {
            action = FTPService.ACTION_START_SERVER
            putExtra(FTPService.EXTRA_SERVER_CONFIG, serverConfig)
        }

        // Start service as foreground
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        // Bind to service for communication
        bindService(
            Intent(this, FTPService::class.java),
            serviceConnection,
            Context.BIND_AUTO_CREATE
        )

        // Start UI update loop
        startUIUpdateLoop()
    }

    private fun stopServer() {
        // Unbind service
        if (serviceBound) {
            unbindService(serviceConnection)
            serviceBound = false
        }

        // Stop service
        val intent = Intent(this, FTPService::class.java).apply {
            action = FTPService.ACTION_STOP_SERVER
        }
        startService(intent)
    }

    private fun startUIUpdateLoop() {
        lifecycleScope.launch {
            while (true) {
                updateUI()
                delay(1000) // Update every second
            }
        }
    }

    private fun updateUI() {
        // Get IP address
        val ipAddress = networkManager.getLocalIpAddress()

        // Update server address
        serverAddressText.text = if (ipAddress != null) {
            "$ipAddress:${serverConfig.port}"
        } else {
            getString(R.string.no_network)
        }

        // Update status if service is bound
        if (serviceBound) {
            val status = ftpService?.getServerStatus(ipAddress)
            status?.let { updateServerStatus(it) }
        }
    }

    private fun updateServerStatus(status: ServerStatus) {
        runOnUiThread {
            if (status.isRunning) {
                statusIndicator.setTextColor(getColor(R.color.tv_success))
                statusText.text = getString(R.string.status_running)
            } else {
                statusIndicator.setTextColor(getColor(R.color.tv_error))
                statusText.text = getString(R.string.status_stopped)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Handle HOME and BACK button to exit app
        return when (keyCode) {
            KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_BACK -> {
                exitApplication()
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    private fun exitApplication() {
        Log.d(TAG, "Exiting application")
        stopServer()
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (serviceBound) {
            unbindService(serviceConnection)
        }
    }
}
