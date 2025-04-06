package com.mapofdenmark.Model.searchEngine;

import com.mapofdenmark.Model.Elements.Address;

import java.util.Comparator;

public class SearchComparator implements Comparator<Object> {



    @Override
    public int compare(Object o1, Object o2) {
        /*
        String o1String;
        String o2String;
        if(o1 instanceof Address a) {
            o1String = a.getAddress().toLowerCase();
        } else if(o1 instanceof String s) {
            o1String = s;
        } else {
            throw new RuntimeException("Error comparing");
        }

        if(o2 instanceof Address a) {
            o2String = a.getAddress().toLowerCase();
        } else if(o2 instanceof String s) {
            o2String = s;
        } else {
            throw new RuntimeException("Error comparing");
        }

        return o1String.compareTo(o2String);
        */
        return 0;



    }
}