package com.nievierov.client.engine.adapter;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import java.util.Map;

class OggAudioAdapter extends BaseAudioAdapter {
    OggAudioAdapter(String filePath) {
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
            Integer bps = (Integer) props.get("ogg.bitrate.nominal.bps");
            int kbps = bps != null ? bps / 1000 : 0;

            return String.format("OGG Vorbis [%d kbps] — %s", kbps, title);
        } catch (Exception e) {
            return "OGG (\" + audioFile.getName() + \")";
        }


    }

}
