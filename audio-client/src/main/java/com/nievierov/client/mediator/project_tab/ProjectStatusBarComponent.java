package com.nievierov.client.mediator.project_tab;

import javafx.scene.control.Label;

public class ProjectStatusBarComponent extends ProjectColleague {

    private final Label statusLabel;

    public ProjectStatusBarComponent(ProjectMediator mediator, Label statusLabel) {
        super(mediator);
        this.statusLabel = statusLabel;
    }

    public void setStatusMessage(String message) {
        statusLabel.setText(message);
    }
}