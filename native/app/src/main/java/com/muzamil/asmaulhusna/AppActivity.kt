package com.muzamil.asmaulhusna

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.muzamil.asmaulhusna.data.Settings

class AppActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge to edge: the theme makes the bars transparent (no deprecated Window colour
        // setters, unlike enableEdgeToEdge); AppRoot picks light or dark bar icons.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        Settings.load(this)
        Analytics.init(this)
        Daily.take(intent)
        setContent { AppRoot() }
        checkForUpdate()
        askForNotifications()
        Daily.schedule(this)
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) LauncherIcon.applyPending(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Daily.take(intent)
    }

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        Analytics.log("notification_permission", "granted" to granted.toString())
    }

    /**
     * The daily reminder is on by default; on Android 13 and later it needs the
     * notification permission, asked for once. Turning the reminder on in Settings
     * asks again if it was refused.
     */
    private fun askForNotifications() {
        if (Build.VERSION.SDK_INT < 33 || Settings.askedNotifications || !Settings.reminder || Daily.canNotify(this)) return
        Settings.askedNotifications = true
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    /** Asks for the notification permission, or opens the app's notification settings if Android won't ask. */
    fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) ||
            Build.VERSION.SDK_INT >= 33 && !Settings.askedNotifications
        ) {
            Settings.askedNotifications = true
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startActivity(
                Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName),
            )
        }
    }

    /**
     * Asks Google Play whether a newer release exists, downloads it in the background
     * (flexible update) and installs once ready. Fails silently when offline,
     * sideloaded or in debug builds.
     */
    private fun checkForUpdate() {
        val manager = runCatching { AppUpdateManagerFactory.create(this) }.getOrNull() ?: return
        manager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE ||
                !info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) return@addOnSuccessListener
            lateinit var listener: InstallStateUpdatedListener
            listener = InstallStateUpdatedListener { state ->
                if (state.installStatus() == InstallStatus.DOWNLOADED) {
                    manager.unregisterListener(listener)
                    manager.completeUpdate()
                }
            }
            manager.registerListener(listener)
            runCatching {
                manager.startUpdateFlow(info, this, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build())
            }
        }
    }
}
