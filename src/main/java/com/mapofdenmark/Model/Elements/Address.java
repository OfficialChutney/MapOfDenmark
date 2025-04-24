package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.Parsing.ProgressItem;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Address extends Point2D.Float implements Comparable<Address>, Serializable, ProgressItem {
    @Serial
    private static final long serialVersionUID = 1864786018211958564L;
    private String city;
    private String street;
    private String houseNumber;
    private String postalCode;

    public Address(){

    }

    public Address(String city, String street, String houseNumber, String postalCode , Point2D location) {
        this.city = city;
        this.street = street;
        this.houseNumber = houseNumber;
        super.setLocation(location);
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    @Override
    public String toString() {
        return street + " " + houseNumber + ", " + city + " " + postalCode;
    }

    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getPostalCode() {
        return postalCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address)) return false;
        Address address = (Address) o;
        return Objects.equals(city, address.city) &&
                Objects.equals(street, address.street) &&
                Objects.equals(houseNumber, address.houseNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(city, street, houseNumber);
    }

    @Override
    public int compareTo(Address o) {
        return this.toString().compareTo(o.toString());
    }

    @Override
    public String informationText() {
        return "Added address: " + this;
    }
}
