package com.nievierov.client.engine.adapter;

import javax.sound.sampled.AudioInputStream;

class FlucAudioAdapter extends BaseAudioAdapter{
    FlucAudioAdapter(String filePath) {
        super(filePath);
    }

    @Override
    public String getFileDetails() {
        try (AudioInputStream pcm = getAudioInputStream()) {
            long uncompressedBytes = pcm.getFrameLength() * pcm.getFormat().getFrameSize();
            long compressedBytes = audioFile.length();
            double ratio = uncompressedBytes > 0
                    ? (1.0 - (double) compressedBytes / uncompressedBytes) * 100
                    : 0;

            return String.format("FLAC Lossless (стиснення %.1f%% від PCM)", ratio);
        } catch (Exception e) {
            return "FLUC (\" + audioFile.getName() + \")";
        }
    }
}
