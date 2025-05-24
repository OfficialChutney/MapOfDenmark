package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.ElementTypes;
import com.mapofdenmark.Model.Elements.Place;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.Dijkstra.GraphADT.Graph;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import it.unimi.dsi.fastutil.bytes.Byte2CharMap;
import it.unimi.dsi.fastutil.chars.Char2ByteMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import org.openjdk.jol.info.GraphLayout;

import java.io.Serializable;
import java.util.EnumMap;

/**
 * Holds all the main data for the map app in one place.
 * <p>
 * Keeps spatial trees for roads and places, the overall map bounds,
 * a text search index, the routing graph, and character lookup tables.
 * </p>
 */
public class ContentWrapper implements Serializable {

    private volatile EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private volatile EnumMap<ElementTypes, KDTree<Place>> placeMap;
    private volatile Bound bound;
    private volatile InvertedIndexWithTST invertedIndexWithTST;
    private volatile Graph graph;
    private volatile Byte2CharMap reverseAlphabet;
    private volatile Char2ByteMap alphabet;
    private volatile Object2ObjectOpenCustomHashMap<byte[], byte[]> stringPool;


    public EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public Bound getBound() {
        return bound;
    }

    public InvertedIndexWithTST getInvertedIndexMap() {
        return invertedIndexWithTST;
    }

    public void setEnumMap(Object enumMap) {
        this.enumMap = (EnumMap<ElementTypes, KDTree<Way>>) enumMap;
    }

    public void setBound(Object bound) {
        this.bound = (Bound) bound;
    }

    public void setInvertedIndexMap(Object invertedIndexWithTST) {
        this.invertedIndexWithTST = (InvertedIndexWithTST) invertedIndexWithTST;
    }

    public Graph getGraph() {
        return graph;
    }

    public void setGraph(Object graph) {
        this.graph = (Graph) graph;
    }

    public void setReverseAlphabet(Object reverseAlphabet) {

        this.reverseAlphabet = (Byte2CharMap) reverseAlphabet;
    }

    public void setAlphabet(Object alphabet) {
        this.alphabet = (Char2ByteMap) alphabet;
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

    public void setPlaceMap(Object placeMap) {
        this.placeMap = (EnumMap<ElementTypes, KDTree<Place>>) placeMap;
    }

    public Object2ObjectOpenCustomHashMap<byte[], byte[]> getStringPool() {
        return stringPool;
    }

    public void setStringPool(Object stringPool) {
        this.stringPool = (Object2ObjectOpenCustomHashMap<byte[], byte[]>) stringPool;
    }

    public void printMemoryFootprint() {
        GraphLayout layout = GraphLayout.parseInstance(placeMap);
        System.out.println(layout.toFootprint());
        System.out.println("Total bytes: " + layout.totalSize());

        layout = GraphLayout.parseInstance(alphabet);
        System.out.println(layout.toFootprint());
        System.out.println("Total bytes: " + layout.totalSize());

        layout = GraphLayout.parseInstance(reverseAlphabet);
        System.out.println(layout.toFootprint());
        System.out.println("Total bytes: " + layout.totalSize());

        layout = GraphLayout.parseInstance(graph);
        System.out.println(layout.toFootprint());
        System.out.println("Total bytes: " + layout.totalSize());

        layout = GraphLayout.parseInstance(invertedIndexWithTST);
        System.out.println(layout.toFootprint());
        System.out.println("Total bytes: " + layout.totalSize());

        layout = GraphLayout.parseInstance(enumMap);
        System.out.println(layout.toFootprint());
        System.out.println("Total bytes: " + layout.totalSize());
    }
}
