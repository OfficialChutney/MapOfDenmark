package com.mapofdenmark.Model.Parsing;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public class TestParser extends OSMContentHandler{

    private long startTime;

    @Override
    public void startDocument() throws SAXException {
        System.out.println("Starting");
        startTime = System.currentTimeMillis();
    }

    @Override
    public void endDocument() throws SAXException {

        System.out.println("Time to parse: " + (System.currentTimeMillis() - startTime));
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes atts) throws SAXException {

    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {

    }
}
