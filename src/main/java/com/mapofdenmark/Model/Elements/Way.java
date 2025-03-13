package com.mapofdenmark.Model.Elements;

import java.util.HashMap;

public class Way extends TaggedElement {
    HashMap<Integer, Node> nodes;
    HashMap<Integer, Relation> rels;
}
