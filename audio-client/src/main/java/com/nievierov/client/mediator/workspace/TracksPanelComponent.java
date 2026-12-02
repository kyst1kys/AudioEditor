package com.nievierov.client.mediator.workspace;

import com.nievierov.client.dto.AudioTrackDto;
import javafx.scene.control.*;

import java.util.List;
import java.util.Locale;

public class TracksPanelComponent extends WorkspaceColleague {
    private final ListView<AudioTrackDto> tracksListView;
    private final Button muteButton;
    private final Button deleteTrackButton;
    private final Slider volumeSlider;
    private final Label volumeValueLabel;

    private boolean internalUpdate = false;

    public TracksPanelComponent(
            DawMediator mediator,
            ListView<AudioTrackDto> tracksListView,
            Button muteButton,
            Button deleteTrackButton,
            Slider volumeSlider,
            Label volumeValueLabel
    ) {
        super(mediator);
        this.tracksListView = tracksListView;
        this.muteButton = muteButton;
        this.deleteTrackButton = deleteTrackButton;
        this.volumeSlider = volumeSlider;
        this.volumeValueLabel = volumeValueLabel;

        initListeners();
    }

    private void initListeners() {
        tracksListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(AudioTrackDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String muteTag = Boolean.TRUE.equals(item.isMuted()) ? " [MUTED]" : "";
                    setText(String.format(Locale.US, "Доріжка #%d  |  Vol: %.2f%s",
                            getIndex() + 1, item.volume(), muteTag));
                }
            }
        });

        tracksListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (!internalUpdate && newVal != null) {
                mediator.onTrackSelected(newVal);
            }
        });

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            volumeValueLabel.setText(String.format(Locale.US, "%.2f", newVal.doubleValue()));
        });

        // Надсилаємо запит на сервер лише коли користувач відпустив повзунок
        volumeSlider.setOnMouseReleased(event -> {
            if (!volumeSlider.isDisable()) {
                double rounded = Math.round(volumeSlider.getValue() * 100.0) / 100.0;
                mediator.onTrackVolumeChanged(rounded);
            }
        });
    }

    public void setTracks(List<AudioTrackDto> tracks, AudioTrackDto selectedTrack) {
        internalUpdate = true;
        try {
            tracksListView.getItems().setAll(tracks);
            if (selectedTrack != null) {
                tracksListView.getSelectionModel().select(selectedTrack);
            }
        } finally {
            internalUpdate = false;
        }
    }

    public void updateTrackItem(AudioTrackDto updatedTrack, boolean isCurrentSelected) {
        internalUpdate = true;
        try {
            List<AudioTrackDto> items = tracksListView.getItems();
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).id().equals(updatedTrack.id())) {
                    items.set(i, updatedTrack);
                    break;
                }
            }
            if (isCurrentSelected) {
                tracksListView.getSelectionModel().select(updatedTrack);
                syncTrackControls(updatedTrack);
            }
        } finally {
            internalUpdate = false;
        }
    }

    public void syncTrackControls(AudioTrackDto track) {
        boolean noTrack = (track == null);
        muteButton.setDisable(noTrack);
        deleteTrackButton.setDisable(noTrack);
        volumeSlider.setDisable(noTrack);

        if (noTrack) {
            internalUpdate = true;
            try {
                tracksListView.getSelectionModel().clearSelection();
            } finally {
                internalUpdate = false;
            }
            volumeSlider.setValue(1.0);
            volumeValueLabel.setText("1.00");
        } else {
            double vol = track.volume() != null ? track.volume() : 1.0;
            volumeSlider.setValue(vol);
            volumeValueLabel.setText(String.format(Locale.US, "%.2f", vol));
        }
    }

    public int getTrackNumber(AudioTrackDto track) {
        return tracksListView.getItems().indexOf(track) + 1;
    }
}
