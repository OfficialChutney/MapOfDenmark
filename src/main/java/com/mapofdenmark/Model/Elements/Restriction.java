package com.mapofdenmark.Model.Elements;

import java.util.HashSet;
import java.util.Set;

public class Restriction {

    private final RestrictionTypes TYPE;
    private final Way FROM;
    private final Way TO;
    private final Set<String> EXCEPT;


    public Restriction (String type, Way from, Way to, String[] except) {
        this.TYPE = stringToRestriction(type);
        this.FROM = from;
        this.TO = to;
        this.EXCEPT = Set.of(except);
    }


    private RestrictionTypes stringToRestriction(String value) {

        for (RestrictionTypes res : RestrictionTypes.values()) {
            if(res.stringValue.equals(value)) {
                return res;
            }
        }

        throw new NoClassDefFoundError("No restriction with name "+ value + " was found.");
    }

    public RestrictionTypes getType() {
        return TYPE;
    }

    public Way from() {
        return FROM;
    }

    public Way to() {
        return TO;
    }

    public boolean isTypeExempt(RestrictionTypes type) {
        if(EXCEPT == null) {
            return false;
        }
        return EXCEPT.contains(type.stringValue);
    }
}