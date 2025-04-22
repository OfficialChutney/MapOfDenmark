package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Model;
import com.mapofdenmark.View.Controllers.LoadingController;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class OSMReader extends Thread {

    private LoadingController lc;
    private String fileName;
    private Model model;

    public OSMReader(LoadingController lc, String fileName, Model model) {
        this.lc = lc;
        this.fileName = fileName;
        this.model = model;
    }

    private void loadOSM(ProgressInputStream progressStream, String filename) {
        try {
            XMLReader reader = XMLReaderFactory.createXMLReader();
            reader.setContentHandler(new OSMParser(this, filename, lc));
            reader.parse(progressStream.getSource());

        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        } catch (SAXException e) {
            System.out.println("SAX Exception thrown!");
        } catch (IOException e) {
            System.out.println("IOException thrown!");
        }

    }

    private void loadOBJ(ProgressInputStream progressStream) throws IOException, ClassNotFoundException {
        lc.setScaling(1.0);
        lc.updateInfoText("Loading object file...", true);
        ObjectInputStream oos = new ObjectInputStream(progressStream);
        parsingDone((ContentWrapper) oos.readObject());
    }

    public void readFile() {
        try {
            String fileNameLower = fileName.toLowerCase();
            ProgressInputStream file = new ProgressInputStream(new FileInputStream(fileName), lc);

            if (fileNameLower.endsWith(".osm")) {
                loadOSM(file, fileName);
            } else if (fileNameLower.endsWith(".obj")) {
                loadOBJ(file);
            } else if(fileNameLower.endsWith(".zip")) {
                //load ZIP
            } else {
                throw new RuntimeException("The file type is not supported!");
            }

        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            try {
                Files.deleteIfExists(Paths.get(fileName));
                throw new RuntimeException("Object file was corrupted. Please try again");
            } catch(IOException ef) {
                throw new RuntimeException("Error in deleting corrupt file.");
            }
        }

    }

    public void parsingDone(ContentWrapper contentWrapper) {
        model.parsingDone(contentWrapper);
    }

    @Override
    public void run() {
        readFile();
    }
}
