package com.nievierov.client.mediator;

import com.nievierov.client.dto.ProjectDto;
import com.nievierov.client.mediator.project_tab.NewProjectFormComponent;
import com.nievierov.client.mediator.project_tab.ProjectMediator;
import com.nievierov.client.mediator.project_tab.ProjectStatusBarComponent;
import com.nievierov.client.mediator.project_tab.RecentProjectsPanelComponent;
import com.nievierov.client.service.AudioApiService;
import com.nievierov.client.session.DawSession;
import javafx.application.Platform;

import java.util.List;

public class ProjectSelectionMediator implements ProjectMediator {

    private final AudioApiService audioApiService;
    private final DawSession session;

    private RecentProjectsPanelComponent recentProjectsPanel;
    private NewProjectFormComponent newProjectForm;
    private ProjectStatusBarComponent statusBar;

    public ProjectSelectionMediator(AudioApiService audioApiService, DawSession session) {
        this.audioApiService = audioApiService;
        this.session = session;
    }

    public void registerColleagues(
            RecentProjectsPanelComponent recentProjectsPanel,
            NewProjectFormComponent newProjectForm,
            ProjectStatusBarComponent statusBar
    ) {
        this.recentProjectsPanel = recentProjectsPanel;
        this.newProjectForm = newProjectForm;
        this.statusBar = statusBar;
    }

    @Override
    public void onRefreshProjectsRequested() {
        statusBar.setStatusMessage("Завантаження списку проєктів...");
        audioApiService.getAllProjects()
                .thenAccept(projects -> Platform.runLater(() -> {
                    session.setProjects(projects);
                    statusBar.setStatusMessage("Завантажено проєктів: " + projects.size());
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusBar.setStatusMessage("Помилка завантаження: " + ex.getMessage()));
                    return null;
                });
    }

    @Override
    public void onOpenSelectedProjectRequested() {
        ProjectDto selected = recentProjectsPanel.getSelectedProject();
        if (selected == null) {
            statusBar.setStatusMessage("Спочатку оберіть проєкт зі списку.");
            return;
        }
        session.selectProject(selected);
    }

    @Override
    public void onProjectDoubleClicked(ProjectDto project) {
        if (project != null) {
            session.selectProject(project);
        }
    }

    @Override
    public void onCreateProjectRequested() {
        String name = newProjectForm.getProjectName();
        String folderPath = newProjectForm.getFolderPath();
        Integer sampleRate = newProjectForm.getSampleRate();

        if (name.isEmpty() || folderPath.isEmpty()) {
            statusBar.setStatusMessage("Заповніть назву проєкту та робочу папку.");
            return;
        }

        statusBar.setStatusMessage("Створення проєкту...");
        audioApiService.createProject(name, folderPath, sampleRate)
                .thenAccept(created -> Platform.runLater(() -> session.addProject(created)))
                .exceptionally(ex -> {
                    Platform.runLater(() -> statusBar.setStatusMessage("Помилка створення: " + ex.getMessage()));
                    return null;
                });
    }

    @Override
    public void onFolderSelected(String absolutePath) {
        if (absolutePath != null && !absolutePath.isBlank()) {
            newProjectForm.setFolderPath(absolutePath);
        }
    }

    public void syncProjectsUpdated(List<ProjectDto> projects) {
        recentProjectsPanel.setProjects(projects);
    }
}