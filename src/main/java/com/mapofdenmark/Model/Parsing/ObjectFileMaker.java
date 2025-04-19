package com.mapofdenmark.Model.Parsing;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class ObjectFileMaker extends Thread {

    private final String fileName;
    private final ContentWrapper contentWrapper;

    public ObjectFileMaker(ContentWrapper contentWrapper, String fileName) {
        this.contentWrapper = contentWrapper;
        this.fileName = fileName;
    }

    @Override
    public void run() {
        try {
            FileOutputStream fis = new FileOutputStream("./data/"+fileName+".obj");
            BufferedOutputStream bos = new BufferedOutputStream(fis, 64 * 1024);
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(contentWrapper);
            oos.close();
            System.out.println("Done making OBJ FILE");
        } catch(IOException e) {
            throw new RuntimeException("Unable to make OBJ file");
        }
    }
}
