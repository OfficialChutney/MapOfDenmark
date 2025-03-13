package com.mapofdenmark;

import com.mapofdenmark.Model.OSMParser;

public class Main {

    public static void main(String[] args) throws Exception {

        String filePath = "./src/main/resources/bornholm.osm";
        System.out.println("HELLO");


        OSMParser osm = new OSMParser();

        osm.parse(filePath);

    }
}