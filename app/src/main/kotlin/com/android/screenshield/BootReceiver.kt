package com.android.screenshield

import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || 
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            
            val prefs = context.getSharedPreferences("screen_shield_prefs", Context.MODE_PRIVATE)
            val isEnabled = prefs.getBoolean("shield_enabled", false)
            
            if (isEnabled) {
                val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                val adminComponent = ComponentName(context, AdminReceiver::class.java)
                
                if (dpm.isAdminActive(adminComponent)) {
                    try {
                        dpm.setScreenCaptureDisabled(adminComponent, true)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    
                    val serviceIntent = Intent(context, SecureOverlayService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent)
                    } else {
                        context.startService(serviceIntent)
                    }
                }
            }
        }
    }
}
