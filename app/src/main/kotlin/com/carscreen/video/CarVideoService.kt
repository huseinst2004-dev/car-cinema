package com.carscreen.video

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.navigation.NavigationManager
import androidx.car.app.navigation.NavigationManagerCallback
import androidx.car.app.validation.HostValidator

class CarVideoService : CarAppService() {
    // تثبيت جانبي (Sideload): نقبل أي مضيف. لا تنشر هذا على Google Play.
    override fun createHostValidator(): HostValidator = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR

    override fun onCreateSession(): Session = object : Session() {
        override fun onCreateScreen(intent: Intent): Screen {
            // نتصرّف كتطبيق ملاحة نشط: نسجّل مدير الملاحة ونعلن بدء رحلة
            try {
                val nav = carContext.getCarService(NavigationManager::class.java)
                nav.setNavigationManagerCallback(object : NavigationManagerCallback {
                    override fun onStopNavigation() {}
                    override fun onAutoDriveEnabled() {}
                })
                nav.navigationStarted()
            } catch (_: Throwable) {}
            return VideoScreen(carContext)
        }
    }
}
