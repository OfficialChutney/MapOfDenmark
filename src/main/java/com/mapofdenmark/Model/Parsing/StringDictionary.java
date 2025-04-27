package com.mapofdenmark.Model.Parsing;

import it.unimi.dsi.fastutil.bytes.Byte2CharArrayMap;
import it.unimi.dsi.fastutil.bytes.Byte2CharMap;
import it.unimi.dsi.fastutil.bytes.Byte2CharOpenHashMap;
import it.unimi.dsi.fastutil.chars.Char2ByteOpenHashMap;

import java.util.*;

public class StringDictionary {
    private static final Char2ByteOpenHashMap alphabet = new Char2ByteOpenHashMap();
    private static final Byte2CharMap reverseAlphabet = new Byte2CharOpenHashMap();

    private static byte value = 1;

    public static byte[] getByteChar(String string) {
        char[] charArray = string.toCharArray();
        byte[] byteArray = new byte[charArray.length];

        for (int i = 0; i < charArray.length; i++) {
            char ch = charArray[i];

            if (!alphabet.containsKey(ch)) {
                if (Character.isAlphabetic(ch)) {
                    alphabet.put(Character.toLowerCase(ch), value);
                    alphabet.put(Character.toUpperCase(ch), value);
                    reverseAlphabet.put(value, Character.toLowerCase(ch));
                } else {
                    alphabet.put(ch, value);
                    reverseAlphabet.put(value, ch);
                }
                value++;
            }

            byteArray[i] = alphabet.get(ch);
        }

        return byteArray;
    }


    public static String getString(byte[] bytes) {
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

}
