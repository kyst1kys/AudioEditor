package com.nievierov.client.engine.adapter;

import javax.sound.sampled.AudioInputStream;

public interface AudioAdapter {
    AudioInputStream getAudioInputStream() throws Exception;
    Long getDurationMs();
    String getFileDetails();

    static AudioAdapter create(String filePath) {
        if (filePath == null || !filePath.contains(".")) {
            throw new IllegalArgumentException("Некоректний шлях до файлу: " + filePath);
        }

        String extension = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();

        return switch (extension) {
            case "wav" -> new WavAudioAdapter(filePath);
            case "mp3" -> new Mp3AudioAdapter(filePath);
            case "ogg" -> new OggAudioAdapter(filePath);
            case "fluc" -> new FlucAudioAdapter(filePath);
            default -> throw new UnsupportedOperationException("Формат не підтримується");
        };
    }
}
