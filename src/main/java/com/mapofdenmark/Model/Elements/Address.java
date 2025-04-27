package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.Parsing.StringDictionary;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Objects;

public class Address extends Point2D.Float implements Comparable<Address>, Serializable {
    @Serial
    private static final long serialVersionUID = 1864786018211958564L;
    private byte[] city;
    private byte[] street;
    private byte[] houseNumber;
    private byte[] postalCode;

    public byte[] getCity() {
        return city;
    }

    public byte[] getStreet() {
        return street;
    }

    public byte[] getHouseNumber() {
        return houseNumber;
    }

    public byte[] getPostalCode() {
        return postalCode;
    }

    @Override
    public String toString() {
        return StringDictionary.getString(street) + " " + StringDictionary.getString(houseNumber) + ", " + StringDictionary.getString(city) + " " + StringDictionary.getString(postalCode);
    }

    public void setHouseNumber(String houseNumber) {
        this.houseNumber = StringDictionary.getByteChar(houseNumber);
    }

    public void setStreet(String street) {
        this.street = StringDictionary.getByteChar(street);
    }

    public void setCity(String city) {
        this.city = StringDictionary.getByteChar(city);
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = StringDictionary.getByteChar(postalCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address address)) return false;
        return city == address.city &&
                street == address.street &&
                houseNumber == address.houseNumber;
    }


    @Override
    public int compareTo(Address o) {
        return this.toString().compareTo(o.toString());
    }
}
