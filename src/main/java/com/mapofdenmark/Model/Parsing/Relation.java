package com.mapofdenmark.Model.Parsing;

import java.util.ArrayList;
import java.util.Arrays;

public class Relation extends Way {
    private ArrayList<Way> inner;
    private ArrayList<Way> outer;

    public Relation(long id) {
        super(id);
        inner = new ArrayList<>();
        outer = new ArrayList<>();
    }

    public void addMember(Way way, String role) {
        if(role.equals("outer")) {
            outer.add(way);
        } else {
            inner.add(way);
        }
    }

    @Override
    public String toString() {
        return "Relation{" +
                "nodes=" + Arrays.toString(getNodes()) +
                 ", id=" + getId() +
                ", name='" + getName() + '\'' +
                "inner=" + inner +
                ", outer=" + outer +
                '}';
    }
}
