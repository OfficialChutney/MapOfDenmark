package com.mapofdenmark.View;

import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Controller.UIControllers.MapViewController;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.util.*;

/**
 * Bridges the JavaFX UI controls and the map display logic.
 * <p>
 * Manages address inputs (from, to, via), and renders the scale bar indicating map zoom.
 * Coordinates between SearchBar components and the MapView.
 * </p>
 */
public class UI {
    //private UIController controller;
    private Text zoomText;
    private Canvas mapCanvas;
    private Canvas zoomBarCanvas;
    private GraphicsContext zoomGC;
    //private Model model;
    private SearchBar toAddress;
    private SearchBar fromAddress;
    private Map<Integer, SearchBar> viaAddresses;
    private MapView mapView;

    /**
     * Wires up the UI controller elements with search bars and map view.
     * @param mapViewController controller providing access to FXML components
     * @param mapView the map rendering view to attach search bar listeners to
     */
    public UI(MapViewController mapViewController, MapView mapView) {
        zoomText = mapViewController.getZoomText();
        toAddress = new SearchBar(mapViewController.getToaddress(), mapViewController.getToListView(), mapViewController.getToAddressBox());
        mapView.addEventToSearchBar(toAddress);
        fromAddress = new SearchBar(mapViewController.getFromaddress(), mapViewController.getFromListView(), mapViewController.getFromAddressBox());
        mapView.addEventToSearchBar(fromAddress);
        zoomBarCanvas = mapViewController.getZoomBarCanvas();
        mapCanvas = mapViewController.getMapCanvas();
        zoomGC = zoomBarCanvas.getGraphicsContext2D();
        viaAddresses = new HashMap<>();
        this.mapView = mapView;
    }

    /**
     * Draws a horizontal scale bar in the UI showing a "nice" distance length.
     * <p>
     * Chooses the smallest value from a predefined set of lengths (e.g. 50km, 1km)
     * that spans at least 100 pixels on the screen:( pixelsPerKm = size km),
     * then draws tick marks and labels (meters or kilometers).
     * </p>
     * @param mapWidthKm the current width of the visible map area in kilometers
     */
    public void drawZoomIndicator(double mapWidthKm) {
        // Define how many pixels per kilometer right now
        zoomGC.clearRect(0, 0, zoomBarCanvas.getWidth(), zoomBarCanvas.getHeight());

        double size = Math.min(mapCanvas.getWidth(), mapCanvas.getHeight());

        double pixelsPerKm = (size / mapWidthKm);


        double[] niceScales = {0.01, // 10 meters
                0.001,// 1 meter
                0.05, // 5 meters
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

    /**
     * Collects the sequence of addresses from 'from', any 'via' bars, and 'to'.
     * @return an array of Address objects in travel order
     */
    public Address[] getAddresses() {
        Address[] addressFromTo;

        if(viaAddresses.isEmpty()) {
            addressFromTo = new Address[2];
            addressFromTo[0] = fromAddress.getSelectedAddress();
            addressFromTo[addressFromTo.length - 1] = toAddress.getSelectedAddress();
        } else {
            List<Address> addressFromToList = new ArrayList<>();

            addressFromToList.add(fromAddress.getSelectedAddress());
            for (SearchBar searchBar : viaAddresses.values()) {
                if(searchBar.getSelectedAddress() != null) {
                    addressFromToList.add(searchBar.getSelectedAddress());
                }
            }
            addressFromToList.add(toAddress.getSelectedAddress());
            addressFromTo = addressFromToList.toArray(new Address[0]);
        }

        return addressFromTo;
    }

    /**
     * Inserts a new intermediate 'via' search bar UI into the map view.
     * @param viaAddress pair of an integer ID and the VBox container holding the TextField and ListView
     */
    public void createViaAddress(Pair<Integer, VBox> viaAddress) {
        TextField field = null;
        ListView<Address> listView = null;

        for (Node n : viaAddress.getRight().getChildren()) {
            if(n instanceof TextField t) {
                field = t;
            } else if(n instanceof ListView<?> l) {
                listView = (ListView<Address>) l;
            }
        }
        SearchBar viaSearchBar = new SearchBar(field, listView, viaAddress.getRight());
        viaAddresses.put(viaAddress.getLeft(), viaSearchBar);
        mapView.addEventToSearchBar(viaSearchBar);
    }

    /**
     * Removes an intermediate 'via' search bar given its ID.
     * @param id the identifier of the via bar to remove
     */
    public void removeViaAddress(int id) {
        viaAddresses.remove(id);
    }
}

