package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.ADT.StringDictionary;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class Place extends Node implements KDItem, Serializable {
    @Serial
    private static final long serialVersionUID = 7468293748592038475L;

    private byte[] placeName;
    private ElementTypes placeType;
    private transient WritableImage image;
    private double imageWidth;
    private double imageHeight;

    public Place(Node n, String name, ElementTypes placeType) {
        super(n.getID(), n.x, n.y);
        placeName = StringDictionary.getByteChar(name);
        this.placeType = placeType;
    }

    public void initializeImage(String name) {
        Text text = new Text(name);
        text.setFont(new Font("Arial", 24));
        text.setFill(Color.BLACK);
        text.setStrokeWidth(0);
        text.setSmooth(true);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT); // transparent background
        image = text.snapshot(params, null);
        imageHeight = text.getLayoutBounds().getHeight();
        imageWidth = text.getLayoutBounds().getWidth();
    }

    @Override
    public Float getFirstNode() {
        return this;
    }

    @Override
    public List<Node> getNodes() {
        return List.of(this);
    }

    @Override
    public float[] coords() {
        return new float[]{x, y};
    }

    @Override
    public Float getLastNode() {
        return this;
    }

    @Override
    public int numOfNodes() {
        return 1;
    }

    @Override
    public Bound getBound() {
        return new Bound(x - 0.01f, y - 0.01f, x + 0.01f, y + 0.01f);

    }

    @Override
    public String getType() {
        return "Place";
    }

    public ElementTypes getPlaceType() {
        return placeType;
    }

    @Override
    public void purgeToCoords(boolean purgeHighways) {
        return;
    }

    public String getName() {
        return StringDictionary.capitalize(StringDictionary.getString(placeName));
    }

    @Override
    public String toString() {
        return "****** PLACE ******\n" +
                "TYPE: " + placeType.name() + "\n" +
                "NAME: " + getName();
    }

    public void draw(Point2D.Float placePoint, GraphicsContext gc, ElementTypes elementType, double factor, double mapDiagonal) {
        if (image == null) {
            initializeImage(getName());
        }

        // Opacity control based on zoom & scale
        double opacity = Math.min(1, Math.max(factor * Math.log(mapDiagonal) * 100, 0));
        gc.setGlobalAlpha(opacity);

        // Base label size by place type (same as original logic)
        int baseSizeMeters = switch (elementType) {
            case PLACE_CITY -> 30;
            case PLACE_TOWN -> 20;
            case PLACE_SUBURB, PLACE_VILLAGE -> 10;
            case PLACE_NEIGHBOURHOOD -> 10;
            default -> throw new RuntimeException("Trying to draw place. Elementtype not a PLACE. Type: " + elementType);
        };

        // Adjusted height in pixels for the given zoom
        double targetHeight = (baseSizeMeters * factor * 3) / Math.log(mapDiagonal * 2);

        // Calculate scaling factor from original rendered image size
        double scale = targetHeight / imageHeight;

        // Center and scale draw
        gc.save();
        gc.translate(placePoint.x, placePoint.y);
        gc.scale(scale, scale);
        gc.drawImage(image, -imageWidth / 2, imageHeight / 4);
        gc.restore();
        gc.setGlobalAlpha(1.0); // Reset alpha
    }



}
