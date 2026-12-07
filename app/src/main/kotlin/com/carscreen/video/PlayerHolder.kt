package com.carscreen.video

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/** مشغّل واحد مشترك بين شاشة الهاتف وشاشة السيارة. */
object PlayerHolder {
    private var player: ExoPlayer? = null

    fun get(ctx: Context): ExoPlayer {
        player?.let { return it }
        val p = ExoPlayer.Builder(ctx.applicationContext).build()
        p.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build(),
            true
        )
        p.repeatMode = Player.REPEAT_MODE_OFF
        player = p
        return p
    }

    /** يحمّل القائمة المحفوظة إن لم يكن هناك شيء محمّل. */
    fun ensureLoaded(ctx: Context) {
        val p = get(ctx)
        if (p.mediaItemCount > 0) return
        val items = Store.load(ctx)
        if (items.isEmpty()) return
        p.setMediaItems(items.map { MediaItem.fromUri(Uri.parse(it)) })
        p.prepare()
    }

    fun reload(ctx: Context) {
        val p = get(ctx)
        p.stop()
        p.clearMediaItems()
        ensureLoaded(ctx)
    }
}

object Store {
    private const val PREFS = "carscreen"
    private const val KEY = "items"

    fun load(ctx: Context): List<String> =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "")!!.split("\n").filter { it.isNotBlank() }

    fun save(ctx: Context, items: List<String>) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, items.joinToString("\n")).apply()
    }
}
