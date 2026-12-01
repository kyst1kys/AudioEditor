package com.nievierov.client.controller;

import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;
import com.nievierov.client.dto.ProjectDto;
import com.nievierov.client.engine.AudioEngine;
import com.nievierov.client.engine.adapter.AudioAdapter;
import com.nievierov.client.service.AudioApiService;
import com.nievierov.client.session.DawObserver;
import com.nievierov.client.session.DawSession;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

public class WorkspaceController implements DawObserver {

    @FXML private Label projectTitleLabel;
    @FXML private Label playbackStatusLabel;
    @FXML private Button playToggleButton;

    @FXML private ListView<AudioTrackDto> tracksListView;

    @FXML private Label selectedTrackLabel;
    @FXML private Button addClipButton;
    @FXML private Button deleteClipButton;
    @FXML private ListView<AudioClipDto> clipsListView;

    @FXML private Label statusLabel;

    private final AudioApiService audioApiService = new AudioApiService();
    private final AudioEngine audioEngine = AudioEngine.getInstance();
    private final DawSession session = DawSession.getInstance();

    @FXML
    public void initialize() {
        session.addObserver(this);

        tracksListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(AudioTrackDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String muteTag = Boolean.TRUE.equals(item.isMuted()) ? " [MUTED]" : "";
                    setText("Доріжка #" + (getIndex() + 1) + "  |  Vol: " + item.volume() + muteTag);
                }
            }
        });

        tracksListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(session.getCurrentAudioTrack())) {
                session.selectTrack(newVal);
            }
        });

        clipsListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(AudioClipDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String fileName = Paths.get(item.sourceFilePath()).getFileName().toString();
                    double seconds = item.durationMs() != null ? item.durationMs() / 1000.0 : 0.0;
                    setText(String.format("%d. %s  (%.1f с)", getIndex() + 1, fileName, seconds));
                }
            }
        });

        clipsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(session.getCurrentAudioClip())) {
                session.selectClip(newVal);
            }
        });

        ProjectDto currentProject = session.getCurrentProject();
        if (currentProject != null) {
            projectTitleLabel.setText("Проєкт: " + currentProject.name() + " (" + currentProject.sampleRate() + " Hz)");
            handleRefreshTracks();
        }
    }

    // ==================== РОБОТА З ДОРІЖКАМИ ====================

    @FXML
    private void handleRefreshTracks() {
        ProjectDto project = session.getCurrentProject();
        if (project == null) return;

        statusLabel.setText("Завантаження доріжок...");
        audioApiService.getAllTracks(project.id())
                .thenAccept(tracks -> Platform.runLater(() -> {
                    session.setTracks(tracks);
                    statusLabel.setText("Доріжок у проєкті: " + tracks.size());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка завантаження доріжок: " + ex.getMessage()));
                    return null;
                });
    }

    @FXML
    private void handleCreateTrack() {
        ProjectDto project = session.getCurrentProject();
        if (project == null) return;

        statusLabel.setText("Створення доріжки...");
        audioApiService.createTrack(project.id())
                .thenAccept(createdTrack -> Platform.runLater(() -> {
                    session.addTrack(createdTrack);
                    statusLabel.setText("Додано нову доріжку (ID: " + createdTrack.id() + ")");
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка створення доріжки: " + ex.getMessage()));
                    return null;
                });
    }

    @FXML
    private void handleToggleMute() {
        AudioTrackDto current = session.getCurrentAudioTrack();
        if (current == null) {
            statusLabel.setText("Спочатку оберіть доріжку.");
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
                    statusLabel.setText("Mute для доріжки ID " + saved.id() + ": " + saved.isMuted());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка оновлення Mute: " + ex.getMessage()));
                    return null;
                });
    }

    @FXML
    private void handleDeleteTrack() {
        AudioTrackDto current = session.getCurrentAudioTrack();
        if (current == null) {
            statusLabel.setText("Оберіть доріжку для видалення.");
            return;
        }

        stopAudioPlayback();

        audioApiService.deleteTrack(current.id())
                .thenRun(() -> Platform.runLater(() -> {
                    session.removeTrack(current);
                    statusLabel.setText("Доріжку видалено.");
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка видалення: " + ex.getMessage()));
                    return null;
                });
    }

    // ==================== РОБОТА З КЛІПАМИ ====================

    private void loadClipsForTrack(AudioTrackDto track) {
        statusLabel.setText("Завантаження кліпів...");
        audioApiService.getClipsByTrack(track.id())
                .thenAccept(clips -> Platform.runLater(() -> {
                    session.setClips(clips);
                    statusLabel.setText("Завантажено кліпів: " + clips.size());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка завантаження кліпів: " + ex.getMessage()));
                    return null;
                });
    }

    @FXML
    private void handleAddClip() {
        AudioTrackDto track = session.getCurrentAudioTrack();
        if (track == null) {
            statusLabel.setText("Спочатку оберіть доріжку.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Оберіть аудіофайл");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files (*.wav, *.mp3)", "*.wav", "*.mp3")
        );

        File selectedFile = fileChooser.showOpenDialog(projectTitleLabel.getScene().getWindow());
        if (selectedFile == null) return;

        long durationMs;
        try {
            durationMs = AudioAdapter.create(selectedFile.getAbsolutePath()).getDurationMs();
        } catch (Exception e) {
            statusLabel.setText("Непідтримуваний або пошкоджений файл: " + e.getMessage());
            return;
        }

        statusLabel.setText("Додавання кліпу " + selectedFile.getName() + "...");

        audioApiService.createClip(track.id(), selectedFile.getAbsolutePath(), durationMs)
                .thenAccept(createdClip -> Platform.runLater(() -> {
                    session.addClip(createdClip);
                    statusLabel.setText("Додано кліп: " + selectedFile.getName());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка додавання кліпу: " + ex.getMessage()));
                    return null;
                });
    }

    @FXML
    private void handleDeleteClip() {
        AudioClipDto clip = session.getCurrentAudioClip();
        if (clip == null) {
            statusLabel.setText("Оберіть кліп для видалення.");
            return;
        }

        stopAudioPlayback();

        audioApiService.deleteClip(clip.id())
                .thenRun(() -> Platform.runLater(() -> {
                    session.removeClip(clip);
                    statusLabel.setText("Кліп видалено.");
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка видалення кліпу: " + ex.getMessage()));
                    return null;
                });
    }

    // ==================== ПЛЕЄР ====================

    @FXML
    private void handleTogglePlay() {
        if (session.isPlaying() || audioEngine.isPlaying()) {
            stopAudioPlayback();
            statusLabel.setText("Відтворення зупинено.");
            return;
        }

        if (session.getCurrentAudioTrack() == null) {
            statusLabel.setText("Оберіть доріжку для відтворення.");
            return;
        }

        if (session.getAudioClipDtos().isEmpty()) {
            statusLabel.setText("На обраній доріжці немає кліпів.");
            return;
        }

        session.setPlaying(true);
        audioEngine.playFromSession();
        statusLabel.setText("Відтворення кліпів (" + session.getAudioClipDtos().size() + " шт.)...");
    }

    private void stopAudioPlayback() {
        if (audioEngine.isPlaying()) {
            audioEngine.stop();
        }
        if (session.isPlaying()) {
            session.setPlaying(false);
        }
    }

    @FXML
    private void handleBackToProjects() {
        stopAudioPlayback();
        session.removeObserver(this);
        session.selectProject(null);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/projects-tab.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) projectTitleLabel.getScene().getWindow();
            stage.setTitle("AudioEditor — Вибір проєкту");
            stage.setScene(new Scene(root, 720, 420));
        } catch (IOException e) {
            statusLabel.setText("Помилка повернення: " + e.getMessage());
        }
    }

    // ==================== ПОДІЇ DAW OBSERVER ====================

    @Override
    public void onTracksUpdated(List<AudioTrackDto> tracks) {
        tracksListView.getItems().setAll(tracks);
        AudioTrackDto current = session.getCurrentAudioTrack();
        if (current != null) {
            tracksListView.getSelectionModel().select(current);
        }
    }

    @Override
    public void onTrackSelected(AudioTrackDto track) {
        stopAudioPlayback();

        if (track == null) {
            selectedTrackLabel.setText("Доріжку не обрано");
            addClipButton.setDisable(true);
            tracksListView.getSelectionModel().clearSelection();
        } else {
            updateSelectedTrackInfo(track);
            addClipButton.setDisable(false);
            tracksListView.getSelectionModel().select(track);
            loadClipsForTrack(track);
        }
    }

    @Override
    public void onTrackUpdated(AudioTrackDto track) {
        List<AudioTrackDto> items = tracksListView.getItems();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id().equals(track.id())) {
                items.set(i, track);
                break;
            }
        }
        if (track.equals(session.getCurrentAudioTrack())) {
            tracksListView.getSelectionModel().select(track);
            updateSelectedTrackInfo(track);
        }
    }

    @Override
    public void onClipsUpdated(List<AudioClipDto> clips) {
        clipsListView.getItems().setAll(clips);
        AudioClipDto current = session.getCurrentAudioClip();
        if (current != null) {
            clipsListView.getSelectionModel().select(current);
        }
    }

    @Override
    public void onClipSelected(AudioClipDto clip) {
        deleteClipButton.setDisable(clip == null);
        if (clip != null) {
            clipsListView.getSelectionModel().select(clip);
        } else {
            clipsListView.getSelectionModel().clearSelection();
        }
    }

    @Override
    public void onPlaybackStateChanged(boolean isPlaying) {
        if (isPlaying) {
            playbackStatusLabel.setText("▶ Відтворення...");
            playbackStatusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1b8a3d;");
            playToggleButton.setText("■ Stop");
        } else {
            playbackStatusLabel.setText("■ Зупинено");
            playbackStatusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #666666;");
            playToggleButton.setText("▶ Play доріжку");
        }
    }

    private void updateSelectedTrackInfo(AudioTrackDto track) {
        int trackNumber = tracksListView.getItems().indexOf(track) + 1;
        selectedTrackLabel.setText(
                "Доріжка #" + trackNumber +
                        "\nГучність: " + track.volume() +
                        "\nMute: " + track.isMuted() +
                        "\nID: " + track.id()
        );
    }
}