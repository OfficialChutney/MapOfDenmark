package com.mapofdenmark.Model.Parsing;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.*;

public class OSMReader {

    private boolean finished;
    private ContentWrapper contentWrapper;

    public OSMReader() {
        finished = false;
    }

    private void loadOSM(ProgressInputStream progressStream, String filename) {
        try {
            XMLReader reader = XMLReaderFactory.createXMLReader();
            reader.setContentHandler(new OSMParser(this, filename));
            reader.parse(progressStream.getSource());

        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        } catch (SAXException e) {
            System.out.println("SAX Exception thrown!");
        } catch (IOException e) {
            System.out.println("IOException thrown!");
        }

    }

    public void loadOBJ(ProgressInputStream progressStream) throws IOException, ClassNotFoundException {
        ObjectInputStream oos = new ObjectInputStream(progressStream);
        contentWrapper = (ContentWrapper) oos.readObject();


    }

    public void readFile(String fileName) {

        try {

            String fileNameLower = fileName.toLowerCase();
            ProgressInputStream file = new ProgressInputStream(new FileInputStream(fileName));

            if (fileNameLower.endsWith(".osm")) {
                loadOSM(file, fileName);
            } else if (fileNameLower.endsWith(".obj")) {
                loadOBJ(file);
            } else if(fileNameLower.endsWith(".zip")) {
                //load ZIP
            } else {
                throw new RuntimeException("The file type is not supported!");
            }

        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("The file type is not found!");
        }

    }


    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setContentWrapper(ContentWrapper contentWrapper) {
        this.contentWrapper = contentWrapper;
    }

    public ContentWrapper getContentWrapper() {
        return contentWrapper;
    }
}
