package com.nievierov.client.mediator.workspace;

import com.nievierov.client.dto.AudioClipDto;
import com.nievierov.client.dto.AudioTrackDto;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

public class ClipsPanelComponent extends WorkspaceColleague {

    private final Label selectedTrackLabel;
    private final Button addClipButton;
    private final Button deleteClipButton;
    private final ListView<AudioClipDto> clipsListView;

    private boolean internalUpdate = false;

    public ClipsPanelComponent(
            DawMediator mediator,
            Label selectedTrackLabel,
            Button addClipButton,
            Button deleteClipButton,
            ListView<AudioClipDto> clipsListView
    ) {
        super(mediator);
        this.selectedTrackLabel = selectedTrackLabel;
        this.addClipButton = addClipButton;
        this.deleteClipButton = deleteClipButton;
        this.clipsListView = clipsListView;

        initListeners();
    }

    private void initListeners() {
        clipsListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(AudioClipDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String fileName = Paths.get(item.sourceFilePath()).getFileName().toString();
                    double seconds = item.durationMs() != null ? item.durationMs() / 1000.0 : 0.0;
                    setText(String.format(Locale.US, "%d. %s  (%.1f с)", getIndex() + 1, fileName, seconds));
                }
            }
        });

        clipsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (!internalUpdate) {
                mediator.onClipSelected(newVal);
            }
        });
    }

    public void displayTrackInfo(AudioTrackDto track, int trackNumber) {
        if (track == null) {
            selectedTrackLabel.setText("Доріжку не обрано");
            addClipButton.setDisable(true);
            deleteClipButton.setDisable(true);
            clipsListView.getItems().clear();
        } else {
            selectedTrackLabel.setText(
                    "Доріжка #" + trackNumber +
                            "\nГучність: " + track.volume() +
                            "\nMute: " + track.isMuted() +
                            "\nID: " + track.id()
            );
            addClipButton.setDisable(false);
        }
    }

    public void setClips(List<AudioClipDto> clips, AudioClipDto selectedClip) {
        internalUpdate = true;
        try {
            clipsListView.getItems().setAll(clips);
            if (selectedClip != null) {
                clipsListView.getSelectionModel().select(selectedClip);
            }
            deleteClipButton.setDisable(selectedClip == null);
        } finally {
            internalUpdate = false;
        }
    }

    public void setSelectedClip(AudioClipDto clip) {
        deleteClipButton.setDisable(clip == null);
        internalUpdate = true;
        try {
            if (clip != null) {
                clipsListView.getSelectionModel().select(clip);
            } else {
                clipsListView.getSelectionModel().clearSelection();
            }
        } finally {
            internalUpdate = false;
        }
    }
}