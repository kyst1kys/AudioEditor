package com.nievierov.client.session;

import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;
import com.nievierov.client.dto.ProjectDto;

import java.util.List;

public interface DawObserver {
    default void  onProjectsUpdated(List<ProjectDto> updatedProjectDtos) {}
    default void onProjectSelected(ProjectDto projectDto) {}

    default void onTracksUpdated(List<AudioTrackDto> tracks) {}
    default void onTrackSelected(AudioTrackDto track) {}
    default void onTrackUpdated(AudioTrackDto track) {} // спрацює при Mute / зміні гучності / перейменуванні

    default void onClipsUpdated(List<AudioClipDto> clips) {}
    default void onClipSelected(AudioClipDto clip) {}

    default void onPlaybackStateChanged(boolean isPlaying) {}
}
