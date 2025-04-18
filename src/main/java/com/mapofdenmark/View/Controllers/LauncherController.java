package com.mapofdenmark.View.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class LauncherController {

    @FXML
    private Button ExitButton;

    @FXML
    private ListView<String> ListView;

    @FXML
    private Button LoadFileButton;

    @FXML
    private Button StartButton;

    @FXML
    public void initialize() {
        initializeList();
    }

    @FXML
    void ExitProgram(ActionEvent event) {

    }

    @FXML
    void LoadFileToProgram(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(new Stage());
    }

    @FXML
    void StartProgram(ActionEvent event) {

    }

    @FXML
    void initializeList() {
        File dataFolder = new File("./data");
        File[] files = dataFolder.listFiles();

        for (File file : files) {
            String name = file.getName().substring(0, file.getName().lastIndexOf("."));
            ListView.getItems().add(name);
        }

    }

}
