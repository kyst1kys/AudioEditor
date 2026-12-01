package com.nievierov.client.engine;

import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;
import com.nievierov.client.session.DawObserver;
import com.nievierov.client.session.DawSession;
import javafx.application.Platform;
import lombok.Getter;

import javax.sound.sampled.*;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AudioEngine implements DawObserver {
    private static final AudioEngine INSTANCE = new AudioEngine();

    private final ExecutorService audioExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r,  "Audio-Playback-Thread");
                t.setDaemon(true);
                t.setPriority(Thread.MAX_PRIORITY);
                return t;
            }
    );

    @Getter
    private volatile boolean isPlaying = false;

    private volatile AudioTrack currentEngineTrack;

    private SourceDataLine audioLine;

    private AudioEngine() {
        DawSession.getInstance().addObserver(this);
        System.out.println("[AudioEngine] Singleton-екземпляр ініціалізовано.");
    }

    public static AudioEngine getInstance() {
        return INSTANCE;
    }

    @Override
    public void onTrackUpdated(AudioTrackDto trackDto) {
        // Оновлюємо Mute/гучність ТІЛЬКИ якщо ця доріжка прямо зараз грає
        if (isPlaying && currentEngineTrack != null && trackDto != null && trackDto.id().equals(currentEngineTrack.getId())) {
            currentEngineTrack.setIsMuted(trackDto.isMuted());
            currentEngineTrack.setVolume(trackDto.volume());
        }
    }

    public void playFromSession() {
        DawSession session = DawSession.getInstance();
        AudioTrackDto trackDto = session.getCurrentAudioTrack();
        List<AudioClipDto> clipDtos = session.getAudioClipDtos();

        if (trackDto == null || clipDtos.isEmpty()) {
            Platform.runLater(() -> session.setPlaying(false));
            return;
        }

        // Збираємо доменні об'єкти рушія ОДИН РАЗ перед стартом звуку
        // коли буде мікшер, будемо створювати список доріжок, щоб передавати його у play
        AudioTrack audioTrack = buildAudioTrack(trackDto, clipDtos);

        play(audioTrack);
    }

    private AudioTrack buildAudioTrack(AudioTrackDto trackDto, List<AudioClipDto> clipDtos) {
        AudioTrack audioTrack = new AudioTrack();
        audioTrack.setId(trackDto.id());
        audioTrack.setVolume(trackDto.volume());
        audioTrack.setIsMuted(trackDto.isMuted());

        for (AudioClipDto dto : clipDtos) {
            AudioClip clip = new AudioClip(dto.sourceFilePath());
            clip.setId(dto.id());
            clip.setStartTimeMs(dto.startTimeMs());
            clip.setStartOffsetMs(dto.startOffsetMs());
            if (dto.durationMs() != null && dto.durationMs() > 0) {
                clip.setDurationMs(dto.durationMs());
            }
            audioTrack.addClip(clip);
        }

        return audioTrack;
    }

    // в майбутньому будемо передавати трек, утворений аудіомікшером
    public void play(AudioTrack audioTrack) {
        if (isPlaying) {
            stop();
        }

        if (audioTrack == null || audioTrack.getAudioClips().isEmpty()) {
            System.out.println("[AudioEngine] На доріжці немає кліпів для відтворення.");
            Platform.runLater(() -> DawSession.getInstance().setPlaying(false));
            return;
        }

        this.currentEngineTrack = audioTrack;
        this.isPlaying = true;
        audioExecutor.submit(() -> runPlayback(audioTrack));
    }
    public void stop() {
        isPlaying = false;
        if (audioLine != null) {
            audioLine.stop();
            audioLine.close();
        }
        currentEngineTrack = null;
    }

    public void runPlayback(AudioTrack audioTrack) {
        System.out.println("[AudioEngine] Старт відтворення доріжки ID: " + audioTrack.getId());

        byte[] buffer = new byte[4096];
        byte[] silenceBuffer = new byte[4096];
        Arrays.fill(silenceBuffer, (byte) 0); // Заповнюємо буфер тиші нулями

        for (AudioClip audioClip : audioTrack.getAudioClips()) {
            if (!isPlaying) {
                break; // Якщо натиснули stop(), виходимо з циклу кліпів
            }

            System.out.println("[AudioEngine] Відтворення кліпу: " + audioClip.getSourceFilePath());

            try (AudioInputStream stream = audioClip.getAudioAdapter().getAudioInputStream()) {
                AudioFormat format = stream.getFormat();
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);

                audioLine = (SourceDataLine) AudioSystem.getLine(info);
                // Вказуємо ОС виділити буфер приблизно на 8192 байти, щоб зменшити затримку після кнопки Mute
                int systemBufferSize = 8192;
                audioLine.open(format, systemBufferSize);
                audioLine.start();

                int bytesRead;

                while (isPlaying && (bytesRead = stream.read(buffer, 0, buffer.length)) != -1) {
                    if (Boolean.TRUE.equals(audioTrack.getIsMuted())) {
                        audioLine.write(silenceBuffer, 0, bytesRead);
                    } else {
                        audioLine.write(buffer, 0, bytesRead);
                    }
                }

                if (isPlaying) {
                    audioLine.drain();
                }

                audioLine.stop();
                audioLine.close();

            } catch (Exception e) {
                System.err.println("[AudioEngine] Помилка під час відтворення кліпу: " + e.getMessage());
                isPlaying = false;
                currentEngineTrack = null;
                Platform.runLater(() -> DawSession.getInstance().setPlaying(false));
            }
        }

        // Зупиняємо загальний статус тільки після того, як програли всі кліпи
        if (isPlaying) {
            isPlaying = false;
            currentEngineTrack = null;
            System.out.println("[AudioEngine] Відтворення всіх кліпів на доріжці завершено.");
            Platform.runLater(() -> DawSession.getInstance().setPlaying(false));
        }
    }
}