package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.util.EnumMap;

public class ContentWrapper {

    private static EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private static Bound bound;
    private static Relation coastline;

    public ContentWrapper(EnumMap<ElementTypes, KDTree<Way>> enumMap, Bound bound, Relation coastline) {
        this.enumMap = enumMap;
        this.bound = bound;
        this.coastline = coastline;
    }

    public static EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public static Bound getBound() {
        return bound;
    }

    public static Relation getCoastline() {
        return coastline;
    }
}
