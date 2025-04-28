package com.mapofdenmark.View.Controllers;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.Node;
import com.mapofdenmark.Model.Parsing.Relation;
import com.mapofdenmark.Model.Parsing.Way;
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
    private double kdTreeOffset;
    private double progress;
    private double scaling;

    public LoadingController() {
        numOfDots = 0;
        updateCount = 0;
        kdTreeOffset = 0;
        progress = 0;
        scaling = 0.8;
    }

    public void setScaling(double scaling) {
        this.scaling = scaling;
    }

    public void updateKDOffset() {
        int steps = ElementTypes.values().length;
        kdTreeOffset += 0.2 / steps;
        updateProgressBar(progress);
    }

    public void updateProgressBar(double progress) {
        numOfDots++;
        numOfDots = numOfDots % 4;
        StringBuilder builder = new StringBuilder("LOADING");
        for (int i = 0; i < numOfDots; i++) {
            builder.append(".");
        }
        loadingText.setText(builder.toString());
        this.progress = progress;
        double scaledProgress = (progress * scaling);
        double totalProgress = Math.min(scaledProgress + kdTreeOffset, 1.0);
        progressBar.setProgress(totalProgress);
        procentageText.setText((int) (totalProgress * 100) + "%");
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
            updateInfoText("Generating NODE ID: " + n.getID() + "; LON: " + n.x/-0.56 + "; LAT: " + -n.y, forceUpdate);
        } else if (o instanceof Relation r) {
            updateInfoText("Generating RELATION ID: " + r.getID(), forceUpdate);

        } else if (o instanceof Way w) {
            updateInfoText("Generating WAY ID: " + w.getID(), forceUpdate);
        } else if(o instanceof Address a) {
            updateInfoText("Generating address: " + a, forceUpdate);
        }
    }

    public void updateInfotext(KDTree<?> tree, ElementTypes type, boolean forceUpdate) {
        updateInfoText("Generating KDTree type: " + type, forceUpdate);
    }



}
