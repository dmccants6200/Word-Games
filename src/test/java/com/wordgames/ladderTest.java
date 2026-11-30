package com.wordgames;

import org.junit.jupiter.api.Test;

public class LadderTest {
    @Test
    void testWordListDiscovery() {
        for (int i = 0; i < 3; i++)
            WordLadder.getWordList(i);
    }

    @Test
    void testLadderGeneration() {
        for (int i = 0; i < 3; i++) {
            final long startTime = System.nanoTime();

            WordLadder.generateLadder(i);

            System.out.println((i == 0 ? "Easy" : (i == 1 ? "Medium" : "Hard")) + " word ladder generation time: " + (System.nanoTime() - startTime) / 1_000_000 + " ms");
        }
        
    }
    
    @Test
    void testWordPairing() {
        for (int i = 0; i < 3; i++) {
            final long startTime = System.nanoTime();

            WordLadder.getPairs(i);

            System.out.println((i == 0 ? "Easy" : (i == 1 ? "Medium" : "Hard")) + " word pair generation time: " + (System.nanoTime() - startTime) / 1_000_000 + " ms");
        }
    }
}
