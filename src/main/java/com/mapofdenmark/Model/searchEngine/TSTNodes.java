package com.mapofdenmark.Model.searchEngine;


import java.io.Serial;
import java.io.Serializable;

/**
 * Abstract base node in a Ternary Search Tree.
 */
abstract class BaseTSTNode implements Serializable {
    @Serial
    private static final long serialVersionUID = 6200867277545796282L;

    /** the character stored at this node */
    byte data;
    BaseTSTNode left, equal, right;

    BaseTSTNode(byte data) {
        this.data = data;
    }
}

/**
 * Non-terminal node in a TST holding a single character.
 */
class StandardTSTNode extends BaseTSTNode implements Serializable {
    @Serial
    private static final long serialVersionUID = 1334015913462556765L;

    StandardTSTNode(byte data) {
        super(data);
    }
}

/**
 * Terminal node marking the end of a token, storing the full byte[] token.
 */
class TerminalTSTNode extends BaseTSTNode implements Serializable {
    @Serial
    private static final long serialVersionUID = -4700305951971871200L;

    /** the full token that ends at this node */
    byte[] token;

    TerminalTSTNode(byte data, byte[] token) {
        super(data);
        this.token = token;
    }
}
