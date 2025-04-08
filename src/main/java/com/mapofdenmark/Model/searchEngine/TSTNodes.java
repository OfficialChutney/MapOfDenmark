package com.mapofdenmark.Model.searchEngine;


abstract class BaseTSTNode {
    char data;
    BaseTSTNode left, equal, right;

    BaseTSTNode(char data) {
        this.data = data;
    }
}

class StandardTSTNode extends BaseTSTNode {
    StandardTSTNode(char data) {
        super(data);
    }
}

class TerminalTSTNode extends BaseTSTNode {
    String token;

    TerminalTSTNode(char data, String token) {
        super(data);
        this.token = token;
    }
}
