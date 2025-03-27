package com.mapofdenmark.Model;

import com.mapofdenmark.Model.ADT.IntHashMap;
import com.mapofdenmark.Model.Elements.*;

import javax.xml.XMLConstants;
import javax.xml.stream.*;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

public class OSMParser {

    private final String NODE = "node";
    private final String WAY = "way";
    private final String RELATION = "relation";
    private final String TAG = "tag";
    private final String CHILD_NODE = "nd";
    private final String MEMBER = "member";
    private final String RESTRICTION = "restriction";
    private final String EXCEPT = "except";
    private final String BOUNDS = "bounds";
    private final String TYPE_MOTORCAR = "motorcar";
    private final IntHashMap<Relation> relations;
    private final IntHashMap<Way> ways;
    private final IntHashMap<Node> nodes;
    private final ArrayList<Way> roads;
    Bound bound;


    XMLInputFactory factory;

    public OSMParser() {
        factory = XMLInputFactory.newInstance();
        nodes = new IntHashMap<>(1000);
        ways = new IntHashMap<>(1000);
        relations = new IntHashMap<>(500);
        roads = new ArrayList<>(1000);
        bound = null;
    }


    public ElementWrapper parse(String filepath) throws XMLStreamException, IOException {

        XMLStreamReader input = factory.createXMLStreamReader(new FileInputStream(filepath));
        System.out.println("Parsing started");
        while (input.hasNext()) {


            int elementType = input.next();

            if (elementType == XMLStreamConstants.START_ELEMENT) {
                String elementName = input.getLocalName();

                switch (elementName) {
                    case NODE -> {
                        Node node = createNode(input);
                        nodes.put(node.getId(), node);
                    }
                    case WAY -> {
                        Way way = createWay(input);
                        ways.put(way.getId(), way);
                    }
                    case RELATION -> {
                        Relation relation = createRelation(input);
                        relations.put(relation.getId(), relation);
                    }
                    case BOUNDS -> {
                        double minLat = Double.parseDouble(input.getAttributeValue(null, "minlat"));
                        double minLon = Double.parseDouble(input.getAttributeValue(null, "minlon"));
                        double maxLat = Double.parseDouble(input.getAttributeValue(null, "maxlat"));
                        double maxLon = Double.parseDouble(input.getAttributeValue(null, "maxlon"));
                        //bound = new Bound(minLat, minLon, maxLat, maxLon);
                        Bound.setMinLat(minLat);
                        Bound.setMinLon(minLon);
                        Bound.setMaxLat(maxLat);
                        Bound.setMaxLon(maxLon);

                    }
                }

            }

            if(elementType == XMLStreamConstants.END_DOCUMENT) {
                System.out.println("Done parsing");
            }

        }

        return new ElementWrapper(bound,nodes, ways, relations, null,null);
    }

    private Node createNode(XMLStreamReader input) throws XMLStreamException {
        long id = getId(input);
        double lat = Double.parseDouble(input.getAttributeValue(null, "lat"));
        double lon = Double.parseDouble(input.getAttributeValue(null, "lon"));
        HashMap<String, String> tags = null;

        while (input.hasNext()) {
            int elementType = input.next();
            switch (elementType) {

                case XMLStreamConstants.START_ELEMENT -> {
                    String elementName = input.getLocalName();

                    if (elementName.equals(TAG)) {

                        if(tags == null) tags = new HashMap<>();

                        String key = input.getAttributeValue(null, "k");
                        String value = input.getAttributeValue(null, "v");

                        tags.put(key, value);
                    }

                }

                case XMLStreamConstants.END_ELEMENT -> {
                    String elementName = input.getLocalName();
                    if (elementName.equals(NODE)) {
                        return new Node(bound,id, tags, lat, lon);
                    }


                }
            }


        }

        throw new ArithmeticException("Node could not be made. Error in OSM file. No tag or end Node found.");


    }

    private Way createWay(XMLStreamReader input) throws XMLStreamException {
        long id = getId(input);
        HashMap<String, String> tags = null;

        int capacity = 40;
        long[] nodeIds = new long[capacity];
        int nodeCount = 0;
        boolean isHighway = false;
        while (input.hasNext()) {
            int elementType = input.next();
            switch (elementType) {
                case XMLStreamConstants.START_ELEMENT -> {
                    String elementName = input.getLocalName();
                    switch (elementName) {
                        case TAG -> {
                            if(tags == null) tags = new HashMap<>();
                            String key = input.getAttributeValue(null, "k");
                            String value = input.getAttributeValue(null, "v");

                            if(key.equals("highway")) {
                                isHighway = carAccessWay(value);
                            }

                            tags.put(key, value);
                        }
                        case CHILD_NODE -> {
                            long nodeId = Long.parseLong(input.getAttributeValue(null, "ref"));

                            // Resize array dynamically if needed
                            if (nodeCount == nodeIds.length) {
                                long[] newArray = new long[nodeIds.length * 2];
                                System.arraycopy(nodeIds, 0, newArray, 0, nodeIds.length);
                                nodeIds = newArray;
                            }
                            Node node = nodes.getValue(nodeId);
                            node.incrementLinkCount();
                            nodeIds[nodeCount++] = nodeId;
                        }
                    }
                }

                case XMLStreamConstants.END_ELEMENT -> {
                    String elementName = input.getLocalName();
                    if (elementName.equals(WAY)) {
                        long[] result = new long[nodeCount];
                        System.arraycopy(nodeIds, 0, result, 0, nodeCount);
                        Way way =  new Way(id, tags, result, isHighway);
                        if(isHighway) {
                          roads.add(way);
                        }
                        return way;
                    }
                }
            }
        }

        throw new XMLStreamException("Way could not be created. Error in OSM file.");
    }

    private Relation createRelation(XMLStreamReader input) throws XMLStreamException {
        long id = getId(input);
        HashMap<String, String> tags = null;
        ArrayList<Member> members = new ArrayList<>();

        //TODO Extract logic for restrictions in separate private method.
        Node viaNode = null;
        Way fromWay = null;
        Way toWay = null;

        Node prevViaNode = null;
        Way prevFromWay = null;
        Way prevToWay = null;

        while(input.hasNext()) {
            int elementType = input.next();

            switch (elementType) {
                case XMLStreamConstants.START_ELEMENT -> {
                    String elementName = input.getLocalName();

                    switch (elementName) {
                        case MEMBER -> {
                            String type = input.getAttributeValue(null, "type");
                            long refId = Long.parseLong(input.getAttributeValue(null, "ref"));
                            String role = input.getAttributeValue(null, "role");

                            members.add(new Member(type, refId, role));
                            switch (role) {
                                case "via" -> {
                                    viaNode = nodes.getValue(refId);
                                }
                                case "from" -> {
                                    fromWay = ways.getValue(refId);
                                }
                                case "to" -> {
                                    toWay = ways.getValue(refId);
                                }
                            }


                        }
                        case TAG -> {
                            if(tags == null) tags = new HashMap<>();

                            String key = input.getAttributeValue(null, "k");
                            String value = input.getAttributeValue(null, "v");

                            tags.put(key, value);
                            if(key.equals(RESTRICTION)) {
                                String[] except = null;
                                if(tags.containsKey(EXCEPT)) {
                                    except = tags.get(EXCEPT).split(";");
                                }

                                if(viaNode == null || toWay == null || fromWay == null) {
                                    throw new IllegalArgumentException("Error in Restriction. via node or from/to way is null.");
                                }
                                if(viaNode == prevViaNode && fromWay == prevFromWay && toWay == prevToWay) {
                                    throw new IllegalArgumentException("Error in Restriction. Node and ways in restriction are identical objects to previous restriction.");
                                }

                                viaNode.setRestriction(new Restriction(id,value, fromWay, toWay, except));
                                prevViaNode = viaNode;
                                prevToWay = toWay;
                                prevFromWay = fromWay;
                            }


                        }
                    }

                }
                case XMLStreamConstants.END_ELEMENT -> {
                    String elementName = input.getLocalName();
                    if(elementName.equals(RELATION)) {
                        return new Relation(id, tags, members);
                    }

                }
            }
        }
        throw new XMLStreamException("Way could not be created. Error in OSM file.");
    }

    private long getId(XMLStreamReader input) {
        return Long.parseLong(input.getAttributeValue(null, "id"));
    }

    private boolean carAccessWay(String value) {

        Set<String> driveableValues = Set.of (
                "living_street",
                "track",
                "service",
                "residential",
                "unclassified",
                "tertiary_link",
                "tertiary",
                "secondary_link",
                "secondary",
                "primary_link",
                "primary",
                "trunk_link",
                "trunk",
                "motorway_link",
                "motorway"
        );

        return driveableValues.contains(value);


    }

    public Bound getBound(){
        return bound;
    }




}



