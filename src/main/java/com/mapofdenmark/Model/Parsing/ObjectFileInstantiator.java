package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Controller.Controller;

import java.io.*;

/**
 * A thread that serializes a {@link ContentWrapper} object to a file in the ./data directory.
 * <p>
 * Writes the object to a file with the specified name and ".obj" extension using buffered streams.
 * Logs completion or prints stack trace on I/O errors.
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

    private final String fileName;
    private final ContentWrapper contentWrapper;

    /**
     * Constructs an ObjectFileMaker thread for serializing the given ContentWrapper.
     *
     * @param contentWrapper the ContentWrapper instance to serialize
     * @param fileName       the base name (without extension) of the output file
     */
    public ObjectFileInstantiator(ContentWrapper contentWrapper, String fileName) {
        this.contentWrapper = contentWrapper;
        this.fileName = fileName;
    }

    /**
     * Performs the serialization of the ContentWrapper to a file.
     * <p>
     * Creates a FileOutputStream to "./data/{fileName}.obj", wraps it in a BufferedOutputStream,
     * then an ObjectOutputStream to write the contentWrapper object.
     * </p>
     * <p>
     * On successful write, prints a completion message to standard output.
     * If an IOException occurs, prints the stack trace.
     * </p>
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
        Controller.setObjectFileDone(true);

        return contentWrapper;
    }
}
