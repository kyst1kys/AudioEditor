package com.nievierov.client.controller;

import com.nievierov.client.dto.ProjectDto;
import com.nievierov.client.session.DawObserver;
import com.nievierov.client.service.AudioApiService;
import com.nievierov.client.session.DawSession;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class ProjectController implements DawObserver {

    @FXML private ListView<ProjectDto> projectsListView;
    @FXML private TextField nameField;
    @FXML private TextField folderPathField;
    @FXML private ComboBox<Integer> sampleRateBox;
    @FXML private Label statusLabel;

    private final AudioApiService audioApiService = new AudioApiService();
    private final DawSession session = DawSession.getInstance();

    @FXML
    public void initialize() {
        // 1. Підписуємо контролер на події сесії
        session.addObserver(this);

        // 2. Налаштовуємо красивий вивід ProjectDto у списку (без сирого toString з UUID)
        projectsListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(ProjectDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.name() + "  (" + item.sampleRate() + " Hz)\n" + item.folderPath());
                }
            }
        });

        // Подвійний клік по проєкту в списку теж відкриває його
        projectsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                handleOpenSelected();
            }
        });

        // 3. Стандартні значення Sample Rate
        sampleRateBox.getItems().addAll(44100, 48000, 96000);
        sampleRateBox.setValue(44100);

        // 4. Завантажуємо нещодавні проєкти при відкритті вікна
        handleRefresh();
    }

    // ==================== ОБРОБНИКИ КНОПОК ====================

    @FXML
    private void handleRefresh() {
        statusLabel.setText("Завантаження списку проєктів...");
        audioApiService.getAllProjects()
                .thenAccept(projects -> Platform.runLater(() -> {
                    session.setProjects(projects);
                    statusLabel.setText("Завантажено проєктів: " + projects.size());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка завантаження: " + ex.getMessage()));
                    return null;
                });
    }

    @FXML
    private void handleOpenSelected() {
        ProjectDto selected = projectsListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Спочатку оберіть проєкт зі списку.");
            return;
        }
        // Кладемо обраний проєкт у сесію — вона сама тригерне onProjectSelected()
        session.selectProject(selected);
    }

    @FXML
    private void handleBrowseFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Оберіть папку для проєкту");
        Stage stage = (Stage) folderPathField.getScene().getWindow();
        File selectedDir = chooser.showDialog(stage);

        if (selectedDir != null) {
            folderPathField.setText(selectedDir.getAbsolutePath());
        }
    }

    @FXML
    private void handleCreateProject() {
        String name = nameField.getText().trim();
        String path = folderPathField.getText().trim();
        Integer sampleRate = sampleRateBox.getValue();

        if (name.isEmpty() || path.isEmpty()) {
            statusLabel.setText("Заповніть назву проєкту та робочу папку.");
            return;
        }

        statusLabel.setText("Створення проєкту...");
        audioApiService.createProject(name, path, sampleRate)
                .thenAccept(created -> Platform.runLater(() -> {
                    // addProject сам оновить список і викличе selectProject(created)
                    session.addProject(created);
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusLabel.setText("Помилка створення: " + ex.getMessage()));
                    return null;
                });
    }

    // ==================== ПОДІЇ DAW OBSERVER ====================

    @Override
    public void onProjectsUpdated(List<ProjectDto> projects) {
        projectsListView.getItems().setAll(projects);
    }

    @Override
    public void onProjectSelected(ProjectDto project) {
        if (project == null) return;

        // Відписуємо вікно вибору, бо зараз воно знищиться
        session.removeObserver(this);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/workspace-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) projectsListView.getScene().getWindow();
            stage.setTitle("AudioEditor — " + project.name());
            stage.setScene(new Scene(root, 900, 550));
        } catch (IOException e) {
            statusLabel.setText("Не вдалося відкрити робоче вікно: " + e.getMessage());
            e.printStackTrace();
        }
    }
}