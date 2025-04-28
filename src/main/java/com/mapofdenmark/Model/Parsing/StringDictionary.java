package com.mapofdenmark.Model.Parsing;

import it.unimi.dsi.fastutil.bytes.Byte2CharArrayMap;
import it.unimi.dsi.fastutil.bytes.Byte2CharMap;
import it.unimi.dsi.fastutil.bytes.Byte2CharOpenHashMap;
import it.unimi.dsi.fastutil.chars.Char2ByteMap;
import it.unimi.dsi.fastutil.chars.Char2ByteOpenHashMap;

import java.io.Serializable;
import java.util.*;

public class StringDictionary {
    private static Char2ByteMap alphabet = new Char2ByteOpenHashMap();
    private static Byte2CharMap reverseAlphabet = new Byte2CharOpenHashMap();

    private static byte value = 1;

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


    public static String getString(byte[] bytes) {

        if (bytes == null) return null;

        char[] charArray = new char[bytes.length];

        for (int i = 0; i < bytes.length; i++) {
            charArray[i] = reverseAlphabet.get(bytes[i]);
        }

        return new String(charArray);
    }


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

    public static List<byte[]> split(String query) {
        return split(getByteChar(query));
    }

    public static int alphabetSize() {
        return alphabet.size();
    }

    public static Char2ByteMap getAlphabet() {
        return alphabet;
    }

    public static Byte2CharMap getReverseAlphabet() {
        return reverseAlphabet;
    }

    public static void setAlphabet(Char2ByteMap alphabet) {
        StringDictionary.alphabet = alphabet;
    }
    public static void setReverseAlphabet(Byte2CharMap reverseAlphabet) {
        StringDictionary.reverseAlphabet = reverseAlphabet;
    }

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
