package com.example.sinewave

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.PI
import kotlin.math.sin

class MainActivity : AppCompatActivity() {

    private var audioTrack: AudioTrack? = null
    private var isPlaying = false
    private var playbackThread: Thread? = null

    private val sampleRate = 44100
    private val frequency = 440.0   // A4

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        startSineWave()
    }

    private fun startSineWave() {
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        isPlaying = true
        audioTrack?.play()

        playbackThread = Thread {
            val buffer = ShortArray(bufferSize)
            var phase = 0.0
            val phaseIncrement = 2.0 * PI * frequency / sampleRate

            while (isPlaying) {
                for (i in buffer.indices) {
                    buffer[i] = (sin(phase) * Short.MAX_VALUE).toInt().toShort()
                    phase += phaseIncrement
                    if (phase >= 2.0 * PI) phase -= 2.0 * PI
                }
                audioTrack?.write(buffer, 0, buffer.size)
            }
        }.also { it.start() }
    }

    private fun stopSineWave() {
        isPlaying = false
        playbackThread?.join(500)
        playbackThread = null

        audioTrack?.stop()
        audioTrack?.release()
        audioTrack = null
    }

    override fun onDestroy() {
        stopSineWave()
        super.onDestroy()
    }
}
