package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.Elements.ElementTypes;
import com.mapofdenmark.Model.Elements.Place;
import com.mapofdenmark.Model.Djikstra.GraphHandler;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Background thread that saves and loads the core app data to/from disk.
 * <p>
 * When saving, writes each part of ContentWrapper in order to an .obj file under ./data.
 * When loading, reads them back in the same sequence and rebuilds the wrapper,
 * then triggers landmark computations if needed.
 * </p>
 */
public class ObjectFileInstantiator extends Thread {

    private enum ObjReadOrder {
        ENUM_MAP,
        PLACE_MAP,
        MAP_BOUND,
        ADDRESS_MAP,
        GRAPH,
        ALPHABET,
        REVERSE_ALPHABET
    }
    private static final Set<Long> landmarkIds = Set.of(2208554046L, 1688992103L, 26559274L, 26559170L, 13707878L, 10729666901L, 26559213L, 2247730880L, 21040360L);

    private final String fileName;
    private final ContentWrapper contentWrapper;

    /**
     * Prepare a thread to write the given wrapper to "./data/{fileName}.obj".
     *
     * @param contentWrapper data to be serialized
     * @param fileName       name (without extension) for the output file
     */
    public ObjectFileInstantiator(ContentWrapper contentWrapper, String fileName) {
        this.contentWrapper = contentWrapper;
        this.fileName = fileName;
    }

    /**
     * Run the save process: write each section of the wrapper in order,
     * resetting the stream between writes to manage memory, then mark completion.
     */
    @Override
    public void run() {
        try {
            FileOutputStream fis = new FileOutputStream("./data/" + fileName + ".obj");
            BufferedOutputStream bos = new BufferedOutputStream(fis, 64 * 1024);
            ObjectOutputStream oos = new ObjectOutputStream(bos);

            for (ObjReadOrder obj : ObjReadOrder.values()) {
                switch (obj) {
                    case ENUM_MAP -> oos.writeObject(contentWrapper.getEnumMap());
                    case PLACE_MAP -> oos.writeObject(contentWrapper.getPlaceMap());
                    case MAP_BOUND -> oos.writeObject(contentWrapper.getBound());
                    case ADDRESS_MAP -> oos.writeObject(contentWrapper.getInvertedIndexMap());
                    case GRAPH -> oos.writeObject(contentWrapper.getGraph());
                    case REVERSE_ALPHABET -> oos.writeObject(contentWrapper.getReverseAlphabet());
                    case ALPHABET -> oos.writeObject(contentWrapper.getAlphabet());
                }
                oos.reset();
            }

            oos.close();
            System.out.println("Done making objectFile");
            Controller.setObjectFileDone(true);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * Read saved data from a ProgressInputStream and rebuild the ContentWrapper.
     * <p>
     * Reads each part in the same order it was saved, sets it onto a new wrapper,
     * processes landmarks if none exist, then marks loading complete.
     * </p>
     *
     * @param progressStream stream that tracks read progress
     * @return reconstructed ContentWrapper
     * @throws IOException            on read errors
     * @throws ClassNotFoundException if a class definition is missing
     */
    public static ContentWrapper loadObjects(ProgressInputStream progressStream) throws IOException, ClassNotFoundException {
        ObjectInputStream oos = new ObjectInputStream(progressStream);
        ContentWrapper contentWrapper = new ContentWrapper();
        for (ObjReadOrder obj : ObjReadOrder.values()) {
            Object object = oos.readObject();
            switch (obj) {
                case ENUM_MAP -> contentWrapper.setEnumMap(object);
                case PLACE_MAP -> contentWrapper.setPlaceMap(object);
                case MAP_BOUND -> contentWrapper.setBound(object);
                case ADDRESS_MAP -> contentWrapper.setInvertedIndexMap(object);
                case GRAPH -> contentWrapper.setGraph(object);
                case REVERSE_ALPHABET -> contentWrapper.setReverseAlphabet(object);
                case ALPHABET -> contentWrapper.setAlphabet(object);
            }
        }
        oos.close();


        if(!contentWrapper.getGraph().isAnyLandmarks()) {

            List<Place> landmarks = new ArrayList<>();

            for (ElementTypes type : ElementTypes.values()) {
                if(type.name().startsWith("PLACE_")) {

                    for (Place place : contentWrapper.getPlaceMap().get(type).getItems()) {
                        if(landmarkIds.contains(place.getID())) {
                            landmarks.add(place);
                        }
                    }

                }
            }

            GraphHandler.processLandmarks(contentWrapper.getGraph(), landmarks);

        }


        Controller.setObjectFileDone(true);

        return contentWrapper;
    }
}
