package com.mapofdenmark.Model.searchEngine;

import java.util.Arrays;

public class LevenshteinDistance {

    public static int Levenshtein(String input, String target) {
        int n = input.length();
        int m = target.length();

        int[] previousRow = new int[n + 1];
        int[] currentRow = new int[n + 1];

        for(int i = 0; i <= n; i++){
            previousRow[i] = i;
        }

        for(int j = 0; j <= m; j++){
            currentRow[0] = j;

            for(int i = 1; i <= n; i++){
                if(input.charAt(i - 1) == target.charAt(j - 1)){
                    currentRow[i] = previousRow[i - 1];
                } else {
                    currentRow[j] = 1 + Math.min(currentRow[j - 1], Math.min(previousRow[j], previousRow[j - 1]));
                }
            }

            previousRow = Arrays.copyOf(currentRow, currentRow.length);
        }

        return currentRow[n];
    }
}
