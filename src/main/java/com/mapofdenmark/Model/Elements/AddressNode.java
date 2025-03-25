package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.Parsing.Node;

import java.util.HashMap;

public class AddressNode {
/*    String street;
    String city;
    String municipality;
    String place;
    int houseNumber;
    int postcode;
    String address;

    public AddressNode(Bound bound, long id, HashMap<String, String> tags, double lat, double lon, String street, String city, String municipality, String place, int houseNumber, int postcode) {
        super(bound,id, tags, lat, lon);
        this.street = street;
        this.city = city;
        this.municipality = municipality;
        this.place = place;
        this.houseNumber = houseNumber;
        this.postcode = postcode;
        this.address = street + " " + houseNumber + ", " + postcode + " " + city;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getMunicipality() {
        return municipality;
    }

    public String getPlace() {
        return place;
    }

    public int getHouseNumber() {
        return houseNumber;
    }

    public int getPostcode() {
        return postcode;
    }


    public String getAddress() {
        return address;
    }

    @Override
    public int compareTo(AddressNode that) {
        //Street
        int streetComparison = this.street.compareToIgnoreCase(that.getStreet());
        if (streetComparison != 0) return streetComparison;

        //House number
        int houseNumberComparison = Integer.compare(this.houseNumber, that.getHouseNumber());
        if (houseNumberComparison != 0) return houseNumberComparison;

        //Postal code
        int postcodeComparison = Integer.compare(this.postcode, that.getPostcode());
        return postcodeComparison;
    }*/
}
