package com.nievierov.client.mediator.workspace;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class TransportBarComponent extends WorkspaceColleague {

    private final Label playbackStatusLabel;
    private final Button playToggleButton;
    private final Label statusLabel;

    public TransportBarComponent(
            DawMediator mediator,
            Label playbackStatusLabel,
            Button playToggleButton,
            Label statusLabel
    ) {
        super(mediator);
        this.playbackStatusLabel = playbackStatusLabel;
        this.playToggleButton = playToggleButton;
        this.statusLabel = statusLabel;
    }

    public void updatePlaybackState(boolean isPlaying) {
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

    public void setStatusMessage(String message) {
        statusLabel.setText(message);
    }
}