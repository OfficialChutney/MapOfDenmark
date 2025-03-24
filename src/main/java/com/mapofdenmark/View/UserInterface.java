package com.mapofdenmark.View;

import com.mapofdenmark.Model.Elements.AddressNode;
import javafx.geometry.Pos;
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

    public UserInterface(BorderPane root){
        this.root = root;
        toolbar = getToolbar();
        zoomText = getZoomText();
        setZoomText(1);

        root.setRight(getZoomContainer(zoomText));
        root.setLeft(toolbar);
        root.setTop(getCollapseButton(toolbar));

    }

    public BorderPane getRoot(){
        return root;
    }

    public VBox getToolbar() {
        VBox toolbar = new VBox(10); // 10px spacing
        toolbar.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-min-width: 200px;");

        // Label
        Label title = new Label("Map of Denmark");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        // SeachBar
        ArrayList<AddressNode> testList = new ArrayList<>();
//        testList.add(new AddressNode(10, null,10, null,"Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 1, 4330));
//        testList.add(new AddressNode(10, null,10, null,"Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 2, 4330));
//        testList.add(new AddressNode(10, null,10, null,"Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 3, 4330));
//        testList.add(new AddressNode(10, null,10, null,"Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 4, 4330));
//        testList.add(new AddressNode(10, null,10, null,"Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 5, 4330));
//        testList.add(new AddressNode(10, null,10, null,"Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 6, 4330));
        SearchBar searchBar = new SearchBar(testList);


        toolbar.getChildren().addAll(title, searchBar.getSearchBar());


        return toolbar;
    }

    public Button getCollapseButton(VBox toolbar) {
        Button collapseButton = new Button("⬇");

        collapseButton.setStyle("-fx-text-fill: white;-fx-background-color: #2c3e50;-fx-padding: 5px; -fx-border-radius: 0; -fx-background-radius: 0; -fx-min-width: 200px;-fx-font-size: 20");

        collapseButton.setOnAction(event -> {
            if (toolbar.isVisible()) {
                toolbar.setVisible(false);
                toolbar.setManaged(false);
                collapseButton.setText("⬆");
            } else {
                toolbar.setVisible(true);
                toolbar.setManaged(true);
                collapseButton.setText("⬇"); 
            }
        });
        return collapseButton;
    }

    public StackPane getZoomContainer(Text zoomText) {
        StackPane zoomContainer = new StackPane();
        zoomContainer.setAlignment(Pos.BOTTOM_RIGHT);  // Align content to bottom-right
        zoomContainer.getChildren().add(zoomText);
        return zoomContainer;
    }

    public Text getZoomText(){
        Text zoomText = new Text();
        zoomText.setText("HEJ");
        zoomText.setFill(Color.BLACK);
        zoomText.setStyle("-fx-font-size: 35px; -fx-font-weight: bold;");
        return zoomText;
    }

    public void setZoomText(double zoom){
        zoomText.setText("Zoom: " + zoom);
    }

}

