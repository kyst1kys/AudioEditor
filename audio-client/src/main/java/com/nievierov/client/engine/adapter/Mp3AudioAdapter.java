package com.nievierov.client.engine.adapter;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import java.util.Map;

class Mp3AudioAdapter extends BaseAudioAdapter{
    Mp3AudioAdapter(String filePath) {
        super(filePath);
    }

    @Override
    public Long getDurationMs() {
        try {
            AudioFileFormat fileFormat = AudioSystem.getAudioFileFormat(audioFile);
            Map<String, Object> properties = fileFormat.properties();
            Long microseconds = (Long) properties.get("duration");

            return microseconds != null ? microseconds / 1000 : getDurationMs();
        } catch (Exception e) {
            throw new IllegalArgumentException("Не вдалося прочитати метадані файлу: " + audioFile.getName(), e);
        }
    }

    @Override
    public String getFileDetails() {
        try {
            Map<String, Object> props = AudioSystem.getAudioFileFormat(audioFile).properties();
            String title = (String) props.getOrDefault("title", audioFile.getName());
            String author = (String) props.getOrDefault("author", "Unknown Artist");
            Integer bps = (Integer) props.get("mp3.bitrate.nominal.bps");
            int kbps = bps != null ? bps / 1000 : 0;

            return String.format("MP3 [%d kbps] — %s - %s", kbps, author, title);
        } catch (Exception e) {
            return "MP3 (\" + audioFile.getName() + \")";
        }


    }
}
