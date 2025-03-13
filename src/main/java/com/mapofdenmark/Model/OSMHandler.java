package com.mapofdenmark.Model;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public class OSMHandler extends DefaultHandler {

    private final StringBuilder currentValue = new StringBuilder();
    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {
        currentValue.append(ch, start, length);
    }

    @Override
    public void startDocument () throws SAXException {
        System.out.println("Starting Document");
    }

    @Override
    public void endDocument () throws SAXException {
        System.out.println("end Document");
    }

    @Override
    public void startElement (String uri, String localName, String qName, Attributes attributes) throws SAXException {
        // reset the tag value
        System.out.println("Starting Element: " + qName);
    }


    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        System.out.println(currentValue.toString());
    }





    }
