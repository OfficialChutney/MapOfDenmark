package com.mapofdenmark.Model.Parsing;

import org.xml.sax.Attributes;
import org.xml.sax.ContentHandler;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

public abstract class OSMContentHandler implements ContentHandler

{
    @Override
    public void setDocumentLocator(Locator locator) {

    }

    @Override
    public abstract void startDocument() throws SAXException;

    @Override
    public abstract void endDocument() throws SAXException;

    @Override
    public void startPrefixMapping(String prefix, String uri) throws SAXException {

    }

    @Override
    public void endPrefixMapping(String prefix) throws SAXException {

    }

    @Override
    public abstract void startElement(String uri, String localName, String qName, Attributes atts) throws SAXException;
    @Override
    public abstract void endElement(String uri, String localName, String qName) throws SAXException;

    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {

    }

    @Override
    public void ignorableWhitespace(char[] ch, int start, int length) throws SAXException {

    }

    @Override
    public void processingInstruction(String target, String data) throws SAXException {

    }

    @Override
    public void skippedEntity(String name) throws SAXException {

    }
}
