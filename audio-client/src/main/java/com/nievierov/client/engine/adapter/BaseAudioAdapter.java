package com.nievierov.client.engine.adapter;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;

abstract class BaseAudioAdapter implements AudioAdapter{
    protected final File audioFile;

    protected BaseAudioAdapter(String filePath) {
        this.audioFile = new File(filePath);
        if (!audioFile.exists()) {
            throw new IllegalArgumentException("Аудіофайл не знайдено: " + filePath);
        }
    }

    protected AudioInputStream convertToPcm(AudioInputStream sourceStream) {
        AudioFormat baseFormat = sourceStream.getFormat();
        AudioFormat decodedFormat = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                baseFormat.getSampleRate(),
                16,
                baseFormat.getChannels(),
                baseFormat.getChannels() * 2,
                baseFormat.getSampleRate(),
                false
        );

        return AudioSystem.getAudioInputStream(decodedFormat, sourceStream);
    }

    @Override
    public AudioInputStream getAudioInputStream() throws Exception {
        return convertToPcm(AudioSystem.getAudioInputStream(audioFile));
    }

    @Override
    public Long getDurationMs() {
        try (AudioInputStream stream = getAudioInputStream()) {
            AudioFormat format = stream.getFormat();
            long frames = stream.getFrameLength();
            if (frames > 0 && format.getFrameRate() > 0) {
                return (long) ((frames / format.getFrameRate()) * 1000);
            }
            return 0L; // Якщо бібліотека не віддає frameLength напряму
        } catch (Exception e) {
            throw new IllegalArgumentException("Не вдалося прочитати метадані файлу: " + audioFile.getName(), e);
        }
    }
}
