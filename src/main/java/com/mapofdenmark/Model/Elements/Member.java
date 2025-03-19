package com.mapofdenmark.Model.Elements;

public class Member {

    enum TYPE {
        NODE("node"),
        RELATION("relation"),
        WAY("way");

        final String stringValue;

        TYPE(String stringValue) {
            this.stringValue = stringValue;
        }

    }

    enum ROLE {
        OUTER("outer"),
        INNER("inner"),
        MAIN_STREAM("main_stream"),
        SIDE_STREAM("side_stream"),
        FROM("from"),
        VIA("via"),
        TO("to"),
        NONE(""),
        MOUTH("mouth"),
        SPRING("spring");

        final String stringValue;

        ROLE(String stringValue) {
            this.stringValue = stringValue;
        }
    }


    private TYPE type;
    private long refId;
    private ROLE role;

    public Member(String type, long refId, String role) {
        this.type = getType(type);
        this.refId = refId;
        this.role = getRole(role);
    }

    public TYPE getType() {
        return type;
    }

    public long getRefId() {
        return refId;
    }

    public ROLE getRole() {
        return role;
    }


    private TYPE getType(String stringValue) {
        for (TYPE type : TYPE.values()) {
            if(type.stringValue.equals(stringValue)) {
                return type;
            }
        }
        throw new NoClassDefFoundError("No type with name " + stringValue + " was found.");
    }
    private ROLE getRole(String stringValue) {
        for (ROLE role : ROLE.values()) {
            if(role.stringValue.equals(stringValue)) {
                return role;
            }
        }
        throw new NoClassDefFoundError("No type with name " + stringValue + " was found.");
    }

}
