package com.mapofdenmark.Model;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

public class OSMParser {

    XMLInputFactory factory;
    XMLEventReader reader;

    public OSMParser() {
        factory = XMLInputFactory.newInstance();

    }


    public void parse(String filepath) throws FileNotFoundException, XMLStreamException {
        reader = factory.createXMLEventReader(new FileInputStream(filepath));

        while(reader.hasNext()) {

            XMLEvent event = reader.nextEvent();

            if(event.isStartElement()) {
                StartElement startElement = event.asStartElement();
                System.out.println(startElement.getName());
            }

            if(event.isEndElement()) {
                EndElement endElement = event.asEndElement();
                System.out.println(endElement.getName());
            }




        }
    }


}
