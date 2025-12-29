package com.xiaomi.tvftpserver.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data class representing the FTP server configuration
 */
@Parcelize
data class ServerConfig(
    val homeDirectory: String = "/storage/emulated/0/FTPServer",
    val port: Int = 2121,
    val authenticationEnabled: Boolean = false,
    val username: String = "anonymous",
    val password: String = "",
    val maxConnections: Int = 3
) : Parcelable

/**
 * Data class representing server status
 */
data class ServerStatus(
    val isRunning: Boolean = false,
    val ipAddress: String? = null,
    val port: Int = 2121,
    val activeConnections: Int = 0,
    val uptime: Long = 0
)

/**
 * Data class representing upload information
 */
data class UploadInfo(
    val fileName: String,
    val filePath: String,
    val totalSize: Long,
    val uploadedSize: Long,
    val progress: Float,
    val startTime: Long,
    val speed: Long,
    val isComplete: Boolean = false
)
