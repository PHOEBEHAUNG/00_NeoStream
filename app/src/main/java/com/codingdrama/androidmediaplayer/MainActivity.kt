package com.codingdrama.androidmediaplayer

import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.codingdrama.androidmediaplayer.databinding.ActivityMainBinding
import com.codingdrama.androidmediaplayer.utils.MediaCallback
import com.codingdrama.androidmediaplayer.utils.MediaPlaybackUtil
import kotlin.getValue

class MainActivity : AppCompatActivity() {
    private val viewBinding by lazy(LazyThreadSafetyMode.NONE) {
        ActivityMainBinding.inflate(layoutInflater)
    }

    var mediaPlaybackUtil: MediaPlaybackUtil? = null
    var player1: ExoPlayer? = null
    var player2: ExoPlayer? = null
    var playerView1: PlayerView? = null
    var playerView2: PlayerView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        mediaPlaybackUtil = MediaPlaybackUtil(this)
        player1 = ExoPlayer.Builder(this).build()
        player2 = ExoPlayer.Builder(this).build()
        playerView1 = findViewById(R.id.player_view1)
        playerView2 = findViewById(R.id.player_view2)
    }

    override fun onResume() {
        super.onResume()

        mediaPlaybackUtil?.playVideo(player1, "https://storage.googleapis.com/wvmedia/clear/h264/tears/tears.mpd", object : MediaCallback {
            override fun onStart() { println("Video started") }
            override fun onProgress(progress: Long, extra: Map<String, Any>?) {
                println("Video at $progress ms, frame=${extra?.get("frame")}")
            }
            override fun onComplete() { println("Video ended") }
            override fun onError(error: Throwable) { error.printStackTrace() }
        })

        val playerView = findViewById<PlayerView>(R.id.player_view1)
        playerView.player = player1

        mediaPlaybackUtil?.playVideo(player2, "https://storage.googleapis.com/exoplayer-test-media-1/mkv/android-screens-lavf-56.36.100-aac-avc-main-1280x720.mkv", object : MediaCallback {
            override fun onStart() { println("Video started") }
            override fun onProgress(progress: Long, extra: Map<String, Any>?) {
                println("Video at $progress ms, frame=${extra?.get("frame")}")
            }
            override fun onComplete() { println("Video ended") }
            override fun onError(error: Throwable) { error.printStackTrace() }
        })

        val playerView2 = findViewById<PlayerView>(R.id.player_view2)
        playerView2.player = player2
    }

    override fun onStop() {
        super.onStop()
        playerView1?.onPause()
        playerView2?.onPause()

        releasePlayer()
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseAdsLoader()
    }

    fun releasePlayer() {
        player1?.release()
        player1 = null
        playerView1?.setPlayer( /* player= */null)

        player2?.release()
        player2 = null
        playerView2?.setPlayer( /* player= */null)
    }

    private fun releaseAdsLoader() {
        playerView1?.adViewGroup?.removeAllViews()
        playerView2?.adViewGroup?.removeAllViews()
    }
}