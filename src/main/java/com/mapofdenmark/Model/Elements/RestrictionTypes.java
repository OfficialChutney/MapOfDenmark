package com.mapofdenmark.Model.Elements;

public enum RestrictionTypes {
    NO_RIGHT_TURN("no_right_turn"),
    NO_LEFT_TURN("no_left_turn"),
    NO_U_TURN("no_u_turn"),
    NO_STRAIGHT_ON("no_straight_on"),
    ONLY_RIGHT_TURN("only_right_turn"),
    ONLY_LEFT_TURN("only_left_turn"),
    ONLY_U_TURN("only_u_turn"),
    ONLY_STRAIGHT_ON("only_straight_on");

    final String stringValue;

    RestrictionTypes(String stringValue) {
        this.stringValue = stringValue;
    }
}
