package com.mapofdenmark;

import java.io.*;
import java.nio.file.Files;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws IOException {
        File pbfFile = new File("src/main/resources/denmark-latest.osm.pbf");

        System.out.println(pbfFile.hashCode());

        final long A = 2654435761L;
        int key = 18473605;
        long hash = (key * A) & 0xFFFFFFFFL;
        long index = (int) (hash % 32);

        System.out.println(index);


    }
}