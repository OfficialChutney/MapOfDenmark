package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.util.EnumMap;

public class ContentWrapper {

    private EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private Bound bound;

    public ContentWrapper(EnumMap<ElementTypes, KDTree<Way>> enumMap, Bound bound) {
        this.enumMap = enumMap;
        this.bound = bound;
    }

    public EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public Bound getBound() {
        return bound;
    }
}
