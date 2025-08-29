package com.codingdrama.androidmediaplayer.utils

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.vectordrawable.graphics.drawable.Animatable2Compat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.request.RequestListener

interface MediaCallback {
    fun onStart()

    /**
     * @param progress current progress in milliseconds or frame index
     * @param extra additional information, e.g., total duration, bitrate, etc.
     */
    fun onProgress(progress: Long, extra: Map<String, Any>? = null)
    fun onComplete()
    fun onError(error: Throwable)
}

/**
 * Example usage:
 * val util = MediaPlaybackUtil(this)
 *
 * util.playVideo(player1, "https://example.com/ad1.mp4", object : MediaCallback {
 *     override fun onStart() { println("Video started") }
 *     override fun onProgress(progress: Long, extra: Map<String, Any>?) {
 *         println("Video at $progress ms, frame=${extra?.get("frame")}")
 *     }
 *     override fun onComplete() { println("Video ended") }
 *     override fun onError(error: Throwable) { error.printStackTrace() }
 * })
 *
 * util.playImage(imageView, R.drawable.ad_image, 5000, object : MediaCallback {
 *     override fun onStart() {}
 *     override fun onProgress(progress: Long, extra: Map<String, Any>?) {
 *         println("Image shown $progress ms (${extra?.get("progressPercent")}%)")
 *     }
 *     override fun onComplete() { println("Image done") }
 *     override fun onError(error: Throwable) {}
 * })
 *
 */
class MediaPlaybackUtil(private val context: Context) {

    fun playVideo(
        player: ExoPlayer?,
        url: String,
        callback: MediaCallback
    ) {
        if (player == null) {
            callback.onError(IllegalArgumentException("Player is null"))
            return
        }

        try {
            val mediaItem = MediaItem.fromUri(url)
            player.setMediaItem(mediaItem)
            player.prepare()
            player.play()

            callback.onStart()

            player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    when (state) {
                        Player.STATE_READY -> {
                            // 可以開始追蹤進度
                        }
                        Player.STATE_ENDED -> {
                            callback.onComplete()
                        }
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    callback.onError(error)
                }
            })

            // report current position periodically
            val handler = Handler(Looper.getMainLooper())
            val updateRunnable = object : Runnable {
                override fun run() {
                    if (player.isPlaying) {
                        val pos = player.currentPosition
                        val extras = mapOf(
                            "frame" to (pos / (1000 / 30))  // 假設 30fps
                        )
                        callback.onProgress(pos, extras)
                    }
                    handler.postDelayed(this, 200)
                }
            }
            handler.post(updateRunnable)

        } catch (e: Exception) {
            callback.onError(e)
        }
    }

    fun playAudio(
        player: ExoPlayer?,
        url: String,
        callback: MediaCallback
    ) {
        playVideo(player, url, callback)
    }

    fun playImage(
        imageView: ImageView,
        resId: Int,
        duration: Long,
        callback: MediaCallback
    ) {
        callback.onStart()
        imageView.setImageResource(resId)

        val handler = Handler(Looper.getMainLooper())
        val startTime = System.currentTimeMillis()
        handler.post(object : Runnable {
            override fun run() {
                val elapsed = System.currentTimeMillis() - startTime
                if (elapsed < duration) {
                    val progress = (elapsed * 100 / duration)
                    callback.onProgress(elapsed, mapOf("progressPercent" to progress))
                    handler.postDelayed(this, 200)
                } else {
                    callback.onComplete()
                }
            }
        })
    }

    /**
     * Image + GIF
     */
    fun playGif(
        imageView: ImageView,
        gifResId: Int,
        callback: MediaCallback
    ) {
        callback.onStart()
        Glide.with(context)
            .asGif()
            .load(gifResId)
            .listener(object : RequestListener<GifDrawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: com.bumptech.glide.request.target.Target<GifDrawable?>,
                    isFirstResource: Boolean
                ): Boolean {
                    callback.onError(e ?: Exception("GIF load failed"))
                    return false
                }

                override fun onResourceReady(
                    resource: GifDrawable,
                    model: Any,
                    target: com.bumptech.glide.request.target.Target<GifDrawable?>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    resource.setLoopCount(1)
                    resource.registerAnimationCallback(object :
                        Animatable2Compat.AnimationCallback() {
                        override fun onAnimationEnd(drawable: Drawable?) {
                            callback.onComplete()
                        }
                    })
                    return false
                }
            })
            .into(imageView)
    }
}
