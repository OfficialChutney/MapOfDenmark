package com.mapofdenmark.elements;

import java.util.HashMap;

public class Way extends TaggedElement {
    HashMap<Integer, Node> nodes;
    HashMap<Integer, Relation> rels;
}
