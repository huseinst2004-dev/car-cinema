package com.carscreen.video

import android.view.Surface
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.Template
import androidx.car.app.navigation.model.NavigationTemplate

class VideoScreen(ctx: CarContext) : Screen(ctx) {

    private var surface: Surface? = null

    init {
        PlayerHolder.ensureLoaded(ctx)
        ctx.getCarService(AppManager::class.java).setSurfaceCallback(object : SurfaceCallback {
            override fun onSurfaceAvailable(container: SurfaceContainer) {
                val s = container.surface ?: return
                surface = s
                val p = PlayerHolder.get(carContext)
                p.setVideoSurface(s)
                p.playWhenReady = true
            }

            override fun onSurfaceDestroyed(container: SurfaceContainer) {
                PlayerHolder.get(carContext).clearVideoSurface()
                surface = null
            }
        })
    }

    override fun onGetTemplate(): Template {
        val p = PlayerHolder.get(carContext)

        fun btn(title: String, onClick: () -> Unit) =
            Action.Builder().setTitle(title).setOnClickListener { onClick() }.build()

        val strip = ActionStrip.Builder()
            .addAction(btn("⏯ تشغيل/إيقاف") { p.playWhenReady = !p.playWhenReady })
            .addAction(btn("⏪ 10") { p.seekTo((p.currentPosition - 10_000).coerceAtLeast(0)) })
            .addAction(btn("10 ⏩") { p.seekTo(p.currentPosition + 10_000) })
            .addAction(btn("⏭ التالي") { if (p.hasNextMediaItem()) p.seekToNextMediaItem() })
            .build()

        return NavigationTemplate.Builder()
            .setActionStrip(strip)
            .setMapActionStrip(ActionStrip.Builder().addAction(Action.PAN).build())
            .build()
    }
}
