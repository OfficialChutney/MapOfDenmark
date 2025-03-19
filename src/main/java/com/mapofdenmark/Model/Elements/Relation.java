package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.ADT.IntHashMap;

import java.util.ArrayList;
import java.util.HashMap;

public class Relation extends Element {
    private ArrayList<Member> members;


    public Relation(long id, HashMap<String, String> tags, ArrayList<Member> members) {
        super(id, tags);
        this.members = members;
    }

    public ArrayList<Member> getMembers() {
        return members;
    }
}
