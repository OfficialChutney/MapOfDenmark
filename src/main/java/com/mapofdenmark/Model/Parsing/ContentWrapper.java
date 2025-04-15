package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;

public class ContentWrapper implements Serializable {

    private EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private Bound bound;
    private EnumMap<ElementTypes, KDTree<Way>> boundaryMap;
    private InvertedIndexWithTST invertedIndexWithTST;

    public EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public Bound getBound() {
        return bound;
    }

    public InvertedIndexWithTST getInvertedIndexMap() {
        return invertedIndexWithTST;
    }

    public void setEnumMap(EnumMap<ElementTypes, KDTree<Way>> enumMap) {
        this.enumMap = enumMap;
    }

    public void setBound(Bound bound) {
        this.bound = bound;
    }

    public void setInvertedIndexMap(InvertedIndexWithTST invertedIndexWithTST) {
        this.invertedIndexWithTST = invertedIndexWithTST;
    }
}
