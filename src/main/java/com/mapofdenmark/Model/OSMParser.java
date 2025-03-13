package com.mapofdenmark.Model;

import com.mapofdenmark.Model.Elements.Node;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Iterator;

public class OSMParser {

    private final String NODE = "node";
    private final String WAY = "way";
    private final String RELATION = "relation";
    private final String TAG = "tag";
    private final String CHILD_NODE = "nd";
    private final String MEMBER = "member";

    XMLInputFactory factory;

    public OSMParser() {
        factory = XMLInputFactory.newInstance();

    }


    public void parse(String filepath) throws FileNotFoundException, XMLStreamException {
        XMLEventReader reader = factory.createXMLEventReader(new FileInputStream(filepath));

        while(reader.hasNext()) {

            XMLEvent event = reader.nextEvent();

            if(event.isStartElement()) {
                StartElement startElement = event.asStartElement();

                String elementname = startElement.getName().getLocalPart();
                switch (elementname) {
                    case NODE -> {
                        createNode(reader, startElement);
                    }
                }
            }


        }
    }

    private Node createNode(XMLEventReader reader, StartElement nodeElement) throws XMLStreamException {
        String endElementString = "";

        int lat;
        int lon;



        while(endElementString != NODE && reader.hasNext()) {

            XMLEvent event = reader.nextEvent();

            if(event.isStartElement()) {

                StartElement startElement = event.asStartElement();
                String elementName = startElement.getName().getLocalPart();

                switch (elementName) {
                    case TAG -> {

                    }
                }



            } else {
                endElementString = event.asEndElement().getName().getLocalPart();
            }




        }



    }


}
