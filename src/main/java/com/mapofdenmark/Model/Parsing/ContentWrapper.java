package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.util.ArrayList;
import java.util.EnumMap;

public class ContentWrapper {

    private static EnumMap<ElementTypes, KDTree<Way>> enumMap;
    private static Bound bound;
    private static ArrayList<Address> addresses;
    private static EnumMap<ElementTypes, KDTree<Way>> boundaryMap;

    public static EnumMap<ElementTypes, KDTree<Way>> getEnumMap() {
        return enumMap;
    }

    public static Bound getBound() {
        return bound;
    }

    public static ArrayList<Address> getAddresses() {
        return addresses;
    }

    public static void setEnumMap(EnumMap<ElementTypes, KDTree<Way>> enumMap) {
        ContentWrapper.enumMap = enumMap;
    }

    public static void setBound(Bound bound) {
        ContentWrapper.bound = bound;
    }

    public static void setAddresses(ArrayList<Address> addresses) {
        ContentWrapper.addresses = addresses;
    }

    public static void setBoundaryMap(EnumMap<ElementTypes, KDTree<Way>> boundaryMap) {
        ContentWrapper.boundaryMap = boundaryMap;
    }

    public static EnumMap<ElementTypes, KDTree<Way>> getBoundaryMap() {
        return boundaryMap;
    }
}
