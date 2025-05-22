package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Controller.UIControllers.LoadingController;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Reads OSM XML, serialized objects, or ZIP archives and feeds data into the model.
 * <p>
 * Supports input formats: .osm XML, .obj serialized ContentWrapper, and .zip
 * containing either. Reports progress through a LoadingController.
 * </p>
 */
public class OSMReader extends Thread {

    private LoadingController lc;
    private String fileName;
    private Model model;
    private InputStream zipInput;
    private long zipSize;
    private String zipFileName;

    /**
     * Constructs an OSMReader for the specified file, reporting progress to the given controller.
     *
     * @param lc       UI controller for showing load progress
     * @param fileName path to .osm, .obj, or .zip file
     * @param model    application model to notify when done
     */
    public OSMReader(LoadingController lc, String fileName, Model model) {
        this.lc = lc;
        this.fileName = fileName;
        this.model = model;
        zipInput = null;
        zipSize = 0L;
        zipFileName = null;
    }

    /**
     * Initialize a SAX parser to read OSM XML with progress tracking.
     *
     * @param progressStream wrapped input stream for progress reporting
     * @param filename       original filename (used for output naming)
     */
    private void loadOSM(ProgressInputStream progressStream, String filename) {
        try {
            SAXParserFactory readerFactory = SAXParserFactory.newInstance();
            readerFactory.setNamespaceAware(false);
            readerFactory.setValidating(false);
            XMLReader reader = readerFactory.newSAXParser().getXMLReader();

            reader.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
            reader.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            reader.setFeature("http://xml.org/sax/features/external-general-entities", false);
            reader.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            reader.setContentHandler(new OSMParser(this, filename, lc));
            reader.parse(progressStream.getSource());

        } catch (FileNotFoundException | ParserConfigurationException e) {
            System.out.println("File not found!");
        } catch (SAXException e) {
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("IOException thrown!");
        }

    }

    /**
     * Deserialize a ContentWrapper from a .obj stream and hand it to the model.
     *
     * @param progressStream wrapped input stream for progress reporting
     * @throws IOException            if I/O errors occur during reading
     * @throws ClassNotFoundException if the serialized class cannot be found
     */
    private void loadOBJ(ProgressInputStream progressStream) throws IOException, ClassNotFoundException {
        lc.setScaling(1.0);
        lc.updateInfoText("Loading object file...", true);
        parsingDone(ObjectFileInstantiator.loadObjects(progressStream));

    }

    /**
     * Open a ZIP file and find the first .obj or .osm entry for reading.
     */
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

    /**
     * Decide input type (.zip/.osm/.obj), wrap in progress tracker, and dispatch.
     */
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

    /**
     * Notify the model that parsing has finished.
     *
     * @param contentWrapper the fully constructed content wrapper
     */
    public void parsingDone(ContentWrapper contentWrapper) {
        model.parsingDone(contentWrapper);
    }

    /**
     * Thread entry point: start reading the file.
     */
    @Override
    public void run() {
        readFile();
    }
}
