package com.mapofdenmark.Model.Elements;

import java.util.HashMap;

public abstract class Element {
    private int id;
    private int version;
    private HashMap<String, String> tags;

    public Element(int id, int version, HashMap<String, String> tags) {
        this.id = id;
        this.version = version;
        this.tags = tags;
    }


    public int getId() {
        return id;
    }

    public int getVersion() {
        return version;
    }

    public HashMap<String, String> getTags() {
        return tags;
    }
}
