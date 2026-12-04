package com.wordgames;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Helper class for Jumble.
 */
public class Jumble {
    /** 
     * Reads through jumble text file at specified difficulty and returns all valid lines.
     * 
     * @param difficulty easy: 0, medium: 1, hard: 2
     * @return list of all valid jumbles.
     */
    public static String[] generateJumble(int difficulty) {
        // Location of Jumble text file
        Path filePath = Paths.get(System.getProperty("user.dir"), "JumbleClues\\" + (difficulty == 0 ? "easy" : (difficulty == 1 ? "medium" : "hard")) + ".txt");

        List<String> lines = new ArrayList<>();

        // Read the file and filter lines based on difficulty
        try (BufferedReader br = Files.newBufferedReader(filePath)) {
            List<String> allLines = br.readAllLines();

            for (String line : allLines) {
                if (line == null) continue;

                String[] parts = line.split(":");
                if (parts.length != 2) continue;
                
                String answer = parts[1];
                if (answer.length() != difficulty + 3 || answer.matches(".*[^a-zA-Z].*")) continue;

                lines.add(parts[0] + ":" + answer.toLowerCase());
            }

            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return lines.toArray(new String[0]);
    }

    /** 
     * Finds random word of specified difficulty.
     * 
     * @param difficulty easy: 0, medium: 1, hard: 2
     * @return randomly chosen word.
     */
    public static String randomWord(int difficulty) {
        String[] wordList = WordLadder.getWordList(difficulty);

        return wordList[new Random().nextInt(wordList.length)];
    }

    /** 
     * Scrambles a specified word.
     * 
     * @param word word to scramble
     * @return scrambled word.
     */
    public static String scramble(String word) {
        List<Character> letters = new ArrayList<>();

        // Add each character of the word to the list
        for (char c : word.toCharArray())
            letters.add(c);
        
        Collections.shuffle(letters);
        StringBuilder scrambledWord = new StringBuilder();

        // Build the scrambled word from the shuffled list
        for (char c : letters)
            scrambledWord.append(c);
        
        return scrambledWord.toString();
    }

    /** 
     * Checks if two words can be scrambled to or from each other.
     * 
     * @param str1 first word
     * @param str2 fecond word
     * @return whether or not the words are anagrams.
     */
    public static boolean areAnagrams(String str1, String str2) {
        if (str1.length() != str2.length()) return false;

        // Convert to char arrays and sort
        char[] arr1 = str1.toCharArray(), arr2 = str2.toCharArray();
        Arrays.sort(arr1);
        Arrays.sort(arr2);

        // Compare sorted arrays
        return Arrays.equals(arr1, arr2);
    }
}