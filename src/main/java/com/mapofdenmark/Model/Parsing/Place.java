package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;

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
        return new Bound(x, y);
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
}
