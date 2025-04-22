package com.mapofdenmark.Model.searchEngine;


import java.io.Serializable;

abstract class BaseTSTNode implements Serializable {
    char data;
    BaseTSTNode left, equal, right;

    BaseTSTNode(char data) {
        this.data = data;
    }
}

class StandardTSTNode extends BaseTSTNode implements Serializable {
    StandardTSTNode(char data) {
        super(data);
    }
}

class TerminalTSTNode extends BaseTSTNode implements Serializable {
    String token;

    TerminalTSTNode(char data, String token) {
        super(data);
        this.token = token;
    }
}
