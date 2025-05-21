package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Controller.UIControllers.LoadingController;
import org.xml.sax.InputSource;

import java.io.*;

/**
 * InputStream wrapper that tracks bytes read and updates a progress bar.
 * <p>
 * All read operations advance an internal counter and periodically notify
 * the supplied LoadingController of overall progress.
 * </p>
 */
public class ProgressInputStream extends BufferedInputStream {

    private final long totalBytes;
    private long bytesRead;
    private long lastUpdate;
    private static final int BUFFER_SIZE = 64 * 1024;
    private LoadingController lc;

    /**
     * Wraps an InputStream to monitor read progress.
     *
     * @param in          the source stream to wrap
     * @param totalBytes  total number of bytes expected (for calculating percentage)
     * @param lc          controller to receive progress updates
     * @throws IOException if an I/O error occurs during stream setup
     */
    protected ProgressInputStream(InputStream in, long totalBytes, LoadingController lc) throws IOException {
        super(in, BUFFER_SIZE);
        this.totalBytes = totalBytes;
        this.lc = lc;
    }

    /**
     * Read a single byte and update the progress count.
     *
     * @return the byte read, or -1 if end of stream
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read() throws IOException {
        int b = super.read();
        if(b != -1) bytesRead++;
        updateProgress();
        return b;
    }

    /**
     * Read up to b.length bytes into an array and update progress.
     *
     * @param b buffer to read into
     * @return number of bytes read, or -1 if end of stream
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(byte[] b) throws IOException {
        return read(b, 0, b.length);
    }


    /**
     * Read up to len bytes into an array slice and update progress.
     *
     * @param b   buffer to read into
     * @param off offset at which to start storing bytes
     * @param len maximum number of bytes to read
     * @return actual number of bytes read, or -1 if end of stream
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        int numBytesRead = super.read(b, off, len);
        if(numBytesRead > 0) {
            bytesRead += numBytesRead;
        }
        updateProgress();
        return numBytesRead;
    }

    /**
     * Wrap this stream as a SAX InputSource.
     *
     * @return new InputSource using this stream
     */
    public InputSource getSource() {
        return new InputSource(this);
    }

    /**
     * Calculate fraction of bytes read so far.
     *
     * @return progress ratio in [0.0, 1.0]
     */
    public double getProgress() {
        return totalBytes == 0 ? 0 : (double) bytesRead / totalBytes;
    }

    /**
     * Notify the controller of progress if at least 200ms have passed since last update.
     */
    public void updateProgress() {
        long now = System.currentTimeMillis();
        if (now - lastUpdate > 200) {
            lc.updateProgressBar(getProgress());
            lastUpdate = now;
        }
    }

}
