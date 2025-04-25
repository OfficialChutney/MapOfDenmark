package com.mapofdenmark.Model.searchEngine;


import java.io.Serial;
import java.io.Serializable;

abstract class BaseTSTNode implements Serializable {
    @Serial
    private static final long serialVersionUID = 6200867277545796282L;

    char data;
    BaseTSTNode left, equal, right;

    BaseTSTNode(char data) {
        this.data = data;
    }
}

class StandardTSTNode extends BaseTSTNode implements Serializable {
    @Serial
    private static final long serialVersionUID = 1334015913462556765L;

    StandardTSTNode(char data) {
        super(data);
    }
}

class TerminalTSTNode extends BaseTSTNode implements Serializable {
    @Serial
    private static final long serialVersionUID = -4700305951971871200L;
    String token;

    TerminalTSTNode(char data, String token) {
        super(data);
        this.token = token;
    }
}
