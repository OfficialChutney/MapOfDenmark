package com.mapofdenmark.Model.searchEngine;

import java.awt.geom.Point2D;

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
    Point2D.Float location;

    TerminalTSTNode(char data, Point2D.Float location) {
        super(data);
        this.location = location;
    }
}
