package com.mapofdenmark.View.Controllers;

import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.ProgressItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.net.URL;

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

    public void updateInfoText(ProgressItem item) {
        updateInfoText(item.informationText(), false);
    }

    public void updateInfoText(String text, boolean forceUpdate) {

        if (updateCount % 100 == 0 || forceUpdate) {
            Platform.runLater(() -> {
                progressInformationText.setText(text);
            });
        }
        updateCount++;
    }

}
