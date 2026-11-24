package com.nievierov.client.engine.adapter;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;


class WavAudioAdapter extends BaseAudioAdapter {
    WavAudioAdapter(String filePath) {
        super(filePath);
    }

    @Override
    public AudioInputStream getAudioInputStream() throws Exception {
        AudioInputStream rawStream = AudioSystem.getAudioInputStream(audioFile);
        // Якщо файл 24/32 біти — приводимо до 16-bit PCM, якщо вже 16 — віддаємо як є
        if (rawStream.getFormat().getSampleSizeInBits() != 16) {
            return convertToPcm(rawStream);
        }
        return rawStream;
    }

    @Override
    public String getFileDetails() {
        try {
            AudioFormat fmt = AudioSystem.getAudioFileFormat(audioFile).getFormat();
            int bitrateKbps = (int) (fmt.getSampleRate() * fmt.getSampleSizeInBits() * fmt.getChannels() / 1000);
            return String.format("WAV (Uncompressed PCM, %d-bit, %.1f kHz, %d kbps)",
                    fmt.getSampleSizeInBits(), fmt.getSampleRate() / 1000f, bitrateKbps);
        } catch (Exception e) {
            return "WAV (\" + audioFile.getName() + \")";
        }
    }
}
