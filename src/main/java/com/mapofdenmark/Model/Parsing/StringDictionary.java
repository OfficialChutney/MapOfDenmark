package com.mapofdenmark.Model.Parsing;

import it.unimi.dsi.fastutil.bytes.Byte2CharArrayMap;
import it.unimi.dsi.fastutil.bytes.Byte2CharMap;
import it.unimi.dsi.fastutil.bytes.Byte2CharOpenHashMap;
import it.unimi.dsi.fastutil.chars.Char2ByteMap;
import it.unimi.dsi.fastutil.chars.Char2ByteOpenHashMap;

import java.io.Serializable;
import java.util.*;

/**
 * Utility class for bidirectional mapping between characters and compact byte codes,
 * and for tokenizing and processing textual strings using the mapping.
 * <p>
 * Maintains a global alphabet-to-byte and byte-to-alphabet mapping that grows
 * dynamically as new characters are encountered.
 * </p>
 */
public class StringDictionary {
    private static Char2ByteMap alphabet = new Char2ByteOpenHashMap();
    private static Byte2CharMap reverseAlphabet = new Byte2CharOpenHashMap();

    private static byte value = 1;

    /**
     * Converts a string into an array of byte codes, adding unseen characters
     * to the global mapping.
     *
     * @param string the input string to encode
     * @return array of byte codes corresponding to each character in the string
     */
    public static byte[] getByteChar(String string) {
        char[] charArray = string.toCharArray();
        byte[] byteArray = new byte[charArray.length];

        for (int i = 0; i < charArray.length; i++) {
            char ch = charArray[i];

            if (Character.isAlphabetic(ch)) {
                ch = Character.toLowerCase(ch);
            }

            if (!alphabet.containsKey(ch)) {
                alphabet.put(ch, value);
                reverseAlphabet.put(value, ch);

                value++;
            }
            byteArray[i] = alphabet.get(ch);
        }
        return byteArray;
    }

    /**
     * Decodes an array of byte codes back into a string using the global mapping.
     *
     * @param bytes the array of byte codes to decode
     * @return the decoded string, or {@code null} if input is {@code null}
     */
    public static String getString(byte[] bytes) {

        if (bytes == null) return null;

        char[] charArray = new char[bytes.length];

        for (int i = 0; i < bytes.length; i++) {
            charArray[i] = reverseAlphabet.get(bytes[i]);
        }

        return new String(charArray);
    }

    /**
     * Splits a byte-encoded string into words by whitespace, returning each
     * segment as a byte array of codes.
     *
     * @param bytes byte array representing encoded text
     * @return list of byte-array tokens (words)
     */
    public static List<byte[]> split(byte[] bytes) {
        List<byte[]> parts = new ArrayList<>();
        int i = 0;

        while (i < bytes.length) {
            while (i < bytes.length && Character.isWhitespace(StringDictionary.reverseAlphabet.get(bytes[i]))) {
                i++;
            }

            int start = i;

            while (i < bytes.length && !Character.isWhitespace(StringDictionary.reverseAlphabet.get(bytes[i]))) {
                i++;
            }

            if (start < i) {
                byte[] word = Arrays.copyOfRange(bytes, start, i);
                parts.add(word);
            }
        }

        return parts;
    }

    /**
     * Splits a string into words by whitespace using the encoded byte form.
     *
     * @param query the input string to split
     * @return list of byte-array tokens representing each word
     */
    public static List<byte[]> split(String query) {
        return split(getByteChar(query));
    }

    /**
     * Returns the current size of the alphabet mapping.
     *
     * @return number of unique characters mapped
     */
    public static int alphabetSize() {
        return alphabet.size();
    }

    /**
     * Returns the mapping from characters to byte codes.
     *
     * @return the current alphabet-to-byte map
     */
    public static Char2ByteMap getAlphabet() {
        return alphabet;
    }

    /**
     * Returns the mapping from byte codes to characters.
     *
     * @return the current byte-to-alphabet map
     */
    public static Byte2CharMap getReverseAlphabet() {
        return reverseAlphabet;
    }

    /**
     * Restores the alphabet-to-byte mapping (e.g., after deserialization).
     *
     * @param alphabet the map to set
     */
    public static void setAlphabet(Char2ByteMap alphabet) {
        StringDictionary.alphabet = alphabet;
    }

    /**
     * Restores the byte-to-alphabet mapping (e.g., after deserialization).
     *
     * @param reverseAlphabet the map to set
     */
    public static void setReverseAlphabet(Byte2CharMap reverseAlphabet) {
        StringDictionary.reverseAlphabet = reverseAlphabet;
    }

    /**
     * Capitalizes the first letter of each word in the string, based on
     * spaces, commas, or periods. Non-letter characters remain unchanged.
     *
     * @param str the input string to capitalize
     * @return the capitalized string, or a default message if input is {@code null}
     */
    public static String capitalize(String str) {
        if (str == null) {
            return "No Road found.";
        }

        StringBuilder sb = new StringBuilder(str.length());
        boolean capitalizeNext = true;

        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);

            if (capitalizeNext && Character.isLetter(c)) {
                sb.append(Character.toUpperCase(c));
            } else {
                sb.append(c);
            }

            capitalizeNext = (c == ' ' || c == ',' || c == '.');
        }

        return sb.toString();
    }




}
