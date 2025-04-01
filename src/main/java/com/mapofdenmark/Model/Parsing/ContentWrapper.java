package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.util.ArrayList;
import java.util.EnumMap;

public class ContentWrapper {

    public static EnumMap<ElementTypes, KDTree<Way>> enumMap;
    public static Bound bound;
    public static ArrayList<Address> addresses;

    public ContentWrapper(EnumMap<ElementTypes, KDTree<Way>> enumMap, Bound bound, ArrayList<Address> addresses) {
        this.enumMap = enumMap;
        this.bound = bound;
        this.addresses = addresses;
    }

    public EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public Bound getBound() {
        return bound;
    }

    public ArrayList<Address> getAddresses() {
        return addresses;
    }
}
