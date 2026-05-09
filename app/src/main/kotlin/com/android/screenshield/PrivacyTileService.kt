package com.android.screenshield

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.app.NotificationCompat

class PrivacyTileService : TileService() {

    private val CHANNEL_ID = "privacy_shield_status"
    private val NOTIF_ID = 101

    override fun onClick() {
        super.onClick()
        try {
            val prefs = getSharedPreferences("screen_shield_prefs", Context.MODE_PRIVATE)
            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val adminComponent = ComponentName(this, AdminReceiver::class.java)

            if (dpm.isAdminActive(adminComponent)) {
                val isCurrentlyEnabled = prefs.getBoolean("shield_enabled", false)
                val newState = !isCurrentlyEnabled
                
                prefs.edit().putBoolean("shield_enabled", newState).apply()

                try {
                    dpm.setScreenCaptureDisabled(adminComponent, newState)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                if (newState) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(Intent(this, SecureOverlayService::class.java))
                    } else {
                        startService(Intent(this, SecureOverlayService::class.java))
                    }
                } else {
                    stopService(Intent(this, SecureOverlayService::class.java))
                }

                updateNotification(newState)
                updateTile()
            } else {
                android.widget.Toast.makeText(this, "Please open the app and Activate Admin first", android.widget.Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    private fun updateTile() {
        try {
            val prefs = getSharedPreferences("screen_shield_prefs", Context.MODE_PRIVATE)
            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val adminComponent = ComponentName(this, AdminReceiver::class.java)
            val tile = qsTile ?: return

            if (dpm.isAdminActive(adminComponent)) {
                val isDisabled = prefs.getBoolean("shield_enabled", false)
                tile.state = if (isDisabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                tile.label = if (isDisabled) "Shield ON" else "Shield OFF"
            } else {
                tile.state = Tile.STATE_UNAVAILABLE
                tile.label = "Setup Required"
            }
            tile.updateTile()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateNotification(enable: Boolean) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Screen Shield Status", NotificationManager.IMPORTANCE_LOW)
            notificationManager.createNotificationChannel(channel)
        }

        if (enable) {
            val notification = androidx.core.app.NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_shield_notif)
                .setContentTitle(getString(R.string.privacy_active_title))
                .setContentText("Screen capturing in any form is disabled")
                .setOngoing(true)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_LOW)
                .build()
            notificationManager.notify(NOTIF_ID, notification)
        } else {
            notificationManager.cancel(NOTIF_ID)
        }
    }
}
