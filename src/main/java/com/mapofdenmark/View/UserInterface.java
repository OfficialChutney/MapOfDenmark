package com.mapofdenmark.View;

import com.mapofdenmark.Model.Elements.AddressNode;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;

public class UserInterface {
    BorderPane root;
    VBox toolbar;
    Text zoomText;

    public UserInterface(BorderPane root) {
        this.root = root;
        toolbar = getToolbar();
        zoomText = getZoomText();

        root.setRight(getZoomContainer(zoomText));
        root.setLeft(toolbar);
        root.setTop(getCollapseButton(toolbar));

    }

    public BorderPane getRoot() {
        return root;
    }

    public VBox getToolbar() {
        VBox toolbar = new VBox(10); // 10px spacing
        toolbar.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-min-width: 200px;");
        toolbar.setOpacity(.9);

        // SeachBar
        ArrayList<AddressNode> testList = new ArrayList<>();
        SearchBar searchBar = new SearchBar(testList);

        toolbar.getChildren().addAll(searchBar.getSearchBar());

        return toolbar;
    }

    public Button getCollapseButton(VBox toolbar) {
        Button collapseButton = new Button("Map of Denmark ⬆");

        collapseButton.setStyle("-fx-text-fill: white;-fx-background-color: #2c3e50;-fx-padding: 5px; -fx-border-radius: 0; -fx-background-radius: 0; -fx-min-width: 200px;-fx-font-size: 20");

        collapseButton.setOnAction(event -> {
            if (toolbar.isVisible()) {
                toolbar.setVisible(false);
                toolbar.setManaged(false);
                collapseButton.setText("Map of Denmark ⬇");
            } else {
                toolbar.setVisible(true);
                toolbar.setManaged(true);
                collapseButton.setText("Map of Denmark ⬆");
            }
        });
        collapseButton.setOpacity(0.9);
        return collapseButton;
    }

    public StackPane getZoomContainer(Text zoomText) {
        StackPane zoomContainer = new StackPane();
        zoomContainer.setMouseTransparent(true);
        zoomContainer.setAlignment(Pos.BOTTOM_RIGHT);  // Align content to bottom-right
        zoomContainer.getChildren().add(zoomText);
        return zoomContainer;
    }

    public Text getZoomText() {
        Text zoomText = new Text();
        zoomText.setText("HEJ");
        zoomText.setFill(Color.BLACK);
        zoomText.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        return zoomText;
    }


    public void drawZoomText(double zoomLevel) {
        String formattedZoom;
        double snappedZoom;

        int zoomCase  = (zoomLevel <= .5) ? 1 : // 10 m
                        (zoomLevel <=  1) ? 2 : // 100 m
                        (zoomLevel <=  5) ? 3 : // 1 km
                        (zoomLevel <= 10) ? 4 : // 2 km
                        (zoomLevel <= 30) ? 5 : // 5 km
                        (zoomLevel <= 50) ? 6 : // 10
                                7;// 20

        switch (zoomCase) {
            case 1:
                snappedZoom = Math.round(zoomLevel * 100) / 10.0;
                formattedZoom = (int)(snappedZoom * 100) + " m";
                break;
            case 2:
                snappedZoom = Math.round(zoomLevel * 10) / 10.0;
                formattedZoom = (int)(snappedZoom * 1000) + " m";
                break;
            case 3:
                snappedZoom = Math.round(zoomLevel);
                formattedZoom = (int) snappedZoom + " km";
                break;
            case 4:
                snappedZoom = Math.round(zoomLevel / 2) * 2;
                formattedZoom = (int) snappedZoom + " km";
                break;
            case 5:
                snappedZoom = Math.round(zoomLevel / 5) * 5;
                formattedZoom = (int) snappedZoom + " km";
                break;
            case 6:
                snappedZoom = Math.round(zoomLevel / 10) * 10;
                formattedZoom = (int) snappedZoom + " km";
                break;
            case 7:
                snappedZoom = Math.round(zoomLevel / 20) * 20;
                formattedZoom = (int) snappedZoom + " km";
                break;
            default:
                throw new IllegalArgumentException("Unexpected zoom level");
        }

            zoomText.setText("Zoom: " + formattedZoom);

        }

    }

