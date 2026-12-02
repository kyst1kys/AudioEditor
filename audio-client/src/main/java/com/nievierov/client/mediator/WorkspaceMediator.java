package com.nievierov.client.mediator;

import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;
import com.nievierov.client.dto.ProjectDto;
import com.nievierov.client.engine.AudioEngine;
import com.nievierov.client.engine.adapter.AudioAdapter;
import com.nievierov.client.mediator.workspace.ClipsPanelComponent;
import com.nievierov.client.mediator.workspace.DawMediator;
import com.nievierov.client.mediator.workspace.TracksPanelComponent;
import com.nievierov.client.mediator.workspace.TransportBarComponent;
import com.nievierov.client.service.AudioApiService;
import com.nievierov.client.session.DawSession;
import javafx.application.Platform;

import java.io.File;
import java.util.List;

public class WorkspaceMediator implements DawMediator {

    private final AudioApiService audioApiService;
    private final AudioEngine audioEngine;
    private final DawSession session;

    private TracksPanelComponent tracksPanel;
    private ClipsPanelComponent clipsPanel;
    private TransportBarComponent transportBar;

    public WorkspaceMediator(AudioApiService audioApiService, AudioEngine audioEngine, DawSession session) {
        this.audioApiService = audioApiService;
        this.audioEngine = audioEngine;
        this.session = session;
    }

    public void registerColleagues(
            TracksPanelComponent tracksPanel,
            ClipsPanelComponent clipsPanel,
            TransportBarComponent transportBar
    ) {
        this.tracksPanel = tracksPanel;
        this.clipsPanel = clipsPanel;
        this.transportBar = transportBar;
    }

    // ==================== КООРДИНАЦІЯ ДОРІЖОК ====================

    @Override
    public void onRefreshTracksRequested() {
        ProjectDto project = session.getCurrentProject();
        if (project == null) return;

        transportBar.setStatusMessage("Завантаження доріжок...");
        audioApiService.getAllTracks(project.id())
                .thenAccept(tracks -> Platform.runLater(() -> {
                    session.setTracks(tracks);
                    transportBar.setStatusMessage("Доріжок у проєкті: " + tracks.size());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> transportBar.setStatusMessage("Помилка завантаження доріжок: " + ex.getMessage()));
                    return null;
                });
    }

    @Override
    public void onCreateTrackRequested() {
        ProjectDto project = session.getCurrentProject();
        if (project == null) return;

        transportBar.setStatusMessage("Створення доріжки...");
        audioApiService.createTrack(project.id())
                .thenAccept(createdTrack -> Platform.runLater(() -> {
                    session.addTrack(createdTrack);
                    transportBar.setStatusMessage("Додано нову доріжку (ID: " + createdTrack.id() + ")");
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> transportBar.setStatusMessage("Помилка створення доріжки: " + ex.getMessage()));
                    return null;
                });
    }

    @Override
    public void onTrackSelected(AudioTrackDto track) {
        if (track != null && !track.equals(session.getCurrentAudioTrack())) {
            session.selectTrack(track);
        }
    }

    @Override
    public void onToggleMuteRequested() {
        AudioTrackDto current = session.getCurrentAudioTrack();
        if (current == null) {
            transportBar.setStatusMessage("Спочатку оберіть доріжку.");
            return;
        }

        boolean newMuteState = !Boolean.TRUE.equals(current.isMuted());
        AudioTrackDto updatedDto = new AudioTrackDto(
                current.id(),
                current.volume(),
                newMuteState,
                current.projectId()
        );

        audioApiService.updateTrack(current.id(), updatedDto)
                .thenAccept(saved -> Platform.runLater(() -> {
                    session.updateTrack(saved);
                    transportBar.setStatusMessage("Mute для доріжки ID " + saved.id() + ": " + saved.isMuted());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> transportBar.setStatusMessage("Помилка оновлення Mute: " + ex.getMessage()));
                    return null;
                });
    }

    @Override
    public void onTrackVolumeChanged(double newVolume) {
        AudioTrackDto current = session.getCurrentAudioTrack();
        if (current == null) return;

        AudioTrackDto updatedDto = new AudioTrackDto(
                current.id(),
                newVolume,
                current.isMuted(),
                current.projectId()
        );

        audioApiService.updateTrack(current.id(), updatedDto)
                .thenAccept(saved -> Platform.runLater(() -> {
                    session.updateTrack(saved);
                    transportBar.setStatusMessage("Гучність доріжки ID " + saved.id() + ": " + saved.volume());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> transportBar.setStatusMessage("Помилка зміни гучності: " + ex.getMessage()));
                    return null;
                });
    }

    @Override
    public void onDeleteTrackRequested() {
        AudioTrackDto current = session.getCurrentAudioTrack();
        if (current == null) {
            transportBar.setStatusMessage("Оберіть доріжку для видалення.");
            return;
        }

        onStopPlaybackRequested();

        audioApiService.deleteTrack(current.id())
                .thenRun(() -> Platform.runLater(() -> {
                    session.removeTrack(current);
                    transportBar.setStatusMessage("Доріжку видалено.");
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> transportBar.setStatusMessage("Помилка видалення: " + ex.getMessage()));
                    return null;
                });
    }

    // ==================== КООРДИНАЦІЯ КЛІПІВ ====================

    private void loadClipsForTrack(AudioTrackDto track) {
        transportBar.setStatusMessage("Завантаження кліпів...");
        audioApiService.getClipsByTrack(track.id())
                .thenAccept(clips -> Platform.runLater(() -> {
                    session.setClips(clips);
                    transportBar.setStatusMessage("Завантажено кліпів: " + clips.size());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> transportBar.setStatusMessage("Помилка завантаження кліпів: " + ex.getMessage()));
                    return null;
                });
    }

    @Override
    public void onAddClipRequested(File selectedFile) {
        AudioTrackDto track = session.getCurrentAudioTrack();
        if (track == null) {
            transportBar.setStatusMessage("Спочатку оберіть доріжку.");
            return;
        }
        if (selectedFile == null) return;

        long durationMs;
        try {
            durationMs = AudioAdapter.create(selectedFile.getAbsolutePath()).getDurationMs();
        } catch (Exception e) {
            transportBar.setStatusMessage("Непідтримуваний або пошкоджений файл: " + e.getMessage());
            return;
        }

        transportBar.setStatusMessage("Додавання кліпу " + selectedFile.getName() + "...");
        audioApiService.createClip(track.id(), selectedFile.getAbsolutePath(), durationMs)
                .thenAccept(createdClip -> Platform.runLater(() -> {
                    session.addClip(createdClip);
                    transportBar.setStatusMessage("Додано кліп: " + selectedFile.getName());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> transportBar.setStatusMessage("Помилка додавання кліпу: " + ex.getMessage()));
                    return null;
                });
    }

    @Override
    public void onClipSelected(AudioClipDto clip) {
        if (clip != null && !clip.equals(session.getCurrentAudioClip())) {
            session.selectClip(clip);
        }
    }

    @Override
    public void onDeleteClipRequested() {
        AudioClipDto clip = session.getCurrentAudioClip();
        if (clip == null) {
            transportBar.setStatusMessage("Оберіть кліп для видалення.");
            return;
        }

        onStopPlaybackRequested();

        audioApiService.deleteClip(clip.id())
                .thenRun(() -> Platform.runLater(() -> {
                    session.removeClip(clip);
                    transportBar.setStatusMessage("Кліп видалено.");
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> transportBar.setStatusMessage("Помилка видалення кліпу: " + ex.getMessage()));
                    return null;
                });
    }

    // ==================== КООРДИНАЦІЯ ПЛЕЄРА ====================

    @Override
    public void onTogglePlayRequested() {
        if (session.isPlaying() || audioEngine.isPlaying()) {
            onStopPlaybackRequested();
            transportBar.setStatusMessage("Відтворення зупинено.");
            return;
        }

        if (session.getCurrentAudioTrack() == null) {
            transportBar.setStatusMessage("Оберіть доріжку для відтворення.");
            return;
        }

        if (session.getAudioClipDtos().isEmpty()) {
            transportBar.setStatusMessage("На обраній доріжці немає кліпів.");
            return;
        }

        session.setPlaying(true);
        audioEngine.playFromSession();
        transportBar.setStatusMessage("Відтворення кліпів (" + session.getAudioClipDtos().size() + " шт.)...");
    }

    @Override
    public void onStopPlaybackRequested() {
        if (audioEngine.isPlaying()) {
            audioEngine.stop();
        }
        if (session.isPlaying()) {
            session.setPlaying(false);
        }
    }

    // ==================== СИНХРОНІЗАЦІЯ СТАНУ КОЛЕГ ====================

    public void syncTracksUpdated(List<AudioTrackDto> tracks) {
        tracksPanel.setTracks(tracks, session.getCurrentAudioTrack());
    }

    public void syncTrackSelected(AudioTrackDto track) {
        onStopPlaybackRequested();
        tracksPanel.syncTrackControls(track);

        if (track == null) {
            clipsPanel.displayTrackInfo(null, 0);
        } else {
            int trackNumber = tracksPanel.getTrackNumber(track);
            clipsPanel.displayTrackInfo(track, trackNumber);
            loadClipsForTrack(track);
        }
    }

    public void syncTrackUpdated(AudioTrackDto track) {
        boolean isCurrent = track.equals(session.getCurrentAudioTrack());
        tracksPanel.updateTrackItem(track, isCurrent);
        if (isCurrent) {
            int trackNumber = tracksPanel.getTrackNumber(track);
            clipsPanel.displayTrackInfo(track, trackNumber);
        }
    }

    public void syncClipsUpdated(List<AudioClipDto> clips) {
        clipsPanel.setClips(clips, session.getCurrentAudioClip());
    }

    public void syncClipSelected(AudioClipDto clip) {
        clipsPanel.setSelectedClip(clip);
    }

    public void syncPlaybackState(boolean isPlaying) {
        transportBar.updatePlaybackState(isPlaying);
    }
}