package com.mapofdenmark;

import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws IOException {
        IntHashMap<String> map = new IntHashMap<>(16);


        for (int i = 1; i <= 33; i++) {
            map.put(i, "test");
            System.out.println(i);
        }
        System.out.println(map.get(1));


        System.out.println("Size: "+map.size());

    }
}