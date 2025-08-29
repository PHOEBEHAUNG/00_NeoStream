package com.codingdrama.androidmediaplayer.utils

import android.content.Context
import android.widget.ImageView
import androidx.media3.exoplayer.ExoPlayer

sealed class AdItem {
    data class Video(val url: String, val player: ExoPlayer) : AdItem()
    data class Audio(val url: String, val player: ExoPlayer) : AdItem()
    data class Image(val resId: Int, val duration: Long, val imageView: ImageView) : AdItem()
    data class Gif(val resId: Int, val imageView: ImageView) : AdItem()
    // add Lottie, WebView, Text support if needed
}

/**
 * Example usage:
 * // Create ExoPlayer instances
 * val player1 = ExoPlayer.Builder(this).build()
 * val player2 = ExoPlayer.Builder(this).build()
 *
 * val util = MediaPlaybackUtil(this)
 * val sequencePlayer = AdSequencePlayer(this, util)
 *
 * // set Ad items
 * val adItems = listOf(
 *     AdItem.Video("https://example.com/ad1.mp4", player1),
 *     AdItem.Image(R.drawable.ad_image, 5000, binding.imageView),
 *     AdItem.Gif(R.drawable.ad_gif, binding.gifView),
 *     AdItem.Video("https://example.com/ad2.mp4", player2)
 * )
 *
 * sequencePlayer.setAdItems(adItems, object : MediaCallback {
 *     override fun onStart() { println("Ad started") }
 *     override fun onProgress(progress: Long, extra: Map<String, Any>?) {
 *         println("Ad progress: $progress ms, extra=$extra")
 *     }
 *     override fun onComplete() { println("All Ads completed") }
 *     override fun onError(error: Throwable) { error.printStackTrace() }
 * })
 *
 * sequencePlayer.start()
 *
 */
class AdSequencePlayer(
    private val context: Context,
    private val util: MediaPlaybackUtil
) {
    private var currentIndex = 0
    private var items: List<AdItem> = emptyList()
    private var sequenceCallback: MediaCallback? = null

    fun setAdItems(adItems: List<AdItem>, callback: MediaCallback) {
        items = adItems
        currentIndex = 0
        sequenceCallback = callback
    }

    fun start() {
        if (items.isEmpty()) {
            sequenceCallback?.onError(Exception("No Ad Items"))
            return
        }
        playItem(items[currentIndex])
    }

    private fun playItem(item: AdItem) {
        when (item) {
            is AdItem.Video -> util.playVideo(item.player, item.url, makeItemCallback())
            is AdItem.Audio -> util.playAudio(item.player, item.url, makeItemCallback())
            is AdItem.Image -> util.playImage(item.imageView, item.resId, item.duration, makeItemCallback())
            is AdItem.Gif -> util.playGif(item.imageView, item.resId, makeItemCallback())
        }
    }

    private fun makeItemCallback(): MediaCallback {
        return object : MediaCallback {
            override fun onStart() {
                sequenceCallback?.onStart()
            }

            override fun onProgress(progress: Long, extra: Map<String, Any>?) {
                sequenceCallback?.onProgress(progress, extra)
            }

            override fun onComplete() {
                currentIndex++
                if (currentIndex < items.size) {
                    playItem(items[currentIndex])
                } else {
                    sequenceCallback?.onComplete()
                }
            }

            override fun onError(error: Throwable) {
                sequenceCallback?.onError(error)
            }
        }
    }
}
