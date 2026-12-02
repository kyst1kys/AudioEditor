package com.nievierov.client.controller;

import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;
import com.nievierov.client.dto.ProjectDto;
import com.nievierov.client.engine.AudioEngine;
import com.nievierov.client.mediator.workspace.ClipsPanelComponent;
import com.nievierov.client.mediator.workspace.TracksPanelComponent;
import com.nievierov.client.mediator.workspace.TransportBarComponent;
import com.nievierov.client.mediator.WorkspaceMediator;
import com.nievierov.client.service.AudioApiService;
import com.nievierov.client.session.DawObserver;
import com.nievierov.client.session.DawSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class WorkspaceController implements DawObserver {

    @FXML private Label projectTitleLabel;
    @FXML private Label playbackStatusLabel;
    @FXML private Button playToggleButton;

    @FXML private ListView<AudioTrackDto> tracksListView;
    @FXML private Button muteButton;
    @FXML private Button deleteTrackButton;
    @FXML private Slider volumeSlider;
    @FXML private Label volumeValueLabel;

    @FXML private Label selectedTrackLabel;
    @FXML private Button addClipButton;
    @FXML private Button deleteClipButton;
    @FXML private ListView<AudioClipDto> clipsListView;

    @FXML private Label statusLabel;

    private final DawSession session = DawSession.getInstance();
    private WorkspaceMediator mediator;

    @FXML
    public void initialize() {
        mediator = new WorkspaceMediator(
                new AudioApiService(),
                AudioEngine.getInstance(),
                session
        );

        TracksPanelComponent tracksPanel = new TracksPanelComponent(
                mediator, tracksListView, muteButton, deleteTrackButton, volumeSlider, volumeValueLabel
        );
        ClipsPanelComponent clipsPanel = new ClipsPanelComponent(
                mediator, selectedTrackLabel, addClipButton, deleteClipButton, clipsListView
        );
        TransportBarComponent transportBar = new TransportBarComponent(
                mediator, playbackStatusLabel, playToggleButton, statusLabel
        );

        mediator.registerColleagues(tracksPanel, clipsPanel, transportBar);
        session.addObserver(this);

        ProjectDto currentProject = session.getCurrentProject();
        if (currentProject != null) {
            projectTitleLabel.setText("Проєкт: " + currentProject.name() + " (" + currentProject.sampleRate() + " Hz)");
            mediator.onRefreshTracksRequested();
        }
    }

    // ==================== ДЕЛЕГУВАННЯ ПОДІЙ UI ПОСЕРЕДНИКУ ====================

    @FXML
    private void handleRefreshTracks() {
        mediator.onRefreshTracksRequested();
    }

    @FXML
    private void handleCreateTrack() {
        mediator.onCreateTrackRequested();
    }

    @FXML
    private void handleToggleMute() {
        mediator.onToggleMuteRequested();
    }

    @FXML
    private void handleDeleteTrack() {
        mediator.onDeleteTrackRequested();
    }

    @FXML
    private void handleAddClip() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Оберіть аудіофайл");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files (*.wav, *.mp3)", "*.wav", "*.mp3")
        );

        File selectedFile = fileChooser.showOpenDialog(projectTitleLabel.getScene().getWindow());
        if (selectedFile != null) {
            mediator.onAddClipRequested(selectedFile);
        }
    }

    @FXML
    private void handleDeleteClip() {
        mediator.onDeleteClipRequested();
    }

    @FXML
    private void handleTogglePlay() {
        mediator.onTogglePlayRequested();
    }

    @FXML
    private void handleBackToProjects() {
        mediator.onStopPlaybackRequested();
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
        mediator.syncTracksUpdated(tracks);
    }

    @Override
    public void onTrackSelected(AudioTrackDto track) {
        mediator.syncTrackSelected(track);
    }

    @Override
    public void onTrackUpdated(AudioTrackDto track) {
        mediator.syncTrackUpdated(track);
    }

    @Override
    public void onClipsUpdated(List<AudioClipDto> clips) {
        mediator.syncClipsUpdated(clips);
    }

    @Override
    public void onClipSelected(AudioClipDto clip) {
        mediator.syncClipSelected(clip);
    }

    @Override
    public void onPlaybackStateChanged(boolean isPlaying) {
        mediator.syncPlaybackState(isPlaying);
    }
}