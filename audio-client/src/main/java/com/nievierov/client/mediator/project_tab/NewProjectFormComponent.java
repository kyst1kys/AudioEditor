package com.nievierov.client.mediator.project_tab;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

public class NewProjectFormComponent extends ProjectColleague {

    private final TextField nameField;
    private final TextField folderPathField;
    private final ComboBox<Integer> sampleRateBox;

    public NewProjectFormComponent(
            ProjectMediator mediator,
            TextField nameField,
            TextField folderPathField,
            ComboBox<Integer> sampleRateBox
    ) {
        super(mediator);
        this.nameField = nameField;
        this.folderPathField = folderPathField;
        this.sampleRateBox = sampleRateBox;

        initDefaults();
    }

    private void initDefaults() {
        sampleRateBox.getItems().setAll(44100, 48000, 96000);
        sampleRateBox.setValue(44100);
    }

    public void setFolderPath(String path) {
        folderPathField.setText(path);
    }

    public String getProjectName() { return nameField.getText().trim(); }
    public String getFolderPath() { return folderPathField.getText().trim(); }
    public Integer getSampleRate() { return sampleRateBox.getValue(); }
}