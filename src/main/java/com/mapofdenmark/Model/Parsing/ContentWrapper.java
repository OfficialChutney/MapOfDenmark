package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;

import java.util.ArrayList;
import java.util.EnumMap;

public class ContentWrapper {

    private static EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private static Bound bound;
    private static ArrayList<Address> addresses;
    private static EnumMap<ElementTypes, KDTree<Way>> boundaryMap;
    private static InvertedIndexWithTST invertedIndexWithTST;

    public static EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public static Bound getBound() {
        return bound;
    }

    public static InvertedIndexWithTST getInvertedIndexMap() {
        return invertedIndexWithTST;
    }

    public static void setEnumMap(EnumMap<ElementTypes, KDTree<Way>> enumMap) {
        ContentWrapper.enumMap = enumMap;
    }

    public static void setBound(Bound bound) {
        ContentWrapper.bound = bound;
    }

    public static void setInvertedIndexMap(InvertedIndexWithTST invertedIndexWithTST) {
        ContentWrapper.invertedIndexWithTST = invertedIndexWithTST;
    }

    public static void setBoundaryMap(EnumMap<ElementTypes, KDTree<Way>> boundaryMap) {
        ContentWrapper.boundaryMap = boundaryMap;
    }

    public static EnumMap<ElementTypes, KDTree<Way>> getBoundaryMap() {
        return boundaryMap;
    }
}
