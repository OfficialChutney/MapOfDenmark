package com.mapofdenmark.Model.Elements;

public enum VehicleTypes {
    MOTORCAR("motorcar"),
    HEAVY_GOODS_VEHICLE("hgv"),
    CARAVAN("caravan"),
    BUS("bus"),
    AGRICULTURAL("agricultural"),
    MOTORCYCLE("motorcycle"),
    BICYCLE("bicycle"),
    HAZMAT("hazmat");

    final String stringValue;

    VehicleTypes(String stringValue) {
        this.stringValue = stringValue;
    }

}
