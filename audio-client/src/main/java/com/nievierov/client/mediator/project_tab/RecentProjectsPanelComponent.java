package com.nievierov.client.mediator.project_tab;

import com.nievierov.client.dto.ProjectDto;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import java.util.List;

public class RecentProjectsPanelComponent extends ProjectColleague {

    private final ListView<ProjectDto> projectsListView;

    public RecentProjectsPanelComponent(ProjectMediator mediator, ListView<ProjectDto> projectsListView) {
        super(mediator);
        this.projectsListView = projectsListView;
        initListeners();
    }

    private void initListeners() {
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

        projectsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                ProjectDto selected = getSelectedProject();
                if (selected != null) {
                    mediator.onProjectDoubleClicked(selected);
                }
            }
        });
    }

    public ProjectDto getSelectedProject() {
        return projectsListView.getSelectionModel().getSelectedItem();
    }

    public void setProjects(List<ProjectDto> projects) {
        projectsListView.getItems().setAll(projects);
    }
}