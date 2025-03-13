package com.mapofdenmark.Model;

import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.*;

public class OSMReader implements Serializable {

    private SAXParserFactory factory;
    private SAXParser saxParser;

    public OSMReader()  {
        factory = SAXParserFactory.newInstance();

        try {
            saxParser = factory.newSAXParser();
        } catch (ParserConfigurationException | SAXException e) {
            e.printStackTrace();
        }
    }

    public void parseOSM(String filename) throws Exception {
        saxParser.parse(new FileInputStream(filename), new OSMHandler());


    }


    public void parseOSM(FileInputStream file) throws Exception {
        saxParser.parse(file, new OSMHandler());


    }


}
