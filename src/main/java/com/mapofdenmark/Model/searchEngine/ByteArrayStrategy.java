package com.mapofdenmark.Model.searchEngine;

import it.unimi.dsi.fastutil.Hash;

import java.io.Serializable;
import java.util.Arrays;

public class ByteArrayStrategy implements Hash.Strategy<byte[]>, Serializable {

    private static final long serialVersionUID = -3820720795947683801L;

    @Override
    public int hashCode(byte[] data) {
        return Arrays.hashCode(data);
    }

    @Override
    public boolean equals(byte[] a, byte[] b) {
        return Arrays.equals(a, b);
    }
}

