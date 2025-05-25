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

import java.io.*;
import java.net.URL;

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
        try {
            initializeList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void ExitProgram(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void LoadFileToProgram(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileToLoad = fileChooser.showOpenDialog(new Stage());
        try {
            StartProgram(event);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void StartProgram(ActionEvent event) throws IOException {
        String file;
        if (fileToLoad == null) {
            if (!ListView.getItems().isEmpty()) {
                file = ListView.getSelectionModel().getSelectedItem();
                file = "./data/" +file+".obj";
            } else {
                return;
            }
        } else {
            file = fileToLoad.getAbsolutePath();
        }

        File fileExist = new File(file);
        if(!fileExist.exists() && file.toLowerCase().contains("bornholm")) {
            InputStream in = getClass().getResourceAsStream("/data/bornholm.obj");
            if (in == null) {
                System.err.println("Resource not found:" + file);
                return;
            }

            File tempFile = File.createTempFile(file, ".obj");
            tempFile.deleteOnExit();
            try (OutputStream out = new FileOutputStream(tempFile)) {
                in.transferTo(out);
            }

            file = tempFile.getAbsolutePath();
        }

        if(file.contains("null")) {
            return;
        }

        launcher.fileChoosen(file);
    }

    @FXML
    void initializeList() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/data/index.txt")) {
            if (in == null) {
                System.err.println("index.txt NOT FOUND!");
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    ListView.getItems().add(line.trim());
                }
            }

            File dataFolder = new File("./data");

            if (!dataFolder.exists()) {
                if (!dataFolder.mkdir()) throw new RuntimeException("Data directory unable to be created");
            }


            File[] files = dataFolder.listFiles();

            for (File file : files) {
                String name = file.getName().substring(0, file.getName().lastIndexOf("."));
                ListView.getItems().add(name);
            }

            setupThumbnailCellFactory();

        }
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
                    Image image = null;
                    if(!imageFile.exists()) {
                        URL imageUrl = getClass().getResource("/mapIcons/" + name + ".png");
                        if(imageUrl != null) {
                            image = new Image(imageUrl.toExternalForm(), 100, 100, true, true);
                        }
                    } else {
                        image = new Image(imageFile.toURI().toString(), 100, 100, true, true);
                    }

                    if (image != null) {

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
