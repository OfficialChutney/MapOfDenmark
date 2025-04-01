package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.KDTree.KDItem;

import java.awt.geom.Point2D;

public class Address extends Point2D.Float implements Comparable<Address> {
    String street;
    String city;
    String houseNumber;
    int postcode;

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public int getPostcode() {
        return postcode;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
    }

    public void setPostcode(int postcode) {
        this.postcode = postcode;
    }

    public String getAddress() {
        return street + " " + houseNumber + " " + postcode + " " + city;
    }

    @Override
    public int compareTo(Address that) {
        //Street
        int streetComparison = this.street.compareToIgnoreCase(that.getStreet());
        if (streetComparison != 0) return streetComparison;

        //House number
//        int houseNumberComparison = Integer.compare(this.houseNumber, that.getHouseNumber());
//        if (houseNumberComparison != 0) return houseNumberComparison;

        //Postal code
        int postcodeComparison = Integer.compare(this.postcode, that.getPostcode());
        return postcodeComparison;
    }

    @Override
    public String toString() {
        return "Address{" +
                "y=" + y +
                ", x=" + x +
                ", postcode=" + postcode +
                ", houseNumber='" + houseNumber + '\'' +
                ", city='" + city + '\'' +
                ", street='" + street + '\'' +
                '}';
    }
}
