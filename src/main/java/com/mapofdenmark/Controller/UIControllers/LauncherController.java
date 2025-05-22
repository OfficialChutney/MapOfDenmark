package com.mapofdenmark.Controller.UIControllers;

import com.mapofdenmark.View.Launcher;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class LauncherController {

    private Launcher launcher;
    private File fileToLoad;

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
        fileToLoad = null;
        initializeList();
    }

    @FXML
    void ExitProgram(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void LoadFileToProgram(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileToLoad = fileChooser.showOpenDialog(new Stage());
        StartProgram(event);
    }

    @FXML
    void StartProgram(ActionEvent event) {
        String file;
        if (fileToLoad == null) {
            if (!ListView.getItems().isEmpty()) {
                file = ListView.getSelectionModel().getSelectedItem();
                file = "./data/"+file+".obj";
            } else {
                return;
            }
        } else {
            file = fileToLoad.getAbsolutePath();
        }

        if(file.contains("null")) {
            return;
        }

        launcher.fileChoosen(file);
    }

    @FXML
    void initializeList() {
        File dataFolder = new File("./data");

        if(!dataFolder.exists()) {
            if(!dataFolder.mkdir()) throw new RuntimeException("Data directory unable to be created");
        }


        File[] files = dataFolder.listFiles();

        for (File file : files) {
            String name = file.getName().substring(0, file.getName().lastIndexOf("."));
            ListView.getItems().add(name);
        }

        setupThumbnailCellFactory();

    }
    @FXML
    void setupThumbnailCellFactory() {
        ListView.setCellFactory(param -> new ListCell<>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                if (empty || name == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    File imageFile = new File("./mapIcons/" + name + ".png");
                    if (imageFile.exists()) {
                        Image image = new Image(imageFile.toURI().toString(), 100, 100, true, true);
                        imageView.setImage(image);
                        imageView.setFitWidth(25);
                        imageView.setFitHeight(25);
                        imageView.setPreserveRatio(true);
                    } else {
                        imageView.setImage(null); // or a placeholder image
                    }

                    setText(name);
                    setGraphic(imageView);
                }
            }
        });
    }

    public void setLauncher(Launcher launcher) {
        this.launcher = launcher;
    }

}
