package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Controller.Controller;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * A thread that serializes a {@link ContentWrapper} object to a file in the ./data directory.
 * <p>
 * Writes the object to a file with the specified name and ".obj" extension using buffered streams.
 * Logs completion or prints stack trace on I/O errors.
 * </p>
 */
public class ObjectFileMaker extends Thread {

    private final String fileName;
    private final ContentWrapper contentWrapper;

    /**
     * Constructs an ObjectFileMaker thread for serializing the given ContentWrapper.
     *
     * @param contentWrapper the ContentWrapper instance to serialize
     * @param fileName the base name (without extension) of the output file
     */
    public ObjectFileMaker(ContentWrapper contentWrapper, String fileName) {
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
            FileOutputStream fis = new FileOutputStream("./data/"+fileName+".obj");
            BufferedOutputStream bos = new BufferedOutputStream(fis, 64 * 1024);
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(contentWrapper);
            oos.close();
            System.out.println("Object file done");
            Controller.setObjectFileDone(true);
        } catch(IOException e) {
            e.printStackTrace();
        }
    }
}
