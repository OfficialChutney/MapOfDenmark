package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.View.Controllers.LoadingController;
import org.xml.sax.InputSource;

import java.io.*;

public class ProgressInputStream extends BufferedInputStream {

    private final long totalBytes;
    private long bytesRead;
    private long lastUpdate;
    private boolean kdTreeFixed;
    private boolean coastlinesFixed;
    private boolean convertingToBytes;
    private String log;
    private static final int BUFFER_SIZE = 64 * 1024;
    private LoadingController lc;


    /**
     * Creates a {@code FilterInputStream}
     * by assigning the  argument {@code in}
     * to the field {@code this.in} so as
     * to remember it for later use.
     *
     * @param in the underlying input stream, or {@code null} if
     *           this instance is to be created without an underlying stream.
     */
    protected ProgressInputStream(FileInputStream in, LoadingController lc) throws IOException {
        super(in, BUFFER_SIZE);
        totalBytes = in.getChannel().size();
        this.lc = lc;
    }

    @Override
    public int read() throws IOException {
        int b = super.read();
        if(b != -1) bytesRead++;
        updateProgress();
        return b;
    }

    @Override
    public int read(byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        int numBytesRead = super.read(b, off, len);
        if(numBytesRead > 0) {
            bytesRead += numBytesRead;
        }
        updateProgress();
        return numBytesRead;
    }

    public InputSource getSource() {
        return new InputSource(this);
    }

    public double getProgress() {
        return totalBytes == 0 ? 0 : (double) bytesRead / totalBytes;
    }

    public void updateProgress() {
        long now = System.currentTimeMillis();
        if (now - lastUpdate > 200) { // Update every 200ms
            lc.updateProgressBar(getProgress());
            lastUpdate = now;
        }
    }

    public void updateInformationText(ProgressItem item) {
        lc.updateInfoText(item.informationText());
    }

}
