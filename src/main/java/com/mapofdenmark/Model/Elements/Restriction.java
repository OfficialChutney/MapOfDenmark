package com.mapofdenmark.Model.Elements;

import java.util.HashSet;
import java.util.Set;

public class Restriction {

    private final RestrictionTypes TYPE;
    private final Way FROM;
    private final Way TO;
    private final Set<String> EXCEPT;
    private final long RELATION_ID;


    public Restriction (long RELATION_ID, String type, Way from, Way to, String[] except) {
        this.TYPE = stringToRestriction(type);
        this.FROM = from;
        this.TO = to;
        if(except != null) {
            this.EXCEPT = Set.of(except);
        } else {
            this.EXCEPT = null;
        }
        this.RELATION_ID = RELATION_ID;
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

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("RESTRICTION:").append("\n");
        builder.append("From Way ID: ").append(FROM.getId()).append("\n");
        builder.append("To Way ID: ").append(TO.getId()).append("\n");
        builder.append("Relation of restriction ID: ").append(RELATION_ID).append("\n");
        builder.append("Exception: ");
        if(EXCEPT == null) {
            builder.append("None");
        } else {
            for (String vehicle : EXCEPT) {
                builder.append(vehicle).append(", ");
            }
        }

        return builder.toString();
    }
}