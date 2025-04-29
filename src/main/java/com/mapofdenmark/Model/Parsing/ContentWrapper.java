package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import it.unimi.dsi.fastutil.bytes.Byte2CharMap;
import it.unimi.dsi.fastutil.bytes.Byte2CharOpenHashMap;
import it.unimi.dsi.fastutil.chars.Char2ByteMap;
import it.unimi.dsi.fastutil.chars.Char2ByteOpenHashMap;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;

/**
 * A container for core application content, aggregating spatial, textual,
 * and graph-based data structures used across the Map of Denmark application.
 * <p>
 * Holds KD-trees categorized by element types, spatial bounds, an inverted index
 * for full-text search, a routing graph, and character-alphabet mappings for efficient lookup.
 * </p>
 */
public class ContentWrapper implements Serializable {

    private volatile EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private volatile EnumMap<ElementTypes, KDTree<Place>> placeMap;
    private volatile Bound bound;
    private volatile InvertedIndexWithTST invertedIndexWithTST;
    private volatile Graph graph;
    private Byte2CharMap reverseAlphabet;
    private Char2ByteMap alphabet;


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

    public Graph getGraph() {
        return graph;
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
    }

    public void setReverseAlphabet(Byte2CharMap reverseAlphabet) {
        this.reverseAlphabet = reverseAlphabet;
    }

    public void setAlphabet(Char2ByteMap alphabet) {
        this.alphabet = alphabet;
    }

    public Byte2CharMap getReverseAlphabet() {
        return reverseAlphabet;
    }

    public Char2ByteMap getAlphabet() {
        return alphabet;
    }

    public EnumMap<ElementTypes, KDTree<Place>> getPlaceMap() {
        return placeMap;
    }

    public void setPlaceMap(EnumMap<ElementTypes, KDTree<Place>> placeMap) {
        this.placeMap = placeMap;
    }
}
