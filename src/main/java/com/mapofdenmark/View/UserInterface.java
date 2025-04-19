package com.mapofdenmark.View;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.layout.StackPane;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;

public class UserInterface {
    private BorderPane root;
    private VBox toolbar;
    private Text zoomText;
    private Canvas zoomBarCanvas;
    private GraphicsContext zoomGC;
    private Button collapseButton;
    private Model model;


    public UserInterface(BorderPane root, Model model) {
        this.model = model;
        this.root = root;
        toolbar = getToolbar();
        zoomText = getZoomText();

        zoomBarCanvas = new Canvas(300, 26); //x max bar width
        zoomGC = zoomBarCanvas.getGraphicsContext2D();

        root.setRight(getZoomContainer(zoomText));
        root.setLeft(toolbar);
        root.setTop(getCollapseButton(toolbar));

        //Set hover
        root.setOnMouseEntered(e -> {
            toolbar.setOpacity(0.95);
            collapseButton.setOpacity(0.95);
        });

        root.setOnMouseExited(e -> {
            toolbar.setOpacity(0.8);
            collapseButton.setOpacity(0.8);
        });

    }

    public BorderPane getRoot() {
        return root;
    }

    public Canvas getZoomBarCanvas() {
        return zoomBarCanvas;
    }

    public VBox getToolbar() {
        VBox toolbar = new VBox(10); // 10px spacing
        toolbar.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-min-width: 200px;");

        // SeachBar
        ArrayList<Address> testList = new ArrayList<>();
        SearchBar searchBar = new SearchBar(model.getAddressMap());

        toolbar.getChildren().addAll(searchBar.getSearchBar());

        return toolbar;
    }

    public Button getCollapseButton(VBox toolbar) {
        collapseButton = new Button("Map of Denmark ⬆");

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

        return collapseButton;
    }

    public Button getMeasurementButton(VBox toolbar){
        Button measurementButton = new Button("Take Measurement");

        measurementButton.setOnAction(event -> {
            measuring(true);
        });
        return measurementButton;

    }
    public boolean measuring(boolean measuring){
        System.out.println("measuring");
        return measuring;
    }

    public StackPane getZoomContainer(Text zoomText) {
        StackPane zoomContainer = new StackPane();
        zoomContainer.setMouseTransparent(true);
        zoomContainer.setAlignment(Pos.BOTTOM_RIGHT);  // Align content to bottom-right

        // Create a VBox to hold text and scale bar
        VBox zoomBox = new VBox(5, zoomText, zoomBarCanvas); // 5px spacing
        zoomBox.setAlignment(Pos.BOTTOM_RIGHT);
        zoomText.setTextAlignment(TextAlignment.CENTER);

        // Add the VBox to the StackPane
        zoomContainer.getChildren().add(zoomBox);

        return zoomContainer;
    }

    public Text getZoomText() {
        Text zoomText = new Text();
        zoomText.setText("HEJ");
        zoomText.setFill(Color.web("2c3e50"));
        zoomText.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");
        return zoomText;
    }

    public void drawZoomIndicator(double mapWidthKm, double canvasWidth) {
        // Define how many pixels per kilometer right now
        zoomGC.clearRect(0, 0, zoomBarCanvas.getWidth(), zoomBarCanvas.getHeight());

        double pixelsPerKm = 640 / mapWidthKm;

        double[] niceScales = {0.01, // 10 meters
                0.001,// 1 meter
                0.01, // 10 meters
                0.02, // 20 meters
                0.05, // 50 meters
                0.1,  // 100 meters
                0.2,  // 200 meters
                0.5,  // 500 meters
                1,    // 1 km
                2, 3, 5, 10, 15, 20, 30, 40, 50, 75, 100, 150, 200};
        double scaleLengthKm = 1;

        for (double scale : niceScales) {
            if (scale * pixelsPerKm > 100) { // make sure it's at least 100px long on screen
                scaleLengthKm = scale;
                break;
            }
        }

        double margin = 20;
        double scaleLengthPixels = scaleLengthKm * pixelsPerKm;

        double x = zoomGC.getCanvas().getWidth() - margin - scaleLengthPixels;
        double y = zoomGC.getCanvas().getHeight() - margin;

        zoomGC.setStroke(Color.web("2c3e50"));
        zoomGC.setLineWidth(3);
        zoomGC.strokeLine(x, y, x + scaleLengthPixels, y);

        zoomGC.strokeLine(x, y - 5, x, y + 5);
        zoomGC.strokeLine(x + scaleLengthPixels, y - 5, x + scaleLengthPixels, y + 5);

        String label;
        if (scaleLengthKm < 1) {
            int meters = (int) (scaleLengthKm * 1000);
            label = meters + " m";
        } else {
            label = String.format("%.0f km", scaleLengthKm);
        }
        zoomText.setText(label + "           ");
    }


}

