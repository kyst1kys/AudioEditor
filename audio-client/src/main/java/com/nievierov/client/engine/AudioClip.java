package com.nievierov.client.engine;

import com.nievierov.client.engine.adapter.AudioAdapter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter @Setter
public class AudioClip {
    private Long id;

    private String sourceFilePath;

    private Long startTimeMs = 0L;

    private Long durationMs = 0L;

    private Long startOffsetMs = 0L;

    private AudioAdapter audioAdapter;

    private String fileDetails;

    public AudioClip(String sourceFilePath) {
        this.sourceFilePath = sourceFilePath;
        this.audioAdapter = AudioAdapter.create(sourceFilePath);
        this.durationMs = audioAdapter.getDurationMs();
        this.fileDetails = audioAdapter.getFileDetails();
    }
}
