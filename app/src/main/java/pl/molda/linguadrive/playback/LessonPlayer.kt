package pl.molda.linguadrive.playback

import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import pl.molda.linguadrive.srs.Rating

/**
 * Nakładka na odtwarzacz, która zamienia przyciski multimediów w oceny:
 *  - "dalej"  (⏭ na kierownicy / w Android Auto) = UMIEM
 *  - "wstecz" (⏮) = NIE UMIEM -> karta wraca za kilka pozycji
 *  - karta skończyła się sama = brak reakcji (traktowane jak "trudne")
 * W trybie głosowym ocenę może wystawić rozpoznawanie mowy ([gradeFromVoice]).
 * Dla wykładów i komunikatów przyciski działają normalnie.
 */
class LessonPlayer(
    private val exo: ExoPlayer,
    private val callbacks: Callbacks,
) : ForwardingPlayer(exo) {

    interface Callbacks {
        fun onGrade(item: MediaItem, rating: Rating)
        fun onRequeue(item: MediaItem)
        fun onItemStarted(item: MediaItem?) {}
        fun onUserAction() {}
    }

    private val graded = HashSet<String>()
    private var lastItem: MediaItem? = null

    init {
        exo.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val previous = lastItem
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && previous != null) {
                    gradeOnce(previous, Rating.NONE)
                }
                lastItem = mediaItem
                callbacks.onItemStarted(mediaItem)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) lastItem?.let { gradeOnce(it, Rating.NONE) }
            }
        })
    }

    fun resetSession() {
        graded.clear()
        lastItem = null
    }

    /** Ocena z rozpoznawania mowy. Nie przewija – po ocenie i tak słychać poprawną odpowiedź. */
    fun gradeFromVoice(item: MediaItem, rating: Rating) {
        if (gradeOnce(item, rating) && rating == Rating.UNKNOWN) callbacks.onRequeue(item)
    }

    override fun seekToNext() = handleNext()
    override fun seekToNextMediaItem() = handleNext()
    override fun seekToPrevious() = handlePrevious()
    override fun seekToPreviousMediaItem() = handlePrevious()

    private fun handleNext() {
        callbacks.onUserAction()
        val item = currentMediaItem
        if (item == null || !isCard(item)) {
            super.seekToNextMediaItem()
            return
        }
        gradeOnce(item, Rating.KNOWN)
        advance()
    }

    private fun handlePrevious() {
        callbacks.onUserAction()
        val item = currentMediaItem
        if (item == null || !isCard(item)) {
            super.seekToPrevious()
            return
        }
        if (gradeOnce(item, Rating.UNKNOWN)) callbacks.onRequeue(item)
        advance()
    }

    private fun advance() {
        if (exo.hasNextMediaItem()) exo.seekToNextMediaItem() else exo.pause()
    }

    /** Zwraca true, jeśli ocena została faktycznie zapisana (każda pozycja oceniana raz). */
    private fun gradeOnce(item: MediaItem, rating: Rating): Boolean {
        if (!isCard(item) || !graded.add(item.mediaId)) return false
        callbacks.onGrade(item, rating)
        return true
    }

    // Przyciski muszą być zawsze aktywne, także na ostatniej karcie.
    override fun getAvailableCommands(): Player.Commands =
        super.getAvailableCommands().buildUpon()
            .addAll(*ALWAYS_AVAILABLE)
            .build()

    override fun isCommandAvailable(command: Int): Boolean =
        command in ALWAYS_AVAILABLE || super.isCommandAvailable(command)

    companion object {
        private val ALWAYS_AVAILABLE = intArrayOf(
            Player.COMMAND_SEEK_TO_NEXT,
            Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
            Player.COMMAND_SEEK_TO_PREVIOUS,
            Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
        )

        fun isCard(item: MediaItem): Boolean = item.mediaId.startsWith("card|")
    }
}
