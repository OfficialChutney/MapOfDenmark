package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

public class Place extends Node implements KDItem, Serializable {
    @Serial
    private static final long serialVersionUID = 7468293748592038475L;

    private byte[] placeName;
    private ElementTypes placeType;

    public Place(Node n, String name, ElementTypes placeType) {
        super(n.getID(), n.x, n.y);
        placeName = StringDictionary.getByteChar(name);
        this.placeType = placeType;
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
        // Opacity control based on zoom & scale
        double opacity = Math.min(1, Math.max(factor * Math.log(mapDiagonal) * 60, 0));
        gc.setStroke(Color.web("#3f4247", opacity));
        gc.setFill(Color.web("#3f4247", opacity));

        // Base label size by place type
        int baseSizeMeters = switch (elementType) {
            case PLACE_CITY -> 30;
            case PLACE_TOWN -> 20;
            case PLACE_SUBURB, PLACE_VILLAGE -> 10;
            case PLACE_NEIGHBOURHOOD -> 10;
            default -> throw new RuntimeException("Trying to draw place. Elementtype not a PLACE. Type: " + elementType);
        };


        double adjustedPixelSize = (baseSizeMeters * factor * 3) / Math.log(mapDiagonal*2);






        Font font = new Font("Monospaced", adjustedPixelSize);
        gc.setFont(font);

        String name = getName();
        Text text = new Text(name);
        text.setFont(font);
        double textWidth = text.getLayoutBounds().getWidth();
        double textHeight = text.getLayoutBounds().getHeight();

        gc.fillText(name, placePoint.x - textWidth / 2, placePoint.y + textHeight / 4);
    }


}
