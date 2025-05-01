package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Controller.Controller;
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

/**
 * Reads OSM or serialized object files, handles ZIP archives, parses content,
 * and notifies the application model when parsing is complete.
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
     * @param lc       loading controller for progress updates
     * @param fileName path to the OSM, OBJ, or ZIP file to read
     * @param model    application model to notify when parsing is done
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
     * Opens and parses an OSM XML stream using a SAX parser.
     *
     * @param progressStream wrapped input stream for progress reporting
     * @param filename       original filename (used for output naming)
     */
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

    /**
     * Loads and deserializes a .obj file into a ContentWrapper, then notifies completion.
     *
     * @param progressStream wrapped input stream for progress reporting
     * @throws IOException            if I/O errors occur during reading
     * @throws ClassNotFoundException if the serialized class cannot be found
     */
    private void loadOBJ(ProgressInputStream progressStream) throws IOException, ClassNotFoundException {
        lc.setScaling(1.0);
        lc.updateInfoText("Loading object file...", true);
        ObjectInputStream oos = new ObjectInputStream(progressStream);
        parsingDone((ContentWrapper) oos.readObject());
        Controller.setObjectFileDone(true);
    }

    /**
     * Scans a ZIP archive for a .obj or .osm entry and prepares its input stream.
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
     * Determines file type, wraps with a progress stream, and invokes the appropriate loader.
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
     * Called by loaders when parsing is complete to notify the application model.
     *
     * @param contentWrapper the fully constructed content wrapper
     */
    public void parsingDone(ContentWrapper contentWrapper) {
        model.parsingDone(contentWrapper);
    }

    /**
     * Entry point for the thread; invokes {@link #readFile()}.
     */
    @Override
    public void run() {
        readFile();
    }
}
