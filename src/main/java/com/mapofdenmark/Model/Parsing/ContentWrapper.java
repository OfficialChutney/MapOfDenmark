package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.util.EnumMap;

public class ContentWrapper {

    private static EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private static Bound bound;

    public ContentWrapper(EnumMap<ElementTypes, KDTree<Way>> enumMap, Bound bound) {
        this.enumMap = enumMap;
        this.bound = bound;
    }

    public static EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public static Bound getBound() {
        return bound;
    }
}
