package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTimestamp
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.model.SaTonic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

data class SwaraToken(
    val devanagari: String,
    val roman: String,
    val semitoneOffset: Int,
    val durationMs: Int,
    val beatIndex: Int = -1,
    val sustainFromPrevious: Boolean = false,
    val taalAccent: TaalAccent? = null,
    val isRest: Boolean = false
)

enum class TaalAccent { SAM, TAALI, KHAALI, BEAT }

data class TaalMatra(
    val matraNumber: Int,
    val bolDevanagari: String,
    val bolRoman: String,
    val vibhagMarker: String,
    val accentType: TaalAccent
)

data class PlaybackState(
    val isPlaying: Boolean = false,
    val activeStreamId: String? = null,
    val activeTokenIndex: Int = -1,
    val activeMatraIndex: Int = -1,
    val isPianoReference: Boolean = false,
    val activeSaTonic: SaTonic = SaTonic.G_SHARP,
    val isTanpuraPlaying: Boolean = false
)

data class RecordingState(
    val isRecording: Boolean = false,
    val elapsedMs: Long = 0L,
    val amplitude: Float = 0f,
    val lastRecordedPath: String? = null,
    val lastRecordedDurationMs: Long = 0L,
    val errorMessage: String? = null
)

object NotationParser {
    fun parseSwaraTokens(encoded: String): List<SwaraToken> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split(";").mapNotNull { raw ->
            val parts = raw.trim().split("|")
            if (parts.size < 3) return@mapNotNull null
            val dev = parts[0].trim()
            val rom = parts[1].trim()
            val semi = parts[2].trim().toIntOrNull() ?: 0
            val dur = parts.getOrNull(3)?.trim()?.toIntOrNull() ?: 450
            if (dev == "," || rom == ",") {
                SwaraToken(",", ",", semi, dur, isRest = true)
            } else {
                SwaraToken(dev, rom, semi, dur)
            }
        }
    }

    fun parseTaalGrid(encoded: String): List<TaalMatra> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split(";").mapIndexedNotNull { idx, raw ->
            val parts = raw.trim().split("|")
            if (parts.size < 4) return@mapIndexedNotNull null
            val num = parts[0].trim().toIntOrNull() ?: (idx + 1)
            val bolDev = parts[1].trim()
            val bolRom = parts[2].trim()
            val marker = parts[3].trim()
            val accent = when (parts.getOrNull(4)?.trim()?.uppercase()) {
                "SAM" -> TaalAccent.SAM
                "TAALI" -> TaalAccent.TAALI
                "KHAALI" -> TaalAccent.KHAALI
                else -> TaalAccent.BEAT
            }
            TaalMatra(num, bolDev, bolRom, marker, accent)
        }
    }
}

class NaadAudioEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private var tanpuraJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var mediaRecorder: MediaRecorder? = null
    private var recordingJob: Job? = null
    private var currentRecordingFile: File? = null
    private var recordingStartMs: Long = 0L

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _recordingState = MutableStateFlow(RecordingState())
    val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()

    private val sampleRate = 22050
    private val tanpuraGeneration = AtomicLong(0L)
    private val playbackGeneration = AtomicLong(0L)

    private data class PlaybackFrameCue(
        val startFrame: Long,
        val endFrame: Long,
        val tokenIndex: Int,
        val matraIndex: Int
    )

    private fun buildStreamAudioTrack(
        targetMinBytes: Int,
        lowLatency: Boolean = false
    ): AudioTrack {
        val frameSizeBytes = 2 // CHANNEL_OUT_MONO (1) * ENCODING_PCM_16BIT (2 bytes)
        val rawMin = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val safeMin = if (rawMin > 0) rawMin else sampleRate
        var bufferBytes = maxOf(safeMin, targetMinBytes)
        val remainder = bufferBytes % frameSizeBytes
        if (remainder != 0) {
            bufferBytes += frameSizeBytes - remainder
        }
        val builder = AudioTrack.Builder()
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
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
        if (lowLatency && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
        }
        return builder.build()
    }

    private val isEmulatorAudioPipeline: Boolean by lazy {
        Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.startsWith("unknown") ||
            Build.HARDWARE.contains("goldfish") ||
            Build.HARDWARE.contains("ranchu") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for") ||
            Build.PRODUCT.contains("sdk_gphone") ||
            Build.PRODUCT.contains("emulator")
    }

    private fun playbackHeadFrames(track: AudioTrack): Long =
        track.playbackHeadPosition.toLong() and 0xFFFFFFFFL

    /**
     * Estimates the audio frame actually reaching the listener's speaker rather than the
     * AudioFlinger / virtual HAL write pointer (which leads audible sound by buffer + host latency).
     */
    private fun audiblePlaybackFrames(track: AudioTrack, timestamp: AudioTimestamp): Long {
        val head = playbackHeadFrames(track)
        val hostPipelineCompensationFrames = if (isEmulatorAudioPipeline) {
            (sampleRate * 0.16).toLong()
        } else {
            0L
        }
        val hasTimestamp = try {
            track.getTimestamp(timestamp)
        } catch (_: Exception) {
            false
        }
        if (hasTimestamp && timestamp.framePosition > 0L) {
            val elapsedNs = (System.nanoTime() - timestamp.nanoTime).coerceAtLeast(0L)
            val interpolated = timestamp.framePosition + ((elapsedNs * sampleRate) / 1_000_000_000L)
            return interpolated.coerceAtMost(head) - hostPipelineCompensationFrames
        }
        if (head <= 0L) return -1L
        val bufferDelayFrames = track.bufferSizeInFrames.toLong().coerceAtLeast(0L)
        val estimated = head - bufferDelayFrames - hostPipelineCompensationFrames
        return if (estimated >= 0L) estimated else 0L
    }

    private fun writeAllSamples(
        track: AudioTrack,
        data: ShortArray,
        offset: Int,
        count: Int
    ): Int {
        var writtenTotal = 0
        while (writtenTotal < count) {
            val written = track.write(
                data,
                offset + writtenTotal,
                count - writtenTotal,
                AudioTrack.WRITE_BLOCKING
            )
            if (written <= 0) break
            writtenTotal += written
        }
        return writtenTotal
    }

    private suspend fun awaitPlaybackHead(
        track: AudioTrack,
        targetFrames: Long,
        maxWaitMs: Long
    ) {
        val deadline = System.currentTimeMillis() + maxWaitMs
        while (System.currentTimeMillis() < deadline) {
            val head = try {
                playbackHeadFrames(track)
            } catch (_: Exception) {
                break
            }
            if (head >= targetFrames) {
                val tailMs = if (isEmulatorAudioPipeline) 220L else 90L
                delay(tailMs)
                break
            }
            delay(16L)
        }
    }

    /**
     * Starts or restarts a gentle continuous Pa–Sa–Sa–Sa Tanpura drone tuned to [saTonic].
     * Runs independently so it can accompany Bandish, Aroh/Avroh/Pakad, Taal, or solo Riyaaz.
     */
    fun startTanpura(saTonic: SaTonic) {
        val gen = tanpuraGeneration.incrementAndGet()
        tanpuraJob?.cancel()
        _playbackState.value = _playbackState.value.copy(
            isTanpuraPlaying = true,
            activeSaTonic = saTonic
        )
        tanpuraJob = scope.launch {
            var track: AudioTrack? = null
            try {
                track = buildStreamAudioTrack(targetMinBytes = 16384)
                track.play()

                // Traditional 4-string vocal tanpura cycle: Mandra Pa, Madhya Sa, Madhya Sa, Mandra Sa
                val saHz = 440.0 * 2.0.pow((saTonic.midiNote - 69) / 12.0) / 2.0 // warm vocal base
                val cyclePcm = synthesizeTanpuraCycle(saHz)

                while (isActive) {
                    val chunkSize = 2048
                    var offset = 0
                    while (offset < cyclePcm.size && isActive) {
                        val len = minOf(chunkSize, cyclePcm.size - offset)
                        track.write(cyclePcm, offset, len)
                        offset += len
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NaadAudioEngine", "Tanpura error", e)
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Exception) {
                }
                if (tanpuraGeneration.get() == gen) {
                    _playbackState.value = _playbackState.value.copy(isTanpuraPlaying = false)
                }
            }
        }
    }

    fun stopTanpura() {
        tanpuraGeneration.incrementAndGet()
        tanpuraJob?.cancel()
        tanpuraJob = null
        _playbackState.value = _playbackState.value.copy(isTanpuraPlaying = false)
    }

    fun toggleTanpura(saTonic: SaTonic) {
        if (_playbackState.value.isTanpuraPlaying) {
            stopTanpura()
        } else {
            startTanpura(saTonic)
        }
    }

    fun playSingleTablaBol(accent: TaalAccent, saTonic: SaTonic, streamId: String = "single_bol") {
        val previousJob = playbackJob
        stopPlaybackOnly()
        val gen = playbackGeneration.incrementAndGet()
        playbackJob = scope.launch {
            previousJob?.join()
            if (playbackGeneration.get() != gen) return@launch
            _playbackState.value = _playbackState.value.copy(
                isPlaying = true,
                activeStreamId = streamId,
                activeSaTonic = saTonic
            )
            var track: AudioTrack? = null
            try {
                track = buildStreamAudioTrack(targetMinBytes = 8192, lowLatency = false)
                val baseFreq = 440.0 * 2.0.pow((saTonic.midiNote - 69) / 12.0)
                val pcm = synthesizeTablaBol(accent, baseFreq, 420)
                val primed = track.write(pcm, 0, pcm.size, AudioTrack.WRITE_NON_BLOCKING).coerceAtLeast(0)
                track.play()
                if (primed < pcm.size) {
                    writeAllSamples(track, pcm, primed, pcm.size - primed)
                }
                awaitPlaybackHead(track, targetFrames = pcm.size.toLong(), maxWaitMs = 600L)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NaadAudioEngine", "Single bol error", e)
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Exception) {
                }
                if (playbackGeneration.get() == gen) {
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        activeStreamId = null,
                        activeTokenIndex = -1,
                        activeMatraIndex = -1
                    )
                }
            }
        }
    }

    fun playSwaraSequence(
        streamId: String,
        tokens: List<SwaraToken>,
        saTonic: SaTonic,
        isPianoReference: Boolean = true
    ) {
        if (tokens.isEmpty()) return
        val previousJob = playbackJob
        stopPlaybackOnly()
        val gen = playbackGeneration.incrementAndGet()
        playbackJob = scope.launch {
            previousJob?.join()
            if (playbackGeneration.get() != gen) return@launch
            _playbackState.value = _playbackState.value.copy(
                isPlaying = true,
                activeStreamId = streamId,
                activeTokenIndex = -1,
                activeMatraIndex = -1,
                isPianoReference = isPianoReference,
                activeSaTonic = saTonic
            )
            var track: AudioTrack? = null
            var cueWatcher: Job? = null
            try {
                track = buildStreamAudioTrack(targetMinBytes = 8192, lowLatency = false)
                val activeTrack = track
                val cues = CopyOnWriteArrayList<PlaybackFrameCue>()
                var framesWritten = 0L
                var startedPlayback = false

                cueWatcher = launch {
                    var lastToken = -2
                    var lastMatra = -2
                    val timestamp = AudioTimestamp()
                    while (isActive && playbackGeneration.get() == gen) {
                        val head = try {
                            audiblePlaybackFrames(activeTrack, timestamp)
                        } catch (_: Exception) {
                            break
                        }
                        if (head < 0L) {
                            delay(16L)
                            continue
                        }
                        var currentCue: PlaybackFrameCue? = null
                        for (i in cues.indices) {
                            val cue = cues[i]
                            if (head >= cue.startFrame) {
                                currentCue = cue
                            } else {
                                break
                            }
                        }
                        if (currentCue != null &&
                            (currentCue.tokenIndex != lastToken || currentCue.matraIndex != lastMatra)
                        ) {
                            lastToken = currentCue.tokenIndex
                            lastMatra = currentCue.matraIndex
                            _playbackState.value = _playbackState.value.copy(
                                activeTokenIndex = lastToken,
                                activeMatraIndex = lastMatra
                            )
                        }
                        delay(16L)
                    }
                }

                var index = 0
                while (index < tokens.size && isActive) {
                    val startToken = tokens[index]
                    if (startToken.isRest) {
                        val restSamples = ((sampleRate * (startToken.durationMs / 1000.0)).toInt()).coerceAtLeast(1024)
                        val silence = ShortArray(restSamples)
                        val startFrame = framesWritten
                        val endFrame = framesWritten + restSamples
                        cues.add(
                            PlaybackFrameCue(
                                startFrame = startFrame,
                                endFrame = endFrame,
                                tokenIndex = -1,
                                matraIndex = -1
                            )
                        )
                        if (!startedPlayback) {
                            val primed = activeTrack.write(silence, 0, restSamples, AudioTrack.WRITE_NON_BLOCKING).coerceAtLeast(0)
                            activeTrack.play()
                            startedPlayback = true
                            if (primed < restSamples) {
                                writeAllSamples(activeTrack, silence, primed, restSamples - primed)
                            }
                        } else {
                            writeAllSamples(activeTrack, silence, 0, restSamples)
                        }
                        framesWritten = endFrame
                        index++
                        continue
                    }

                    var endExclusive = index + 1
                    var totalDurationMs = startToken.durationMs
                    while (
                        endExclusive < tokens.size &&
                        !tokens[endExclusive].isRest &&
                        tokens[endExclusive].sustainFromPrevious &&
                        tokens[endExclusive].semitoneOffset == startToken.semitoneOffset
                    ) {
                        totalDurationMs += tokens[endExclusive].durationMs
                        endExclusive++
                    }

                    val midi = saTonic.midiNote + startToken.semitoneOffset
                    val freqHz = 440.0 * 2.0.pow((midi - 69) / 12.0)
                    val fullPcm = synthesizePianoNote(freqHz, totalDurationMs)

                    val saBaseFreq = 440.0 * 2.0.pow((saTonic.midiNote - 69) / 12.0)

                    // Slice the continuous waveform per token and record exact frame cues so
                    // focus highlights follow audible presentation frames rather than write time.
                    var sampleOffset = 0
                    for (segIdx in index until endExclusive) {
                        if (!isActive) break
                        val segToken = tokens[segIdx]
                        val isLast = segIdx == endExclusive - 1
                        val segSamples = if (isLast) {
                            fullPcm.size - sampleOffset
                        } else {
                            ((sampleRate * (segToken.durationMs / 1000.0)).toInt())
                                .coerceIn(1, (fullPcm.size - sampleOffset).coerceAtLeast(1))
                        }
                        if (segSamples > 0) {
                            val startFrame = framesWritten
                            val endFrame = framesWritten + segSamples
                            cues.add(
                                PlaybackFrameCue(
                                    startFrame = startFrame,
                                    endFrame = endFrame,
                                    tokenIndex = segIdx,
                                    matraIndex = if (segToken.beatIndex >= 0) segToken.beatIndex else segIdx
                                )
                            )
                            val accent = segToken.taalAccent
                            val chunk = if (accent != null) {
                                val mixed = ShortArray(segSamples)
                                val cue = synthesizeSoftTablaCue(
                                    accent,
                                    saBaseFreq,
                                    minOf(segSamples, (sampleRate * 0.24).toInt())
                                )
                                for (k in 0 until segSamples) {
                                    val melody = fullPcm[sampleOffset + k].toInt()
                                    val perc = if (k < cue.size) cue[k].toInt() else 0
                                    mixed[k] = (melody + perc).coerceIn(-32767, 32767).toShort()
                                }
                                mixed
                            } else {
                                null
                            }
                            if (!startedPlayback) {
                                val src = chunk ?: fullPcm
                                val srcOff = if (chunk != null) 0 else sampleOffset
                                val primed = activeTrack.write(src, srcOff, segSamples, AudioTrack.WRITE_NON_BLOCKING).coerceAtLeast(0)
                                activeTrack.play()
                                startedPlayback = true
                                if (primed < segSamples) {
                                    writeAllSamples(activeTrack, src, srcOff + primed, segSamples - primed)
                                }
                            } else {
                                if (chunk != null) {
                                    writeAllSamples(activeTrack, chunk, 0, segSamples)
                                } else {
                                    writeAllSamples(activeTrack, fullPcm, sampleOffset, segSamples)
                                }
                            }
                            framesWritten = endFrame
                            sampleOffset += segSamples
                        }
                    }

                    index = endExclusive
                }
                if (!startedPlayback) {
                    activeTrack.play()
                }
                val totalMs = ((framesWritten * 1000L) / sampleRate).coerceAtLeast(250L) + 600L
                awaitPlaybackHead(activeTrack, targetFrames = framesWritten, maxWaitMs = totalMs)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NaadAudioEngine", "Playback error", e)
            } finally {
                cueWatcher?.cancel()
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Exception) {
                }
                if (playbackGeneration.get() == gen) {
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        activeStreamId = null,
                        activeTokenIndex = -1,
                        activeMatraIndex = -1,
                        activeSaTonic = saTonic
                    )
                }
            }
        }
    }

    fun playSingleSwara(token: SwaraToken, saTonic: SaTonic, streamId: String = "single_swara") {
        val isolatedId = if (streamId.startsWith("single_")) streamId else "single_$streamId"
        playSwaraSequence(
            streamId = isolatedId,
            tokens = listOf(token.copy(durationMs = 520)),
            saTonic = saTonic,
            isPianoReference = true
        )
    }

    fun playTaalCycle(
        streamId: String,
        matras: List<TaalMatra>,
        tempoMsPerBeat: Int = 520,
        saTonic: SaTonic = SaTonic.G_SHARP
    ) {
        if (matras.isEmpty()) return
        val previousJob = playbackJob
        stopPlaybackOnly()
        val gen = playbackGeneration.incrementAndGet()
        playbackJob = scope.launch {
            previousJob?.join()
            if (playbackGeneration.get() != gen) return@launch
            _playbackState.value = _playbackState.value.copy(
                isPlaying = true,
                activeStreamId = streamId,
                activeMatraIndex = 0,
                isPianoReference = false,
                activeSaTonic = saTonic
            )
            var track: AudioTrack? = null
            var cueWatcher: Job? = null
            try {
                track = buildStreamAudioTrack(targetMinBytes = 8192, lowLatency = false)
                val activeTrack = track
                val cues = CopyOnWriteArrayList<PlaybackFrameCue>()
                var framesWritten = 0L

                cueWatcher = launch {
                    var lastMatra = 0
                    val timestamp = AudioTimestamp()
                    while (isActive && playbackGeneration.get() == gen) {
                        val head = try {
                            audiblePlaybackFrames(activeTrack, timestamp)
                        } catch (_: Exception) {
                            break
                        }
                        var currentCue: PlaybackFrameCue? = null
                        for (i in cues.indices) {
                            val cue = cues[i]
                            if (head >= cue.startFrame) {
                                currentCue = cue
                            } else {
                                break
                            }
                        }
                        if (currentCue != null && currentCue.matraIndex != lastMatra) {
                            lastMatra = currentCue.matraIndex
                            _playbackState.value = _playbackState.value.copy(activeMatraIndex = lastMatra)
                        }
                        delay(16L)
                    }
                }

                activeTrack.play()
                val baseFreq = 440.0 * 2.0.pow((saTonic.midiNote - 69) / 12.0)

                for (cycle in 0 until 2) {
                    for ((index, matra) in matras.withIndex()) {
                        if (!isActive) break
                        val pcm = synthesizeTablaBol(matra.accentType, baseFreq, tempoMsPerBeat)
                        val startFrame = framesWritten
                        val endFrame = framesWritten + pcm.size
                        cues.add(
                            PlaybackFrameCue(
                                startFrame = startFrame,
                                endFrame = endFrame,
                                tokenIndex = index,
                                matraIndex = index
                            )
                        )
                        activeTrack.write(pcm, 0, pcm.size)
                        framesWritten = endFrame
                    }
                    if (!isActive) break
                }
                val totalMs = ((framesWritten * 1000L) / sampleRate).coerceAtLeast(250L) + 350L
                awaitPlaybackHead(activeTrack, targetFrames = framesWritten, maxWaitMs = totalMs)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NaadAudioEngine", "Taal playback error", e)
            } finally {
                cueWatcher?.cancel()
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Exception) {
                }
                if (playbackGeneration.get() == gen) {
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        activeStreamId = null,
                        activeTokenIndex = -1,
                        activeMatraIndex = -1,
                        activeSaTonic = saTonic
                    )
                }
            }
        }
    }

    fun playAudioFileOrUri(streamId: String, pathOrUri: String, onError: (String) -> Unit = {}) {
        stopPlaybackOnly()
        playbackJob = scope.launch {
            _playbackState.value = _playbackState.value.copy(
                isPlaying = true,
                activeStreamId = streamId,
                isPianoReference = false
            )
            try {
                withContext(Dispatchers.Main) {
                    val player = MediaPlayer()
                    mediaPlayer = player
                    if (pathOrUri.startsWith("content://")) {
                        player.setDataSource(context, Uri.parse(pathOrUri))
                    } else {
                        player.setDataSource(pathOrUri)
                    }
                    player.setOnCompletionListener {
                        stopPlaybackOnly()
                    }
                    player.setOnErrorListener { _, _, _ ->
                        stopPlaybackOnly()
                        onError("Unable to play selected audio.")
                        true
                    }
                    player.prepare()
                    player.start()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NaadAudioEngine", "MediaPlayer error", e)
                stopPlaybackOnly()
                onError(e.localizedMessage ?: "Audio playback failed.")
            }
        }
    }

    fun startRecording() {
        stopAll()
        try {
            val dir = File(context.filesDir, "recordings").apply { mkdirs() }
            val outFile = File(dir, "naad_rec_${System.currentTimeMillis()}.m4a")
            currentRecordingFile = outFile

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            recordingStartMs = System.currentTimeMillis()
            _recordingState.value = RecordingState(isRecording = true)

            recordingJob = scope.launch {
                while (isActive && mediaRecorder != null) {
                    val amp = try {
                        ((mediaRecorder?.maxAmplitude ?: 0) / 32767f).coerceIn(0.05f, 1f)
                    } catch (_: Exception) {
                        0.1f
                    }
                    val elapsed = System.currentTimeMillis() - recordingStartMs
                    _recordingState.value = _recordingState.value.copy(
                        elapsedMs = elapsed,
                        amplitude = amp
                    )
                    delay(80)
                }
            }
        } catch (e: Exception) {
            Log.e("NaadAudioEngine", "Mic recording start failed", e)
            currentRecordingFile?.delete()
            currentRecordingFile = null
            mediaRecorder = null
            _recordingState.value = RecordingState(
                errorMessage = "Microphone unavailable: ${e.localizedMessage ?: "Permission or hardware error"}"
            )
        }
    }

    fun stopRecording(): Pair<String, Long>? {
        recordingJob?.cancel()
        recordingJob = null
        val elapsed = (System.currentTimeMillis() - recordingStartMs).coerceAtLeast(1000L)
        val file = currentRecordingFile
        try {
            mediaRecorder?.stop()
        } catch (e: Exception) {
            Log.w("NaadAudioEngine", "Recorder stop warning", e)
        } finally {
            try {
                mediaRecorder?.release()
            } catch (_: Exception) {
            }
            mediaRecorder = null
        }
        if (file != null && file.exists() && file.length() > 0L) {
            _recordingState.value = RecordingState(
                isRecording = false,
                elapsedMs = 0L,
                amplitude = 0f,
                lastRecordedPath = file.absolutePath,
                lastRecordedDurationMs = elapsed
            )
            return file.absolutePath to elapsed
        } else {
            _recordingState.value = RecordingState()
            return null
        }
    }

    fun stopPlaybackOnly() {
        playbackGeneration.incrementAndGet()
        playbackJob?.cancel()
        playbackJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        _playbackState.value = _playbackState.value.copy(
            isPlaying = false,
            activeStreamId = null,
            activeTokenIndex = -1,
            activeMatraIndex = -1
        )
    }

    fun stopAll() {
        stopPlaybackOnly()
        stopTanpura()
        if (_recordingState.value.isRecording) {
            stopRecording()
        }
    }

    private fun synthesizePianoNote(freqHz: Double, durationMs: Int): ShortArray {
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1024)
        val samples = ShortArray(numSamples)
        val attackSamples = (sampleRate * 0.014).toInt().coerceAtLeast(1)
        val releaseStart = (numSamples * 0.78).toInt()
        val decayRate = if (durationMs > 1200) 0.95 else 2.2

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // Warm piano harmonic blend (fundamental + 2nd + 3rd + gentle 4th)
            val fundamental = sin(2.0 * PI * freqHz * t)
            val h2 = 0.36 * sin(2.0 * PI * freqHz * 2.0 * t)
            val h3 = 0.14 * sin(2.0 * PI * freqHz * 3.0 * t)
            val h4 = 0.05 * sin(2.0 * PI * freqHz * 4.0 * t)
            val rawWave = (fundamental + h2 + h3 + h4) / 1.55

            val env = when {
                i < attackSamples -> i.toDouble() / attackSamples
                i > releaseStart -> {
                    val rem = (numSamples - i).toDouble() / (numSamples - releaseStart).coerceAtLeast(1)
                    rem * exp(-decayRate * t)
                }
                else -> exp(-decayRate * t)
            }
            samples[i] = (rawWave * env * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    private fun synthesizeTablaBol(accent: TaalAccent, baseFreqHz: Double, durationMs: Int): ShortArray {
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1024)
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val signal = when (accent) {
                TaalAccent.SAM -> {
                    // Resonant Dha (Dayan Sa + Bayan bass glide)
                    val bayan = 0.65 * sin(2.0 * PI * (72.0 + 38.0 * exp(-18.0 * t)) * t) * exp(-6.5 * t)
                    val dayan = 0.55 * sin(2.0 * PI * baseFreqHz * t) * exp(-9.0 * t)
                    bayan + dayan
                }
                TaalAccent.TAALI -> {
                    // Bright Tin / Dhin
                    val bayan = 0.35 * sin(2.0 * PI * 82.0 * t) * exp(-9.0 * t)
                    val dayan = 0.65 * sin(2.0 * PI * (baseFreqHz * 1.12) * t) * exp(-10.5 * t)
                    bayan + dayan
                }
                TaalAccent.KHAALI -> {
                    // Dry Na / Kat crisp snap
                    val snap = 0.55 * sin(2.0 * PI * (baseFreqHz * 1.48) * t) * exp(-24.0 * t)
                    snap
                }
                TaalAccent.BEAT -> {
                    // Gentle soft bols
                    0.42 * sin(2.0 * PI * baseFreqHz * t) * exp(-14.0 * t)
                }
            }
            samples[i] = (signal * 24000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    /**
     * Gentle tabla cue mixed softly underneath Bandish melody notation.
     */
    private fun synthesizeSoftTablaCue(accent: TaalAccent, baseFreqHz: Double, numSamples: Int): ShortArray {
        val out = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val signal = when (accent) {
                TaalAccent.SAM -> {
                    val bayan = 0.62 * sin(2.0 * PI * (72.0 + 34.0 * exp(-18.0 * t)) * t) * exp(-8.5 * t)
                    val dayan = 0.36 * sin(2.0 * PI * baseFreqHz * t) * exp(-13.0 * t)
                    bayan + dayan
                }
                TaalAccent.TAALI -> {
                    val click = 0.42 * sin(2.0 * PI * (baseFreqHz * 1.15) * t) * exp(-18.0 * t)
                    val low = 0.20 * sin(2.0 * PI * 86.0 * t) * exp(-15.0 * t)
                    click + low
                }
                TaalAccent.KHAALI -> {
                    0.34 * sin(2.0 * PI * (baseFreqHz * 1.52) * t) * exp(-28.0 * t)
                }
                TaalAccent.BEAT -> {
                    0.16 * sin(2.0 * PI * (baseFreqHz * 0.92) * t) * exp(-26.0 * t)
                }
            }
            out[i] = (signal * 10500.0).toInt().coerceIn(-16000, 16000).toShort()
        }
        return out
    }

    /**
     * Warm 4-string vocal tanpura drone loop (Mandra Pa -> Madhya Sa -> Madhya Sa -> Mandra Sa)
     * with soft jawari-inspired overtones and smooth fade envelope so the drone loops seamlessly.
     */
    private fun synthesizeTanpuraCycle(saHz: Double): ShortArray {
        val stringPeriodSec = 1.45
        val cycleSec = stringPeriodSec * 4.0
        val totalSamples = (sampleRate * cycleSec).toInt()
        val buf = DoubleArray(totalSamples)

        // Ratios for Pa (lower fifth = 0.75), Sa (1.0), Sa (1.0), Mandra Sa (0.5)
        val strings = listOf(0.75, 1.0, 1.0, 0.5)
        val decaySamples = (sampleRate * 4.6).toInt()

        strings.forEachIndexed { idx, ratio ->
            val startSample = (idx * stringPeriodSec * sampleRate).toInt()
            val freq = saHz * ratio
            for (n in 0 until decaySamples) {
                val t = n.toDouble() / sampleRate
                val attack = (t / 0.09).coerceIn(0.0, 1.0)
                val env = attack * exp(-0.78 * t)
                // Gentle rich overtone blend resembling plucked tanpura shimmer
                val shimmer = 1.0 + 0.08 * sin(2.0 * PI * 1.7 * t)
                val wave = (
                    0.50 * sin(2.0 * PI * freq * t) +
                        0.28 * sin(2.0 * PI * freq * 2.0 * t) * shimmer +
                        0.16 * sin(2.0 * PI * freq * 3.0 * t) +
                        0.09 * sin(2.0 * PI * freq * 4.0 * t) +
                        0.04 * sin(2.0 * PI * freq * 5.0 * t)
                    )
                val pos = (startSample + n) % totalSamples
                buf[pos] += wave * env
            }
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            out[i] = (buf[i] * 3800.0).toInt().coerceIn(-18000, 18000).toShort()
        }
        return out
    }
}
