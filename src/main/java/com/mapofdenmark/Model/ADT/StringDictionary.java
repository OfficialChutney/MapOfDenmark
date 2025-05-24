package com.mapofdenmark.Model.ADT;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.searchEngine.ByteArrayStrategy;
import it.unimi.dsi.fastutil.bytes.Byte2CharMap;
import it.unimi.dsi.fastutil.bytes.Byte2CharOpenHashMap;
import it.unimi.dsi.fastutil.chars.Char2ByteMap;
import it.unimi.dsi.fastutil.chars.Char2ByteOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;

import java.util.*;

/**
 * Provides a simple way to map characters to compact byte codes and back again.
 * Also offers basic tokenizing and capitalization utilities.
 * <p>
 * Keeps a shared alphabet-to-byte and byte-to-alphabet mapping that grows
 * automatically when you encounter new characters.
 * </p>
 */
public class StringDictionary {
    private static Char2ByteMap alphabet = new Char2ByteOpenHashMap();
    private static Byte2CharMap reverseAlphabet = new Byte2CharOpenHashMap();
    private static Object2ObjectOpenCustomHashMap<byte[], byte[]> pool = new Object2ObjectOpenCustomHashMap<>(new ByteArrayStrategy());

    private static byte value = 1;

    /**
     * Encodes each character in the input string into a byte code.
     * <p>
     * New characters are added to the shared mapping in lowercase form
     * if they are alphabetic. Returns an array of bytes matching each char.
     * </p>
     *
     * @param string the text to turn into byte codes
     * @return a byte array where each element is the code for the corresponding character
     *
     * Worst-case runtime: O(N^2), this runtime only occurs if javas build in Hash function collides on every element.
     * Average runtime: O(N)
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

        byte[] finalByteArray = byteArray;
        byteArray = pool.computeIfAbsent(byteArray, key -> finalByteArray);

        return byteArray;
    }

    /**
     * Turns an array of byte codes back into a string based on the current mapping.
     *
     * @param bytes the byte codes to decode
     * @return the decoded string, or null if the input array is null
     *
     * Worst-case runtime: O(N)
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
     * Splits a byte-encoded message into tokens (words) by whitespace.
     *
     * @param bytes the encoded text as a byte array
     * @return a list of byte-array snippets, each representing a word
     *
     * // Worst-case runtime: O(N)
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
     * Splits the given string into words by whitespace, returning byte codes.
     * <p>
     * This is a convenience method that encodes the string first.
     * </p>
     *
     * @param query the text to split
     * @return a list of byte-array tokens for each word in the text
     *
     * // Worst-case runtime: O(N)
     */
    public static List<byte[]> split(String query) {
        return split(getByteChar(query));
    }

    /**
     * @return how many unique characters are currently in the alphabet mapping
     */
    public static int alphabetSize() {
        return alphabet.size();
    }

    /**
     * Gives direct access to the map from characters to byte codes.
     *
     * @return the current character-to-byte map
     */
    public static Char2ByteMap getAlphabet() {
        return alphabet;
    }

    /**
     * Gives direct access to the map from byte codes to characters.
     *
     * @return the current byte-to-character map
     */
    public static Byte2CharMap getReverseAlphabet() {
        return reverseAlphabet;
    }

    /**
     * Replaces the character-to-byte map, for instance after loading state.
     *
     * @param alphabet the map to use from now on
     */
    public static void setAlphabet(Char2ByteMap alphabet) {
        StringDictionary.alphabet = alphabet;
    }

    /**
     * Replaces the byte-to-character map, for instance after loading state.
     *
     * @param reverseAlphabet the map to use from now on
     */
    public static void setReverseAlphabet(Byte2CharMap reverseAlphabet) {
        StringDictionary.reverseAlphabet = reverseAlphabet;
    }

    public static Object2ObjectOpenCustomHashMap<byte[], byte[]> getPool() {
        return pool;
    }

    public static void setPool(Object2ObjectOpenCustomHashMap<byte[], byte[]> pool) {
        StringDictionary.pool = pool;
    }

    /**
     * Capitalizes the first letter of each word. Words break on spaces, commas, or periods.
     * Non-letter characters are left as is.
     *
     * @param str the string to transform
     * @return a new string with each word's first letter in uppercase, or null if input was null
     *
     * Worst-case runtime: O(N)
     */
    public static String capitalize(String str) {
        if (str == null) {
            return null;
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
