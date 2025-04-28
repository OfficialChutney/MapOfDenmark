package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Model;
import com.mapofdenmark.View.Controllers.LoadingController;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

public class OSMReader extends Thread {

    private LoadingController lc;
    private String fileName;
    private Model model;
    private InputStream zipInput;
    private long zipSize;
    private String zipFileName;

    public OSMReader(LoadingController lc, String fileName, Model model) {
        this.lc = lc;
        this.fileName = fileName;
        this.model = model;
        zipInput = null;
        zipSize = 0L;
        zipFileName = null;
    }

    private void loadOSM(ProgressInputStream progressStream, String filename) {
        try {
            XMLReader reader = XMLReaderFactory.createXMLReader();
            reader.setContentHandler(new OSMParser(this, filename, lc));
            reader.parse(progressStream.getSource());

        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        } catch (SAXException e) {
            e.printStackTrace();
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

    private void loadZIP() {
        try {
            ZipFile zipFile = new ZipFile(fileName);
            zipSize = 0;
            zipFileName = null;

            for (ZipEntry entry : zipFile.stream().toList()) {
                String name = entry.getName().toLowerCase();
                if (name.endsWith(".obj")) {
                    zipInput = new BufferedInputStream(zipFile.getInputStream(entry));
                    zipSize = entry.getSize();
                    zipFileName = entry.getName();
                    break;
                } else if (name.endsWith(".osm") && zipInput == null) {
                    zipInput = new BufferedInputStream(zipFile.getInputStream(entry));
                    zipSize = entry.getSize();
                    zipFileName = entry.getName();
                }
            }

            if (zipInput == null) {
                throw new RuntimeException("No eligible files in zip file found");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void readFile() {
        try {
            String fileNameLower = fileName.toLowerCase();

            if (fileNameLower.endsWith(".zip")) {
                loadZIP();
            }
            ProgressInputStream file;
            if (zipInput == null) {
                FileInputStream fis = new FileInputStream(fileName);
                file = new ProgressInputStream(fis, fis.getChannel().size(), lc);
            } else {
                file = new ProgressInputStream(zipInput, zipSize, lc);
                fileNameLower = zipFileName.toLowerCase();
            }


            if (fileNameLower.endsWith(".osm")) {
                loadOSM(file, fileName);
            } else if (fileNameLower.endsWith(".obj")) {
                loadOBJ(file);
            } else {
                throw new RuntimeException("The file type is not supported!");
            }

        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            try {
                Files.deleteIfExists(Paths.get(fileName));
                throw new RuntimeException("Object file was corrupted. Please try again");
            } catch (IOException ef) {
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
