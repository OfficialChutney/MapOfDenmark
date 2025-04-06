package com.mapofdenmark.Model.Elements;

import java.awt.geom.Point2D;
import java.util.Objects;

public class Address {
    private String city;
    private String street;
    private String houseNumber;
    private Point2D location;

    public Address(){

    }

    public Address(String city, String street, String houseNumber, Point2D location) {
        this.city = city;
        this.street = street;
        this.houseNumber = houseNumber;
        this.location = location;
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
        return houseNumber + " " + street + ", " + city;
    }

    public Point2D getLocation() {
        return location;
    }


    public void setLocation(Point2D location) {
        this.location = location;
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
}
