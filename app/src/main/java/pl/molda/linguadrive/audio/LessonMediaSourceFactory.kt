package pl.molda.linguadrive.audio

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.source.ConcatenatingMediaSource2
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.SilenceMediaSource
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy

/**
 * Pozycje z adresem "lesson://…" składa w JEDNĄ ścieżkę z nagrań i ciszy.
 * Dzięki temu cała karta (pytanie + pauza + odpowiedź) to jedna pozycja kolejki,
 * a przyciski "dalej"/"wstecz" działają na poziomie karty, nie fragmentu.
 */
class LessonMediaSourceFactory(context: Context) : MediaSource.Factory {

    private val default = DefaultMediaSourceFactory(context)

    override fun setDrmSessionManagerProvider(provider: DrmSessionManagerProvider): MediaSource.Factory {
        default.setDrmSessionManagerProvider(provider)
        return this
    }

    override fun setLoadErrorHandlingPolicy(policy: LoadErrorHandlingPolicy): MediaSource.Factory {
        default.setLoadErrorHandlingPolicy(policy)
        return this
    }

    override fun getSupportedTypes(): IntArray = default.supportedTypes

    override fun createMediaSource(mediaItem: MediaItem): MediaSource {
        val uri = mediaItem.localConfiguration?.uri
        if (uri?.scheme != "lesson") return default.createMediaSource(mediaItem)

        val parts = CompositionRegistry.get(uri.toString()).orEmpty()
        val builder = ConcatenatingMediaSource2.Builder().setMediaItem(mediaItem)
        if (parts.isEmpty()) {
            builder.add(SilenceMediaSource(500_000L), 500L)
        } else {
            for (part in parts) when (part) {
                is Part.Clip -> builder.add(
                    default.createMediaSource(MediaItem.fromUri(Uri.fromFile(part.file))),
                    part.durationMs,
                )
                is Part.Silence -> builder.add(SilenceMediaSource(part.durationMs * 1000), part.durationMs)
            }
        }
        return builder.build()
    }
}
