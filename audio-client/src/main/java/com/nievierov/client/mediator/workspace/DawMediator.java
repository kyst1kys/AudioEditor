package com.nievierov.client.mediator.workspace;

import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;

import java.io.File;

public interface DawMediator {
    // Події панелі доріжок
    void onRefreshTracksRequested();
    void onCreateTrackRequested();
    void onTrackSelected(AudioTrackDto track);
    void onToggleMuteRequested();
    void onTrackVolumeChanged(double newVolume);
    void onDeleteTrackRequested();

    // Події панелі кліпів
    void onAddClipRequested(File audioFile);
    void onClipSelected(AudioClipDto clip);
    void onDeleteClipRequested();

    // Події панелі плеєра та навігації
    void onTogglePlayRequested();
    void onStopPlaybackRequested();
}
