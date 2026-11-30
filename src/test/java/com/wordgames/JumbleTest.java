package com.wordgames;

import org.junit.jupiter.api.Test;

public class JumbleTest {
    @Test void testJumbleSelection() {
        for (int i = 0; i < 3; i++)
            Jumble.generateJumble(i);
    }

    @Test
    void testRandomWordSelection() {
        for (int i = 0; i < 3; i++)
            Jumble.randomWord(i);
    }
    
    @Test
    void testScrambling() {
        for (int i = 0; i < 3; i++)
            Jumble.scramble(Jumble.randomWord(i));
    }

    @Test
    void testAnagram() {
        for (int i = 0; i < 3; i++)
            Jumble.areAnagrams(Jumble.randomWord(i), Jumble.randomWord(i));
    }
}
