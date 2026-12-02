package com.nievierov.client.controller;

import com.nievierov.client.dto.ProjectDto;
import com.nievierov.client.mediator.project_tab.NewProjectFormComponent;
import com.nievierov.client.mediator.ProjectSelectionMediator;
import com.nievierov.client.mediator.project_tab.ProjectStatusBarComponent;
import com.nievierov.client.mediator.project_tab.RecentProjectsPanelComponent;
import com.nievierov.client.service.AudioApiService;
import com.nievierov.client.session.DawObserver;
import com.nievierov.client.session.DawSession;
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

    private final DawSession session = DawSession.getInstance();
    private ProjectSelectionMediator mediator;

    @FXML
    public void initialize() {
        mediator = new ProjectSelectionMediator(new AudioApiService(), session);

        RecentProjectsPanelComponent recentProjectsPanel =
                new RecentProjectsPanelComponent(mediator, projectsListView);
        NewProjectFormComponent newProjectForm =
                new NewProjectFormComponent(mediator, nameField, folderPathField, sampleRateBox);
        ProjectStatusBarComponent statusBar =
                new ProjectStatusBarComponent(mediator, statusLabel);

        mediator.registerColleagues(recentProjectsPanel, newProjectForm, statusBar);
        session.addObserver(this);

        mediator.onRefreshProjectsRequested();
    }

    // ==================== ДЕЛЕГУВАННЯ ПОДІЙ ПОСЕРЕДНИКУ ====================

    @FXML
    private void handleRefresh() {
        mediator.onRefreshProjectsRequested();
    }

    @FXML
    private void handleOpenSelected() {
        mediator.onOpenSelectedProjectRequested();
    }

    @FXML
    private void handleBrowseFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Оберіть папку для проєкту");
        Stage stage = (Stage) folderPathField.getScene().getWindow();
        File selectedDir = chooser.showDialog(stage);

        if (selectedDir != null) {
            mediator.onFolderSelected(selectedDir.getAbsolutePath());
        }
    }

    @FXML
    private void handleCreateProject() {
        mediator.onCreateProjectRequested();
    }

    // ==================== ПОДІЇ DAW OBSERVER ====================

    @Override
    public void onProjectsUpdated(List<ProjectDto> projects) {
        mediator.syncProjectsUpdated(projects);
    }

    @Override
    public void onProjectSelected(ProjectDto project) {
        if (project == null) return;

        session.removeObserver(this);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/workspace-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) projectsListView.getScene().getWindow();
            stage.setTitle("AudioEditor — " + project.name());
            stage.setScene(new Scene(root, 920, 560));
        } catch (IOException e) {
            statusLabel.setText("Не вдалося відкрити робоче вікно: " + e.getMessage());
            e.printStackTrace();
        }
    }
}