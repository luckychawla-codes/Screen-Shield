package com.android.screenshield

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private val CHANNEL_ID = "privacy_shield_status"
    private val NOTIF_ID = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnActivate = findViewById<Button>(R.id.btn_activate)
        val tvStatus = findViewById<TextView>(R.id.tv_status)

        val tvPrivacy = findViewById<TextView>(R.id.tv_privacy)
        updateStatus(tvStatus, btnActivate)

        tvPrivacy.setOnClickListener {
            showLegalInfo()
        }

        btnActivate.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivityForResult(intent, 2)
                return@setOnClickListener
            }

            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val adminComponent = ComponentName(this, AdminReceiver::class.java)

            if (!dpm.isAdminActive(adminComponent)) {
                val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, getString(R.string.admin_description))
                startActivityForResult(intent, 1)
            } else {
                hideAppIcon()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1) {
            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val adminComponent = ComponentName(this, AdminReceiver::class.java)
            if (dpm.isAdminActive(adminComponent)) {
                hideAppIcon()
            }
        }
    }

    private fun updateStatus(tvStatus: TextView, btnActivate: Button) {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(this, AdminReceiver::class.java)
        
        val isAdmin = dpm.isAdminActive(adminComponent)
        val isOverlayGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(this) else true

        if (isAdmin && isOverlayGranted) {
            tvStatus.text = "Status: READY (Active)"
            btnActivate.text = "Hide App Icon"
        } else if (!isOverlayGranted) {
            tvStatus.text = "Status: Grant Overlay Permission"
            btnActivate.text = "Grant Overlay"
        } else {
            tvStatus.text = "Status: Setup Required"
            btnActivate.text = "Activate & Hide"
        }
    }

    private fun hideAppIcon() {
        val pkg = packageManager
        val componentName = ComponentName(this, MainActivity::class.java)
        pkg.setComponentEnabledSetting(
            componentName,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
        finish()
    }

    private fun showLegalInfo() {
        val message = """
            PRIVACY POLICY
            Screen Shield is completely offline and does not collect, store, or transmit any data.
            
            TERMS & CONDITIONS
            Provided 'as is' by Lucky IT Solutions. We are not liable for any damages arising from use.
            
            Copyright © 2026 Lucky IT Solutions
            Contact: luckychawla@zohomail.in
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Legal Information")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}
