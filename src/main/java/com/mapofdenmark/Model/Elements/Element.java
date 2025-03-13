package com.mapofdenmark.Model.Elements;

import java.util.HashMap;
import java.util.Map;

public abstract class Element {
    private long id;
    private HashMap<String, String> tags;

    public Element(long id, HashMap<String, String> tags) {
        this.id = id;
        this.tags = tags;
    }


    public long getId() {
        return id;
    }


    public HashMap<String, String> getTags() {
        return tags;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("ID: ").append(getId()).append("\n");

        if(tags != null) {
            builder.append("**TAGS**").append("\n");
            ;
            for (Map.Entry<String, String> entry : tags.entrySet()) {
                builder.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
        }


            return builder.toString();
    }
}
