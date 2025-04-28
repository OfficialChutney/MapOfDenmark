package com.mapofdenmark.Model.searchEngine;

import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteList;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * A Ternary Search Tree (TST) implementation for storing byte[] tokens.
 * Supports insertion, exact lookup, and prefix-based autocomplete.
 */
public class TernarySearchTree implements Serializable {
    @Serial
    private static final long serialVersionUID = -7391929236686747778L;

    private BaseTSTNode root;

    /**
     * Inserts a token (byte array) into the TST. Empty arrays are ignored.
     *
     * @param word the byte[] token to insert
     */
    public void insert(byte[] word) {
        if (word.length == 0) return;
        root = insert(root, word, 0);
    }

    private BaseTSTNode insert(BaseTSTNode node, byte[] word, int index) {
        byte ch = word[index];
        if (node == null) {
            node = new StandardTSTNode(ch);
        }

        if (ch < node.data) {
            node.left = insert(node.left, word, index);
        } else if (ch > node.data) {
            node.right = insert(node.right, word, index);
        } else {
            if (index + 1 < word.length) {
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

    private BaseTSTNode replaceWithTerminal(BaseTSTNode node, byte[] token) {
        TerminalTSTNode terminalNode = new TerminalTSTNode(node.data, token);
        terminalNode.left = node.left;
        terminalNode.equal = node.equal;
        terminalNode.right = node.right;
        return terminalNode;
    }

    /**
     * Retrieves the exact token matching the given String, or null if not found.
     *
     * @param word the String form of the token to search
     * @return the original byte[] token if present, otherwise null
     */
    public byte[] get(String word) {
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

    /**
     * Returns up to {@code limit} tokens that start with the given prefix.
     *
     * @param prefix byte[] prefix to autocomplete
     * @param limit  maximum number of completions to collect
     * @return list of matching byte[] tokens
     */
    public List<byte[]> autocomplete(byte[] prefix, int limit) {

        List<byte[]> suggestions = new ArrayList<>();
        if (prefix == null || prefix.length == 0) {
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
        collect(prefixNode.equal, new ByteArrayList(), suggestions, limit);
        return suggestions;
    }

    private BaseTSTNode getPrefixNode(BaseTSTNode node, byte[] prefix, int index) {
        if (node == null) return null;
        byte ch = prefix[index];
        if (ch < node.data) {
            return getPrefixNode(node.left, prefix, index);
        } else if (ch > node.data) {
            return getPrefixNode(node.right, prefix, index);
        } else {
            if (index == prefix.length - 1) {
                return node;
            }
            return getPrefixNode(node.equal, prefix, index + 1);
        }
    }

    private void collect(BaseTSTNode node, ByteList prefix, List<byte[]> suggestions, int limit) {
        if (node == null || suggestions.size() >= limit) return;
        collect(node.left, prefix, suggestions, limit);
        prefix.add(node.data);
        if (node instanceof TerminalTSTNode) {
            suggestions.add(((TerminalTSTNode) node).token);
            if (suggestions.size() >= limit) {
                prefix.removeLast();
                return;
            }
        }
        collect(node.equal, prefix, suggestions, limit);
        prefix.removeLast();
        collect(node.right, prefix, suggestions, limit);
    }
}