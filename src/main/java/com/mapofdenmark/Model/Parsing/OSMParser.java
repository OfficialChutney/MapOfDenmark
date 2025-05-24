package com.mapofdenmark.Model.Parsing;


import com.mapofdenmark.Model.ADT.StringDictionary;
import com.mapofdenmark.Model.Elements.*;
import com.mapofdenmark.Model.Dijkstra.GraphADT.Graph;
import com.mapofdenmark.Model.Dijkstra.GraphHandler;
import com.mapofdenmark.Model.Dijkstra.TransportOption;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import com.mapofdenmark.Controller.UIControllers.LoadingController;
import javafx.application.Platform;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import java.awt.geom.Point2D;
import java.io.*;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Parses OSM XML into in-memory structures: nodes, ways, relations, spatial trees,
 * text index, and routing graph, then packages everything for serialization.
 */
public class OSMParser extends OSMContentHandler {
    private NodeStorage nodeStorage;
    private HashMap<Long, Way> ways;
    private HashMap<Long, Relation> relations;
    private EnumMap<ElementTypes, List<Way>> enumMap;
    private EnumMap<ElementTypes, List<Place>> placeMap;
    private Set<Way> coastlines;
    private boolean containsMoreThanRelation;

    private List<Node> currentNodes;
    private ElementTypes boundary;
    private final float lonFactor = -0.56F;
    private boolean isHighway;
    private ElementTypes elementType;
    private Node currentNode;
    private Way currentWay;
    private Relation currentRelation;
    private String name;
    private boolean isArea;
    private boolean forwardDirection;
    private boolean backwardDirection;
    private int maxSpeed;
    private boolean isWalkable;
    private boolean isBikeable;
    private boolean isDriveable;
    private final OSMReader reader;
    private volatile Bound mapBound;
    private Address currentAddress;
    private boolean multipolygon;
    private boolean addRelation;
    private long timeStart;
    private long initialTimeStart;
    private final String fileName;
    private LoadingController lc;
    private GraphHandler graphHandler;
    private List<Way> highways;
    private String[] except;
    private boolean privateRoad;
    private ArrayList<Place> landmarks;
    private Set<Long> landmarkIDs;

    /**
     * Set up a new parser with an OSMReader and source filename.
     *
     * @param reader   callback for when parsing finishes
     * @param fileName path to the XML file
     * @param lc       controller to update loading progress
     */
    public OSMParser(OSMReader reader, String fileName, LoadingController lc) {
        this.reader = reader;
        File path = new File(fileName);
        this.fileName = path.getName().substring(0, path.getName().lastIndexOf("."));
        this.lc = lc;
    }

    /**
     * Initialize storage and parsing state at document start.
     * @throws SAXException if initialization fails
     */
    @Override
    public void startDocument() throws SAXException {
        updateInfoText("Parsing started", true);
        timeStart = System.currentTimeMillis();
        initialTimeStart = timeStart;
        nodeStorage = new NodeStorage();
        ways = new HashMap<>(6264000, 1);
        relations = new HashMap<>(40800, 1);
        currentNodes = new LinkedList<>();
        enumMap = new EnumMap<>(ElementTypes.class);
        placeMap = new EnumMap<>(ElementTypes.class);
        coastlines = new HashSet<>();
        graphHandler = new GraphHandler();
        highways = new LinkedList<>();
        landmarks = new ArrayList<>();
        landmarkIDs = Set.of(2208554046L, 1688992103L, 26559274L, 26559170L, 13707878L, 10729666901L, 26559213L, 2247730880L, 21040360L);
        privateRoad = false;
        clearValues();

        for (ElementTypes values : ElementTypes.values()) {
            if (!values.name().startsWith("PLACE_")) {
                enumMap.put(values, new ArrayList<>());
            } else {
                placeMap.put(values, new ArrayList<>());
            }
        }
    }

    /**
     * Finalize parsing: build KD-trees, graph, text index, serialize results,
     * and notify reader on the JavaFX thread.
     *
     * @throws SAXException if an error occurs during finalization
     */
    @Override
    public void endDocument() throws SAXException {
        System.out.println("Parsing took: " + ((System.currentTimeMillis() - timeStart)/1000) + "sec");
        updateInfoText("Parsing ended", true);

        clearValues();

        updateInfoText("Removing duplicate coastlines.", true);
        for (ElementTypes type : ElementTypes.values()) {
            if (type.name().startsWith("BOUNDARY_")) {
                for (Way way : enumMap.get(type)) {
                    coastlines.remove(way);
                }
            }
        }


        updateInfoText("Adding missing coastlines to map.", true);
        for (Way way : coastlines) {
            if (way.getFirstNode() == way.getLastNode()) {
                enumMap.get(ElementTypes.BOUNDARY_ISLET).add(way);
            }
        }

        timeStart = System.currentTimeMillis();

        List<Address> addresses = clean();

        System.out.println("Clean took: " + ((System.currentTimeMillis() - timeStart)/1000) + "sec");

        timeStart = System.currentTimeMillis();

        EnumMap<ElementTypes, KDTree<Way>> KDtreemap = new EnumMap<>(ElementTypes.class);
        EnumMap<ElementTypes, KDTree<Place>> placeTreeMap = new EnumMap<>(ElementTypes.class);


        ExecutorService kdTreeExecutor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        List<Future<?>> kdTreeFutures = new ArrayList<>();

        for (ElementTypes values : ElementTypes.values()) {

            Future<?> future = kdTreeExecutor.submit(() -> {

                if (!values.name().startsWith("PLACE_")) {
                    List<Way> items = enumMap.get(values);
                    if (!items.isEmpty()) {

                        updateInfoText("Generating KDTree value: " + values.name(), true);
                        KDTree<Way> kdtree = new KDNode<>(items);
                        KDtreemap.put(values, kdtree);
                    }
                } else {
                    List<Place> items = placeMap.get(values);
                    if (!items.isEmpty()) {
                        updateInfoText("Generating KDTree value: " + values.name(), true);
                        KDTree<Place> kdtree = new KDNode<>(items);
                        placeTreeMap.put(values, kdtree);
                    }
                }
            });
            kdTreeFutures.add(future);
        }

        for (Future<?> future : kdTreeFutures) {
            try {
                future.get();
                if (lc != null) {
                    lc.updateKDOffset();
                }
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }

        System.out.println("KDTree took: " + ((System.currentTimeMillis() - timeStart)/1000) + "sec");


        timeStart = System.currentTimeMillis();


        for (ElementTypes values : ElementTypes.values()) {
            if (KDtreemap.get(values) != null) {
                KDtreemap.get(values).nodesToCoords();
            }
        }

        System.out.println("First Purge took: " + ((System.currentTimeMillis() - timeStart)/1000) + "sec");

        System.gc();

        timeStart = System.currentTimeMillis();

        Graph graph = graphHandler.constructGraph(highways, lc);

        System.out.println("Graph Construction took: " + ((System.currentTimeMillis() - timeStart)/1000) + "sec");
        timeStart = System.currentTimeMillis();

        graph.nodesToCoords();

        for (ElementTypes values : ElementTypes.values()) {
            if (KDtreemap.get(values) != null) {
                KDtreemap.get(values).nodesToCoords(true);
            }
        }

        System.out.println("Second purge took: " + ((System.currentTimeMillis() - timeStart)/1000) + "sec");

        System.gc();
        timeStart = System.currentTimeMillis();

        GraphHandler.processLandmarks(graph, landmarks);
        System.out.println("Precomputing landmarks took: " + ((System.currentTimeMillis() - timeStart)/1000) + "sec");

        timeStart = System.currentTimeMillis();


        InvertedIndexWithTST addressMap = new InvertedIndexWithTST(addresses, lc);
        System.out.println("Creating addresses took: " + ((System.currentTimeMillis() - timeStart)/1000) + "sec");

        enumMap = null;

        ContentWrapper contentWrapper = new ContentWrapper();
        contentWrapper.setBound(mapBound);
        contentWrapper.setEnumMap(KDtreemap);
        contentWrapper.setInvertedIndexMap(addressMap);
        contentWrapper.setGraph(graph);
        contentWrapper.setStringPool(StringDictionary.getPool());
        contentWrapper.setAlphabet(StringDictionary.getAlphabet());
        contentWrapper.setReverseAlphabet(StringDictionary.getReverseAlphabet());
        contentWrapper.setPlaceMap(placeTreeMap);

        try {
            makeObjectFile(contentWrapper);
        } catch (IOException e) {
            throw new RuntimeException("Unable to make object file", e);
        }

        updateInfoText("Map Constructed. Time for construction: " + (System.currentTimeMillis() - initialTimeStart) / 1000 + " sec", true);
        System.out.println("Time for construction: " + (System.currentTimeMillis() - initialTimeStart) / 1000 + " sec");
        Platform.runLater(() -> {
            reader.parsingDone(contentWrapper);
        });

    }

    /**
     * Clean up parsed data, remove node chains, and return collected addresses.
     *
     * @return list of parsed Address objects
     */
    public List<Address> clean() {
        List<Address> addresses = nodeStorage.purgeReferences();
        nodeStorage = null;
        relations.clear();
        relations = null;
        coastlines.clear();
        coastlines = null;
        ways.clear();
        ways = null;
        System.gc();
        return addresses;
    }

    /**
     * Start a background thread to write the complete ContentWrapper to disk.
     *
     * @param contentWrapper assembled data to serialize
     * @throws IOException if the object file cannot be created
     */
    public void makeObjectFile(ContentWrapper contentWrapper) throws IOException {
        ObjectFileInstantiator objMaker = new ObjectFileInstantiator(contentWrapper, fileName);
        objMaker.start();
    }

    /**
     * Handle the start of each XML element by name and attributes.
     *
     * @param uri       element namespace URI
     * @param localName element local name
     * @param qName     qualified name with prefix
     * @param atts      attributes attached to the element
     * @throws SAXException on parse errors
     */
    @Override
    public void startElement(String uri, String localName, String qName, Attributes atts) throws SAXException {

        switch (qName) {
            case "bounds" -> {
                float minLonBound = Float.parseFloat(atts.getValue("minlon"));
                float minLatBound = Float.parseFloat(atts.getValue("minlat"));
                float maxLonBound = Float.parseFloat(atts.getValue("maxlon"));
                float maxLatBound = Float.parseFloat(atts.getValue("maxlat"));

                mapBound = new Bound();
                mapBound.setLon(minLonBound * lonFactor);
                mapBound.setLon(maxLonBound * lonFactor);
                mapBound.setLat(-minLatBound);
                mapBound.setLat(-maxLatBound);
                updateInfoText(mapBound, true);

            }
            case "node" -> {
                long id = Long.parseLong(atts.getValue("id"));
                float lon = Float.parseFloat(atts.getValue("lon"));
                float lat = Float.parseFloat(atts.getValue("lat"));
                currentNode = new Node(id, lonFactor * lon, -lat);
                updateInfoText(currentNode, false);
            }
            case "way" -> {
                currentWay = new Way(Long.parseLong(atts.getValue("id")));
                ways.put(currentWay.getID(), currentWay);
                updateInfoText(currentWay, false);

            }
            case "relation" -> {
                currentRelation = new Relation(Long.parseLong(atts.getValue("id")));
                relations.put(currentRelation.getID(), currentRelation);
                updateInfoText(currentRelation, false);
            }
            case "nd" -> {
                long idOfNode = Long.parseLong(atts.getValue("ref"));
                Node node = nodeStorage.get(idOfNode);
                node.incrementCounter();
                currentNodes.add(node);
                updateBound(node);
            }
            case "member" -> {
                long id = Long.parseLong(atts.getValue("ref"));
                String type = atts.getValue("type");
                String role = atts.getValue("role");
                switch (type) {
                    case "node" -> {
                        if (nodeStorage.get(id) != null) {
                            Node node = nodeStorage.get(id);
                            currentNodes.add(node);
                            updateBound(node);
                            containsMoreThanRelation = true;
                        } else {
                            System.out.println();
                            addRelation = false;
                        }
                    }
                    case "way" -> {
                        if (ways.containsKey(id)) {
                            Way way = ways.get(id);
                            currentRelation.addMember(way, role);
                            updateBound(way);
                            containsMoreThanRelation = true;
                        } else {
                            addRelation = false;
                        }
                    }
                    case "relation" -> {
                        if (relations.containsKey(id)) {
                            Relation relation = relations.get(id);
                            currentRelation.addMember(relation, role);
                            updateBound(relation);
                        } else {
                            addRelation = false;
                        }
                    }
                }
            }
            case "tag" -> {
                String key = atts.getValue("k").trim();
                String value = atts.getValue("v").trim();
                setTagInfo(key, value);
            }
        }
    }

    /**
     * Handle the closing of node, way, or relation elements.
     *
     * @param uri       namespace URI
     * @param localName element local name
     * @param qName     qualified name
     * @throws SAXException on parse errors
     */
    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        switch (qName) {
            case "node", "relation", "way" -> formatItem();
        }
    }

    /**
     * Reset temporary state between OSM elements.
     */
    public void clearValues() {
        elementType = null;
        boundary = null;
        except = null;

        currentNode = null;
        currentRelation = null;
        currentWay = null;
        currentNodes = new ArrayList<>();
        name = null;
        maxSpeed = 0;

        isWalkable = true;
        isBikeable = true;
        isDriveable = true;
        isHighway = false;
        isArea = false;
        backwardDirection = true;
        forwardDirection = true;
        currentAddress = null;
        multipolygon = false;
        addRelation = true;
        privateRoad = false;
        containsMoreThanRelation = false;

    }

    /**
     * Complete construction of the current OSM item (node/way/relation).
     */
    public void formatItem() {
        addNode();
        addNodesToCurrentElement();
        addToGraph();
        sortRelationIfNecessary();
        assignElementType();
        addElementToEnumMap();
        clearValues();
    }

    private void addNode() {
        if (currentNode != null) {
            if (elementType != null) {
                if (elementType.name().startsWith("PLACE_") && name != null) {
                    try {
                        Place place = new Place(currentNode, name, elementType);
                        currentNode = place;
                        placeMap.get(elementType).add(place);

                        if(landmarkIDs.contains(place.getID())) {
                            landmarks.add(place);
                        }


                    } catch (NullPointerException e) {
                        throw new RuntimeException("No name for place : " + elementType.name() + ", ID: " + currentNode.getID() + "\n" + e);
                    }
                }
            }
            nodeStorage.addNode(currentNode);
        }
    }

    private void addToGraph() {
        if (isHighway && currentWay != null) {
            currentWay.setHighway(true);

            if (maxSpeed == 0) {
                maxSpeed = getMaxSpeed(elementType);
            }

            highways.add(currentWay);

            graphHandler.addToRoadMap(currentWay, maxSpeed, isBikeable, isDriveable, isWalkable, forwardDirection, backwardDirection, privateRoad);
        }
    }

    private void addNodesToCurrentElement() {
        if (currentWay != null) {
            currentWay.addNodes(currentNodes);
        } else if (currentRelation != null && addRelation && containsMoreThanRelation) {
            currentRelation.addNodes(currentNodes);
        }
    }

    private void sortRelationIfNecessary() {
        if (currentRelation != null && addRelation && containsMoreThanRelation) {
            if (boundary != null || multipolygon) {
                updateInfoText("Sorting boundary relation of ID " + currentRelation.getID(), true);
                currentRelation.sort();
            }
        }
    }

    private void assignElementType() {
        if (boundary != null) {
            elementType = boundary;
        }
    }

    private void addElementToEnumMap() {
        if (elementType == null) return;

        if (currentWay != null) {
            if (elementType == ElementTypes.NATURAL_COASTLINE) {
                coastlines.add(currentWay);
            } else {
                enumMap.get(elementType).add(currentWay);
            }
        } else if (currentRelation != null && addRelation && containsMoreThanRelation) {
            enumMap.get(elementType).add(currentRelation);
        }
    }

    public void updateBound(Point2D.Float node, Way way, Relation relation) {
        if (currentWay != null && node != null) {
            currentWay.updateBound(node);
        }

        if (currentRelation != null) {

            if (node != null) {
                currentRelation.updateBound(node);
            }

            if (way != null) {
                currentRelation.updateBound(way);
            }
            if (relation != null) {
                currentRelation.updateBound(relation);
            }
        }
    }

    public void updateBound(Way way) {
        updateBound(null, way, null);
    }

    public void updateBound(Point2D.Float node) {
        updateBound(node, null, null);
    }

    public void updateBound(Relation relation) {
        updateBound(null, null, relation);
    }

    /**
     * Apply tag key/value pairs to current element (node/way/relation).
     *
     * @param key   OSM tag key
     * @param value OSM tag value
     */
    public void setTagInfo(String key, String value) {

        if (currentNode != null) {
            switch (key) {
                case "addr:city" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address(currentNode);
                        currentNode = currentAddress;
                    }
                    currentAddress.setCity(value);

                }
                case "addr:postcode" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address(currentNode);
                        currentNode = currentAddress;
                    }
                    currentAddress.setPostalCode(value);
                }
                case "addr:housenumber" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address(currentNode);
                        currentNode = currentAddress;
                    }
                    currentAddress.setHouseNumber(value);
                }
                case "addr:street" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address(currentNode);
                        currentNode = currentAddress;
                    }
                    currentAddress.setStreet(value);
                }
                case "addr:municipality" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address(currentNode);
                        currentNode = currentAddress;
                    }
                    if (currentAddress.getCity() == null) {
                        currentAddress.setCity(value);
                    }
                }
                case "place" -> {
                    switch (value) {
                        case "city" -> elementType = ElementTypes.PLACE_CITY;
                        case "town" -> elementType = ElementTypes.PLACE_TOWN;
                        case "suburb" -> elementType = ElementTypes.PLACE_SUBURB;
                        case "neighbourhood" -> elementType = ElementTypes.PLACE_NEIGHBOURHOOD;
                        case "village" -> elementType = ElementTypes.PLACE_VILLAGE;
                        case "square" -> isArea = true;
                    }
                }
            }
        }
        if (key.equals("population")) {
            //Might be relevant to get a city's population??
        }

        switch (key) {
            case "highway" -> {
                if (!value.equals("pier") && !value.equals("proposed")) {
                    isHighway = true;
                }
                switch (value) {
                    case "motorway" -> {
                        elementType = ElementTypes.HIGHWAY_MOTORWAY;
                        isWalkable = false;
                        isBikeable = false;
                    }
                    case "motorway_link" -> {
                        elementType = ElementTypes.HIGHWAY_MOTORWAY_LINK;
                        isWalkable = false;
                        isBikeable = false;
                    }
                    case "trunk", "trunk_link" -> {
                        elementType = ElementTypes.HIGHWAY_TRUNK;
                        isWalkable = false;
                        isBikeable = false;
                    }
                    case "primary", "primary_link" -> elementType = ElementTypes.HIGHWAY_PRIMARY;
                    case "secondary", "secondary_link" -> elementType = ElementTypes.HIGHWAY_SECONDARY;
                    case "tertiary", "tertiary_link" -> elementType = ElementTypes.HIGHWAY_TERTIARY;
                    case "residential" -> elementType = ElementTypes.HIGHWAY_RESIDENTIAL;
                    case "pedestrian" -> {
                        if (isArea) {
                            elementType = ElementTypes.PEDESTRIAN_AREA;
                        } else {
                            elementType = ElementTypes.HIGHWAY_PEDESTRIAN;
                        }
                    }

                    case "unclassified" -> elementType = ElementTypes.HIGHWAY_UNCLASSIFIED;
                    case "service" -> elementType = ElementTypes.HIGHWAY_SERVICE;
                    case "cycleway" -> {
                        elementType = ElementTypes.HIGHWAY_CYCLEWAY;
                        isDriveable = false;
                        isWalkable = false;
                        isBikeable = true;
                    }
                    case "traffic_signal", "proposed" -> {
                        //Ignore. Not relevant to save.
                    }
                    case "track" -> elementType = ElementTypes.HIGHWAY_TRACK;
                    case "steps", "path", "footway", "bridleway" -> {
                        elementType = ElementTypes.HIGHWAY_FOOTWAY;
                        isDriveable = false;
                        isBikeable = false;
                        isWalkable = true;
                    }
                    default -> elementType = ElementTypes.HIGHWAY_UNDEFINED;
                }
            }
            case "building" -> {
                switch (value) {
                    case "school" -> elementType = ElementTypes.BUILDING_SCHOOL;
                    case "train_station" -> elementType = ElementTypes.BUILDING_TRAIN_STATION;
                    case "roof" -> elementType = ElementTypes.BUILDING_ROOF;
                    default -> elementType = ElementTypes.BUILDING_BUILDING;
                }
            }
            case "power" -> {
                switch (value) {
                    case "substation" -> elementType = ElementTypes.POWER_POWER;
                }
            }
            case "camp_site" -> {
                switch (value) {
                    default -> elementType = ElementTypes.CAMPSITE_CAMPSITE;
                }
            }
            case "landuse" -> {
                switch (value) {
                    case "residential" -> elementType = ElementTypes.LANDUSE_RESIDENTIAL;
                    case "farmland" -> elementType = ElementTypes.LANDUSE_FARMLAND;
                    case "forest" -> elementType = ElementTypes.LANDUSE_FOREST;
                    case "meadow" -> elementType = ElementTypes.LANDUSE_MEADOW;
                    case "industrial" -> elementType = ElementTypes.LANDUSE_INDUSTRIAL;
                    case "grass", "recreation_ground" -> elementType = ElementTypes.LANDUSE_GRASS;
                    case "retail" -> elementType = ElementTypes.LANDUSE_RETAIL;
                    case "military" -> elementType = ElementTypes.LANDUSE_MILITARY;
                    case "cemetery" -> elementType = ElementTypes.LANDUSE_CEMETERY;
                    case "orchard" -> elementType = ElementTypes.LANDUSE_ORCHARD;
                    case "allotments" -> elementType = ElementTypes.LANDUSE_ALLOTMENTS;
                    case "construction" -> elementType = ElementTypes.LANDUSE_CONSTRUCTION;
                    case "railway" -> elementType = ElementTypes.LANDUSE_RAILWAY;
                    case "farmyard" -> elementType = ElementTypes.LANDUSE_FARMYARD;
                    case "quarry" -> elementType = ElementTypes.LANDUSE_QUARRY;
                }
            }
            case "natural" -> {
                switch (value) {
                    case "water" -> elementType = ElementTypes.NATURAL_WATER;
                    case "coastline" -> elementType = ElementTypes.NATURAL_COASTLINE;
                    case "scrub" -> elementType = ElementTypes.NATURAL_SCRUB;
                    case "wood" -> elementType = ElementTypes.NATURAL_WOOD;
                    case "sand" -> elementType = ElementTypes.NATURAL_SAND;
                    case "heath" -> elementType = ElementTypes.NATURAL_HEATH;
                    case "grassland" -> elementType = ElementTypes.NATURAL_GRASSLAND;
                    case "peninsula" -> {
                        if (currentRelation != null) {
                            if (currentRelation.getName() != null) {
                                if (currentRelation.getName().equalsIgnoreCase("jylland")) {
                                    boundary = ElementTypes.BOUNDARY_JYLLAND;
                                }
                            }
                        }
                    }
                }
            }
            case "railway" -> {
                switch (value) {
                    case "rail" -> elementType = ElementTypes.RAILWAY_RAIL;
                    case "light_rail" -> elementType = ElementTypes.RAILWAY_LIGHT_RAIL;
                    case "platform" -> elementType = ElementTypes.RAILWAY_PLATFORM;
                }
            }
            case "man_made" -> {
                switch (value) {
                    case "pier" -> elementType = ElementTypes.MAN_MADE_PIER;
                    case "bridge", "breakwater" -> elementType = ElementTypes.MAN_MADE_BRIDGE;
                    case "embankment" -> elementType = ElementTypes.MAN_MADE_EMBANKMENT;
                }
            }

            case "waterway" -> {
                switch (value) {
                    case "stream" -> elementType = ElementTypes.WATERWAY_WATER_STREAM;
                    case "river" -> elementType = ElementTypes.WATERWAY_WATER_RIVER;
                }
            }
            case "place" -> {
                switch (value) {
                    case "islet" -> boundary = ElementTypes.BOUNDARY_ISLET;
                    case "island" -> {
                        if (currentRelation != null) {
                            if (currentRelation.getName() == null) {
                                boundary = ElementTypes.BOUNDARY_ISLAND;
                            } else if (!currentRelation.getName().equalsIgnoreCase("vendsyssel-thy")) {
                                boundary = ElementTypes.BOUNDARY_ISLAND;
                            }
                        }

                    }
                }

            }
            case "leisure" -> {
                switch (value) {
                    case "stadium" -> elementType = ElementTypes.LEISURE_STADIUM;
                    case "common" -> elementType = ElementTypes.LANDUSE_MEADOW;
                    case "park", "garden" -> elementType = ElementTypes.LEISURE_PARK;
                    case "playground" -> elementType = ElementTypes.LEISURE_PLAYGROUND;
                    case "golf_course", "pitch", "track" -> elementType = ElementTypes.LEISURE_SPORT;
                    case "sports-centre" -> elementType = ElementTypes.LEISURE_SPORT_CENTRE;
                }
            }
            case "amenity" -> {
                switch (value) {
                    case "parking" -> elementType = ElementTypes.AMENITY_PARKING;
                }
            }
            case "aeroway" -> {
                switch (value) {
                    case "runway" -> elementType = ElementTypes.AEROWAY_RUNWAY;
                    case "aerodrome" -> elementType = ElementTypes.AEROWAY_AERODROME;
                    case "taxiway" -> elementType = ElementTypes.AEROWAY_TAXIWAY;
                    case "apron" -> elementType = ElementTypes.AEROWAY_APRON;

                }
            }

            case "except" -> {
                if (currentRelation != null) {
                    except = value.split(";");
                }
            }

            case "restriction" -> {

                if (currentRelation != null) {

                    try {
                        RestrictionType type = null;
                        switch (value) {
                            case "no_right_turn" -> {
                                type = RestrictionType.NO_RIGHT_TURN;
                            }
                            case "no_left_turn" -> {
                                type = RestrictionType.NO_LEFT_TURN;

                            }
                            case "no_u_turn" -> {
                                type = RestrictionType.NO_U_TURN;
                            }
                            case "no_straight_on" -> {
                                type = RestrictionType.NO_STRAIGHT_ON;

                            }
                            case "only_right_turn" -> {
                                type = RestrictionType.ONLY_RIGHT_TURN;

                            }
                            case "only_left_turn" -> {
                                type = RestrictionType.ONLY_LEFT_TURN;

                            }
                            case "only_u_turn" -> {
                                type = RestrictionType.ONLY_U_TURN;

                            }
                            case "only_straight_on" -> {
                                type = RestrictionType.ONLY_STRAIGHT_ON;
                            }
                            case "no_entry" -> {
                                type = RestrictionType.NO_ENTRY;
                            }
                        }

                        long from = currentRelation.getOther().getFirst().getID();
                        long to = currentRelation.getOther().getLast().getID();
                        long via = currentNodes.getFirst().getID();

                        if (except != null) {


                            Set<TransportOption> excemption = new HashSet<>();
                            for (String s : except) {
                                switch (s) {
                                    case "motorcar" -> {
                                        excemption.add(TransportOption.CAR);
                                    }
                                    case "bicycle" -> {
                                        excemption.add(TransportOption.BIKE);
                                    }
                                }
                            }

                            if (!excemption.isEmpty() && type != null) {
                                graphHandler.addRestriction(from, via, to, type, excemption);
                                return;
                            }
                        }

                        if (type != null) {
                            graphHandler.addRestriction(from, via, to, type);
                        }

                    } catch (NoSuchElementException e) {
                        return;
                    }
                }
            }

            case "oneway" -> {
                switch (value) {
                    case "yes" -> backwardDirection = false;
                    case "-1" -> forwardDirection = false;
                }
            }

            case "motor_vehicle" -> {
                switch (value) {
                    case "no", "agricultural", "forestry", "delivery", "military" -> {
                        isDriveable = false;
                    }
                    case "private", "destination" -> {
                        privateRoad = true;
                    }
                }
            }

            case "name" -> {
                name = value;
                if (currentWay != null) currentWay.setName(value);
                if (currentRelation != null) currentRelation.setName(value);
            }
            case "maxspeed" -> {
                try {
                    maxSpeed = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    maxSpeed = 0;
                }
            }
            case "junction" -> {
                if (value.equals("roundabout")) {
                    backwardDirection = false;
                }
            }
            case "bicycle" -> {
                switch (value) {
                    case "no" -> isBikeable = false;
                    case "yes" -> isBikeable = true;
                }
            }
            case "area" -> {
                isArea = true;
            }
            case "foot" -> {
                switch (value) {
                    case "no" -> isWalkable = false;
                    case "yes" -> isWalkable = true;

                }
            }
            case "sidewalk" -> {
                switch (value) {
                    case "none" -> isWalkable = false;
                    case "both", "right", "left" -> isWalkable = true;
                }
            }
            case "type" -> {
                switch (value) {
                    case "multipolygon" -> multipolygon = true;
                }
            }
        }
    }

    /**
     * Get a reasonable default speed limit for a highway type.
     *
     * @param highwayType the ElementTypes enum value
     * @return speed limit in km/h
     */
    public int getMaxSpeed(ElementTypes highwayType) {
        switch (highwayType) {
            case HIGHWAY_MOTORWAY -> {
                return 130;
            }
            case HIGHWAY_RESIDENTIAL, HIGHWAY_SERVICE -> {
                return 50;
            }
            case HIGHWAY_PEDESTRIAN, HIGHWAY_CYCLEWAY, HIGHWAY_PATH -> {
                return 20;
            }
            default -> {
                return 80;
            }
        }
    }

    /**
     * Update the loading controller with a message.
     *
     * @param text         message to show
     * @param forceUpdate  whether to force UI refresh
     */
    public void updateInfoText(String text, boolean forceUpdate) {
        if (lc != null) {
            lc.updateInfoText(text, forceUpdate);
        }
    }


    /**
     * Update the loading controller with an object reference.
     *
     * @param o           object to describe
     * @param forceUpdate whether to force UI refresh
     */
    public void updateInfoText(Object o, boolean forceUpdate) {
        if (lc != null) {
            lc.updateInfoText(o, forceUpdate);
        }
    }
}