package com.mapofdenmark.Model;

import com.mapofdenmark.Model.ADT.IntHashMap;
import com.mapofdenmark.Model.Elements.ElementWrapper;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Relation;
import com.mapofdenmark.Model.Elements.Way;

import javax.xml.stream.*;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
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
    private final IntHashMap<Relation> relations;
    private final IntHashMap<Way> ways;
    private final IntHashMap<Node> nodes;
    private final ArrayList<Way> roads;



    XMLInputFactory factory;

    public OSMParser() {
        factory = XMLInputFactory.newInstance();
        nodes = new IntHashMap<>(1000);
        ways = new IntHashMap<>(1000);
        relations = new IntHashMap<>(500);
        roads = new ArrayList<>(1000);
    }


    public ElementWrapper parse(String filepath) throws FileNotFoundException, XMLStreamException {
        XMLStreamReader input = factory.createXMLStreamReader(new FileInputStream(filepath));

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
                }

            }

        }

        return new ElementWrapper(nodes, ways, relations, null,null);
    }

    private Node createNode(XMLStreamReader input) throws XMLStreamException {
        long id = getId(input);
        double lat = Double.parseDouble(input.getAttributeValue(null, "lat"));
        double lon = Double.parseDouble(input.getAttributeValue(null, "lon"));
        HashMap<String, String> tags = new HashMap<>();


        boolean isTagged = false;

        while (input.hasNext()) {
            int elementType = input.next();

            switch (elementType) {

                case XMLStreamConstants.START_ELEMENT -> {
                    String elementName = input.getLocalName();

                    if (elementName.equals(TAG)) {

                        isTagged = true;

                        String key = input.getAttributeValue(null, "k");
                        String value = input.getAttributeValue(null, "v");

                        tags.put(key, value);
                    }

                }

                case XMLStreamConstants.END_ELEMENT -> {
                    String elementName = input.getLocalName();
                    if (elementName.equals(NODE)) {
                        return new Node(id, ((isTagged) ? tags : null), lat, lon);
                    }


                }
            }


        }

        throw new ArithmeticException("Node could not be made. Error in OSM file. No tag or end Node found.");


    }

    private Way createWay(XMLStreamReader input) throws XMLStreamException {
        long id = getId(input);
        HashMap<String, String> tags = new HashMap<>();

        int capacity = 40;
        long[] nodeIds = new long[capacity];
        int nodeCount = 0;
        boolean isTagged = false;
        boolean isHighway = false;
        while (input.hasNext()) {
            int elementType = input.next();

            switch (elementType) {
                case XMLStreamConstants.START_ELEMENT -> {
                    String elementName = input.getLocalName();
                    switch (elementName) {
                        case TAG -> {
                            isTagged = true;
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
                        Way way =  new Way(id, isTagged ? tags : null, result, isHighway);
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

    //TODO - I don't know how to parse/build datastructure for relations. I don't get them yet so unsure of best practice
    private Relation createRelation(XMLStreamReader input) throws XMLStreamException {
        return null;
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




}



