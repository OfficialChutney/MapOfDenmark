package com.mapofdenmark.Controller.UIControllers;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.ElementTypes;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Relation;
import com.mapofdenmark.Model.Elements.Way;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class LoadingController {

    private int numOfDots;

    @FXML
    private VBox InformationBox;

    @FXML
    private HBox ProgressBarTextBox;

    @FXML
    private ImageView denmarkImage;

    @FXML
    private StackPane imageBox;

    @FXML
    private Text loadingText;

    @FXML
    private VBox mainVBox;

    @FXML
    private Text procentageText;

    @FXML
    private ProgressBar progressBar;

    @FXML
    private VBox progressBarBox;

    @FXML
    private Text progressInformationText;

    private int updateCount;
    private double offset;
    private double progress;
    private double scaling;

    public LoadingController() {
        numOfDots = 0;
        updateCount = 0;
        offset = 0;
        progress = 0;
        scaling = 0.45;
    }

    public void setScaling(double scaling) {
        this.scaling = scaling;
    }

    public void updateKDOffset() {
        int steps = ElementTypes.values().length;
        offset += 0.15 / steps;
        updateProgressBar(progress);
    }
    public void updateGraphOffset(int steps) {
        offset += 0.35 / steps;
        updateProgressBar(progress);
    }

    public void updateAddressOffset() {
        offset += 0.05;
        updateProgressBar(progress);
    }



    public void updateProgressBar(double progress) {
        numOfDots++;
        numOfDots = numOfDots % 4;
        StringBuilder builder = new StringBuilder("LOADING");
        for (int i = 0; i < numOfDots; i++) {
            builder.append(".");
        }
        this.progress = progress;
        double scaledProgress = (progress * scaling);
        double totalProgress = Math.min(scaledProgress + offset, 1.0);

        Platform.runLater(() -> {
            loadingText.setText(builder.toString());
            progressBar.setProgress(totalProgress);
            procentageText.setText((int) (totalProgress * 100) + "%");
        });
    }


    public void updateInfoText(String text, boolean forceUpdate) {

        if (updateCount % 100 == 0 || forceUpdate) {
            Platform.runLater(() -> {
                progressInformationText.setText(text);
            });
        }
        updateCount++;
    }


    public void updateInfoText(Object o, boolean forceUpdate) {
        if(o instanceof Bound b) {
            updateInfoText("Creating Bound Max Lon: " + (b.getMaxLon()/-0.56) + ", Max Lat: " + -b.getMaxLat() + ", Min Lon: " + (b.getMinLon()/-0.56) + " Min Lat: " + -b.getMinLat(), forceUpdate);
        } else if (o instanceof Node n) {
            updateInfoText("Generating Node ID: " + n.getID() + "; LON: " + String.format("%.7f", n.x/-0.56) + "; LAT: " + String.format("%.7f",-n.y), forceUpdate);
        } else if (o instanceof Relation r) {
            updateInfoText("Generating RELATION ID: " + r.getID(), forceUpdate);

        } else if (o instanceof Way w) {
            updateInfoText("Generating WAY ID: " + w.getID(), forceUpdate);
        } else if(o instanceof Address a) {
            updateInfoText("Generating address: " + a, forceUpdate);
        }
    }



}
