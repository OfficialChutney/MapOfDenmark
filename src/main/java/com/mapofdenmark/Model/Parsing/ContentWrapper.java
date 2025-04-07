package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.util.ArrayList;
import java.util.EnumMap;

public class ContentWrapper {

    private static EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private static Bound bound;
    public static ArrayList<Address> addresses;
    private static Graph graph;

    public ContentWrapper(EnumMap<ElementTypes, KDTree<Way>> enumMap, Bound bound, ArrayList<Address> addresses, Graph graph) {
        this.enumMap = enumMap;
        this.bound = bound;
        this.addresses = addresses;
        this.graph = graph;
    }

    public static EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public static Bound getBound() {
        return bound;
    }

    public ArrayList<Address> getAddresses() {
        return addresses;
    }

    public Graph getGraph() {
        return graph;
    }
}
