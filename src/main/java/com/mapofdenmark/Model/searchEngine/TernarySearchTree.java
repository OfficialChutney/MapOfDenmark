package com.mapofdenmark.Model.searchEngine;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TernarySearchTree implements Serializable {
    @Serial
    private static final long serialVersionUID = -7391929236686747778L;

    private BaseTSTNode root;

    public void insert(String word) {
        if (word == null || word.isEmpty()) return;
        root = insert(root, word, 0);
    }

    private BaseTSTNode insert(BaseTSTNode node, String word, int index) {
        char ch = word.charAt(index);
        if (node == null) {
            node = new StandardTSTNode(ch);
        }

        if (ch < node.data) {
            node.left = insert(node.left, word, index);
        } else if (ch > node.data) {
            node.right = insert(node.right, word, index);
        } else {
            if (index + 1 < word.length()) {
                node.equal = insert(node.equal, word, index + 1);
            } else {
                if (!(node instanceof TerminalTSTNode)) {
                    node = replaceWithTerminal(node, word);
                } else {
                    ((TerminalTSTNode) node).token = word;
                }
            }
        }
        return node;
    }

    private BaseTSTNode replaceWithTerminal(BaseTSTNode node, String token) {
        TerminalTSTNode terminalNode = new TerminalTSTNode(node.data, token);
        terminalNode.left = node.left;
        terminalNode.equal = node.equal;
        terminalNode.right = node.right;
        return terminalNode;
    }

    public String get(String word) {
        BaseTSTNode node = searchNode(root, word, 0);
        if (node instanceof TerminalTSTNode) {
            return ((TerminalTSTNode) node).token;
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
            suggestions.add(((TerminalTSTNode) prefixNode).token);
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
            suggestions.add(((TerminalTSTNode) node).token);
            if (suggestions.size() >= limit) {
                prefix.deleteCharAt(prefix.length() - 1);
                return;
            }
        }
        collect(node.equal, prefix, suggestions, limit);
        prefix.deleteCharAt(prefix.length() - 1);
        collect(node.right, prefix, suggestions, limit);
    }
}