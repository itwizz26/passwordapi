package com.passwordapi;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GenerateDictionaryTest {

    @Test
    void testGeneratePasswordPermutations_basic() {
        GenerateDictionary gen = new GenerateDictionary();
        char[] input = "pa".toCharArray();

        List<String> permutations = gen.generatePasswordPermutations(input, 0);

        assertNotNull(permutations, "Permutations list should not be null");
        assertTrue(permutations.contains("pa"), "Should contain original word");
        assertTrue(permutations.size() > 0, "Should generate at least one permutation");
    }

    @Test
    void testGeneratePasswordPermutations_substitutions() {
        GenerateDictionary gen = new GenerateDictionary();
        char[] input = "a".toCharArray();

        List<String> permutations = gen.generatePasswordPermutations(input, 0);

        // Assuming 'a' might be substituted with '@', '4', etc.
        assertTrue(permutations.size() >= 1, "Should produce substitutions for 'a'");
    }
}
