package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.Parsing.Node;
import com.mapofdenmark.Model.Parsing.StringDictionary;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Address extends Node implements Comparable<Address>, Serializable {
    @Serial
    private static final long serialVersionUID = 1864786018211958564L;
    private byte[] city;
    private byte[] street;
    private byte[] houseNumber;
    private byte[] postalCode;

    public Address(Node n) {
        super(n.getID(), n.x, n.y);
    }

    public Address(float lon, float lat) {
        super(lon, lat);
    }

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
        return capitalize(StringDictionary.getString(street)) + " " + StringDictionary.getString(houseNumber) + ", " + capitalize(StringDictionary.getString(city)) + " " + capitalize(StringDictionary.getString(postalCode));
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
        return Arrays.equals(city, address.city) &&
                Arrays.equals(street, address.street) &&
                Arrays.equals(houseNumber, address.houseNumber) &&
                Arrays.equals(postalCode, address.postalCode);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(city);
        result = 31 * result + Arrays.hashCode(street);
        result = 31 * result + Arrays.hashCode(houseNumber);
        result = 31 * result + Arrays.hashCode(postalCode);
        return result;
    }



    @Override
    public int compareTo(Address o) {
        return this.toString().compareTo(o.toString());
    }

    @Override
    public void purgeReferences(List<Address> addreses) {
        addreses.add(this);
        super.purgeReferences(addreses);
    }

    private String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);

    }
}