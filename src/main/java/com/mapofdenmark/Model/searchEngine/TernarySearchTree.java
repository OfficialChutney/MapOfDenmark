package com.mapofdenmark.Model.searchEngine;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

class TernarySearchTree {
    private BaseTSTNode root;


    public void insert(String word, Point2D.Float location) {
        if (word == null || word.isEmpty()) return;
        root = insert(root, word, 0, location);
    }


    private BaseTSTNode insert(BaseTSTNode node, String word, int index, Point2D.Float location) {
        char ch = word.charAt(index);
        if (node == null) {
            node = new StandardTSTNode(ch);
        }

        if (ch < node.data) {
            node.left = insert(node.left, word, index, location);
        } else if (ch > node.data) {
            node.right = insert(node.right, word, index, location);
        } else {
            if (index + 1 < word.length()) {
                node.equal = insert(node.equal, word, index + 1, location);
            } else {

                if (!(node instanceof TerminalTSTNode)) {
                    node = replaceWithTerminal(node, location);
                } else {
                    ((TerminalTSTNode) node).location = location;
                }
            }
        }
        return node;
    }

    private BaseTSTNode replaceWithTerminal(BaseTSTNode node, Point2D.Float location) {
        TerminalTSTNode terminalNode = new TerminalTSTNode(node.data, location);
        terminalNode.left = node.left;
        terminalNode.equal = node.equal;
        terminalNode.right = node.right;
        return terminalNode;
    }

    public Point2D.Float get(String word) {
        BaseTSTNode node = searchNode(root, word, 0);
        if (node != null && node instanceof TerminalTSTNode) {
            return ((TerminalTSTNode) node).location;
        }
        return null;
    }

    private BaseTSTNode searchNode(BaseTSTNode node, String word, int index) {
        if (node == null) return null;
        char ch = word.charAt(index);
        if (ch < node.data) {
            return searchNode(node.left, word, index);
        } else if (ch > node.data) {
            return searchNode(node.right, word, index);
        } else {
            if (index == word.length() - 1) {
                return node;
            }
            return searchNode(node.equal, word, index + 1);
        }
    }


    public List<String> autocomplete(String prefix, int limit) {
        List<String> suggestions = new ArrayList<>();
        if (prefix == null || prefix.isEmpty()) {
            return suggestions;
        }
        BaseTSTNode prefixNode = getPrefixNode(root, prefix, 0);
        if (prefixNode == null) {
            return suggestions;
        }
        if (prefixNode instanceof TerminalTSTNode) {
            suggestions.add(prefix);
            if (suggestions.size() >= limit) {
                return suggestions;
            }
        }
        collect(prefixNode.equal, new StringBuilder(prefix), suggestions, limit);
        return suggestions;
    }

    private BaseTSTNode getPrefixNode(BaseTSTNode node, String prefix, int index) {
        if (node == null) return null;
        char ch = prefix.charAt(index);
        if (ch < node.data) {
            return getPrefixNode(node.left, prefix, index);
        } else if (ch > node.data) {
            return getPrefixNode(node.right, prefix, index);
        } else {
            if (index == prefix.length() - 1) {
                return node;
            }
            return getPrefixNode(node.equal, prefix, index + 1);
        }
    }

    private void collect(BaseTSTNode node, StringBuilder prefix, List<String> suggestions, int limit) {
        if (node == null || suggestions.size() >= limit) return;
        collect(node.left, prefix, suggestions, limit);
        prefix.append(node.data);
        if (node instanceof TerminalTSTNode) {
            suggestions.add(prefix.toString());
            if (suggestions.size() >= limit) {
                prefix.deleteCharAt(prefix.length() - 1);
                return;
            }
        }
        collect(node.equal, prefix, suggestions, limit);

        prefix.deleteCharAt(prefix.length() - 1);

        collect(node.right, prefix, suggestions, limit);
        //hej
    }
}
