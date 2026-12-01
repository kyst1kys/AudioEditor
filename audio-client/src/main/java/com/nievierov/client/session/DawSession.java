package com.nievierov.client.session;

import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;
import com.nievierov.client.dto.ProjectDto;
import lombok.Getter;

import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;

public class DawSession {
    private static final DawSession INSTANCE = new DawSession();

    private final Set<DawObserver> observers = new CopyOnWriteArraySet<>();

    private final List<ProjectDto> projectDtos = new ArrayList<>();

    @Getter
    private ProjectDto currentProject;

    private final List<AudioTrackDto> audioTrackDtos = new ArrayList<>();

    @Getter
    private AudioTrackDto currentAudioTrack;

    private final List<AudioClipDto> audioClipDtos = new ArrayList<>();

    @Getter
    private AudioClipDto currentAudioClip;

    private Boolean isPlaying = false;

    private DawSession() {}

    public static DawSession getInstance() {
        return INSTANCE;
    }

    public void addObserver(DawObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    public void removeObserver(DawObserver observer) {
        observers.remove(observer);
    }

    // ============== Projects ==================

    public void setProjects(List<ProjectDto> projectDtos) {
        this.projectDtos.clear();
        if (projectDtos != null) {
            this.projectDtos.addAll(projectDtos);
        }
        notifyProjectsUpdated();
    }

    public void addProject(ProjectDto projectDto) {
        if (projectDto != null) {
            this.projectDtos.add(projectDto);
            notifyProjectsUpdated();
            selectProject(projectDto);
        }
    }

    public void selectProject(ProjectDto projectDto) {
        this.currentProject = projectDto;
        this.currentAudioTrack = null;
        this.currentAudioClip = null;
        this.audioTrackDtos.clear();
        this.audioClipDtos.clear();
        this.isPlaying = false;

        notifyProjectSelected();
    }

    public void removeProject(UUID projectId) {
        if (projectId == null) return;

        boolean removed = this.projectDtos.removeIf(p -> p.id().equals(projectId));
        if (removed) {
            notifyProjectsUpdated();
        }

        if (this.currentProject != null && this.currentProject.id().equals(projectId)) {
            selectProject(null);
        }
    }

    // =============== AudioTrack ===================

    public void setTracks(List<AudioTrackDto> tracks) {
        this.audioTrackDtos.clear();
        if (tracks != null) {
            this.audioTrackDtos.addAll(tracks);
        }
        notifyTracksUpdated();
    }

    public void addTrack(AudioTrackDto track) {
        if (track != null) {
            this.audioTrackDtos.add(track);
            notifyTracksUpdated();
            selectTrack(track);
        }
    }

    public void updateTrack(AudioTrackDto updatedTrack) {
        if (updatedTrack == null) return;

        for (int i = 0; i < audioTrackDtos.size(); i++) {
            if (audioTrackDtos.get(i).id().equals(updatedTrack.id())) {
                audioTrackDtos.set(i, updatedTrack);
                break;
            }
        }

        if (currentAudioTrack != null && currentAudioTrack.id().equals(updatedTrack.id())) {
            this.currentAudioTrack = updatedTrack;
        }

        notifyTrackUpdated(updatedTrack);
    }

    public void removeTrack(AudioTrackDto track) {
        if (track == null || track.id() == null) return;

        boolean removed = this.audioTrackDtos.removeIf(t -> t.id().equals(track.id()));
        if (!removed) return;

        if (this.currentAudioTrack != null && this.currentAudioTrack.id().equals(track.id())) {
            selectTrack(null);
        }
        notifyTracksUpdated();
    }

    public void selectTrack(AudioTrackDto track) {
        this.currentAudioTrack = track;
        this.currentAudioClip = null;
        this.audioClipDtos.clear();

        notifyTrackSelected();
        notifyClipsUpdated();
    }

    // =============== AudioClip ===================

    public void setClips(List<AudioClipDto> clips) {
        this.audioClipDtos.clear();
        if (clips != null) {
            this.audioClipDtos.addAll(clips);
        }
        this.currentAudioClip = null;
        notifyClipsUpdated();
    }

    public void addClip(AudioClipDto clip) {
        if (clip != null) {
            this.audioClipDtos.add(clip);
            notifyClipsUpdated();
            selectClip(clip);
        }
    }

    public void removeClip(AudioClipDto clip) {
        if (clip == null || clip.id() == null) return;

        boolean removed = this.audioClipDtos.removeIf(c -> c.id().equals(clip.id()));
        if (!removed) return;

        if (this.currentAudioClip != null && this.currentAudioClip.id().equals(clip.id())) {
            selectClip(null);
        }
        notifyClipsUpdated();
    }

    public void selectClip(AudioClipDto clip) {
        this.currentAudioClip = clip;
        notifyClipSelected();
    }

    // =============== Playback ===================

    public void setPlaying(boolean playing) {
        if (this.isPlaying != playing) {
            this.isPlaying = playing;
            notifyPlaybackStateChanged();
        }
    }

    // ============ Getters ================

    public List<ProjectDto> getProjectDtos() {
        return Collections.unmodifiableList(this.projectDtos);
    }

    public List<AudioTrackDto> getAudioTrackDtos() {
        return Collections.unmodifiableList(this.audioTrackDtos);
    }

    public List<AudioClipDto> getAudioClipDtos() {
        return Collections.unmodifiableList(this.audioClipDtos);
    }

    public boolean isPlaying() {
        return Boolean.TRUE.equals(this.isPlaying);
    }

    // ============ Notifications ================

    private void notifyProjectsUpdated() {
        List<ProjectDto> snapshot = getProjectDtos();
        for (DawObserver observer : observers) {
            observer.onProjectsUpdated(snapshot);
        }
    }

    private void notifyProjectSelected() {
        for (DawObserver observer : observers) {
            observer.onProjectSelected(currentProject);
        }
    }

    private void notifyTracksUpdated() {
        List<AudioTrackDto> snapshot = getAudioTrackDtos();
        for (DawObserver observer : observers) {
            observer.onTracksUpdated(snapshot);
        }
    }

    private void notifyTrackSelected() {
        for (DawObserver observer : observers) {
            observer.onTrackSelected(currentAudioTrack);
        }
    }

    private void notifyTrackUpdated(AudioTrackDto track) {
        for (DawObserver observer : observers) {
            observer.onTrackUpdated(track);
        }
    }

    private void notifyClipsUpdated() {
        List<AudioClipDto> snapshot = getAudioClipDtos();
        for (DawObserver observer : observers) {
            observer.onClipsUpdated(snapshot);
        }
    }

    private void notifyClipSelected() {
        for (DawObserver observer : observers) {
            observer.onClipSelected(currentAudioClip);
        }
    }

    private void notifyPlaybackStateChanged() {
        boolean playingState = isPlaying();
        for (DawObserver observer : observers) {
            observer.onPlaybackStateChanged(playingState);
        }
    }
}