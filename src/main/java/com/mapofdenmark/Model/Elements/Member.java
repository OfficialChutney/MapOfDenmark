package com.mapofdenmark.Model.Elements;

public class Member {

    private String type;
    private String refId;
    private String role;

    public Member(String type, String refId, String role) {
        this.type = type;
        this.refId = refId;
        this.role = role;
    }

    public String getType() {
        return type;
    }

    public String getRefId() {
        return refId;
    }

    public String getRole() {
        return role;
    }
}
