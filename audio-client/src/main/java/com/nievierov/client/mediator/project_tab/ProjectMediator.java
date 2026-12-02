package com.nievierov.client.mediator.project_tab;

import com.nievierov.client.dto.ProjectDto;

public interface ProjectMediator {
    void onRefreshProjectsRequested();
    void onOpenSelectedProjectRequested();
    void onProjectDoubleClicked(ProjectDto project);
    void onCreateProjectRequested();
    void onFolderSelected(String absolutePath);
}