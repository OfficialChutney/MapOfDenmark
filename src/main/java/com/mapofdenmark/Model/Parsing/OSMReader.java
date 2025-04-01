package com.mapofdenmark.Model.Parsing;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

public class OSMReader {

    private boolean finished;
    private ContentWrapper content;

    public OSMReader() {
        finished = false;
    }

    public void loadOSM(String fileName) {
        try {
            FileInputStream file = new FileInputStream(fileName);
            InputSource source = new InputSource(file);
            XMLReader reader = XMLReaderFactory.createXMLReader();
            reader.setContentHandler(new OSMParser(this));
            reader.parse(source);

        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        } catch (SAXException e) {
            System.out.println("SAX Exception thrown!");
        } catch (IOException e) {
            System.out.println("IOException thrown!");
        }



    }


    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public boolean isFinished() {
        return finished;
    }

    public ContentWrapper getContent() {
        return content;
    }

    public void setContent(ContentWrapper content) {
        this.content = content;
    }
}
