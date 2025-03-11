package com.mapofdenmark;

import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws IOException {
        IntHashMap<String> map = new IntHashMap<>(16);
        map.put(73283278, "lol");


        for (int i = 0; i < 20; i++) {
            map.put(i, "test");
        }

    }
}