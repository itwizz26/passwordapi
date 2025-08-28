package com.passwordapi;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for generating a dictionary file containing all permutations
 * of the word <code>"password"</code> where each character can be:
 * <ul>
 *   <li>Uppercase or lowercase</li>
 *   <li>Optionally replaced with a "leet" style substitution:
 *       <ul>
 *         <li>'a' → '@'</li>
 *         <li>'s' → '5'</li>
 *         <li>'o' → '0'</li>
 *       </ul>
 *   </li>
 * </ul>
 * <p>
 * This is primarily intended for use in brute-force style password testing
 * scenarios where a limited character set and pattern is known in advance.
 * </p>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * GenerateDictionary generator = new GenerateDictionary();
 * File dictFile = generator.generate();
 * System.out.println("Dictionary written to: " + dictFile.getAbsolutePath());
 * }</pre>
 *
 * @author itwizz
 * @version 1.0.0
 */
public class GenerateDictionary {

    /**
     * Generates the dictionary file named <code>dict.txt</code> in the current
     * working directory. The file will contain all possible permutations of
     * the base word with substitutions applied.
     *
     * @return a {@link File} reference pointing to the generated dictionary file
     * @throws IOException if an error occurs while writing to the file
     */
    public File generate() throws IOException {
        String base = "password";
        List<String> permutations = generatePasswordPermutations(base.toCharArray(), 0);

        File file = new File("dict.txt");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (String word : permutations) {
                writer.write(word);
                writer.newLine();
            }
        }

        return file;
    }

    /**
     * Recursively generates all permutations of a given character array by applying
     * allowed substitutions at each position. The substitutions include:
     * <ul>
     *   <li>Uppercase and lowercase versions of the current character</li>
     *   <li>Special replacements for certain characters ('a' → '@', 's' → '5', 'o' → '0')</li>
     * </ul>
     * <p>
     * Backtracking is used to restore the array to its previous state after
     * exploring each replacement path.
     * </p>
     *
     * @param chars the array of characters representing the current password state
     * @param index the index currently being processed
     * @return a list of all permutations generated from the provided characters
     */
    public List<String> generatePasswordPermutations(char[] chars, int index) {
        if (index == chars.length) return List.of(new String(chars));
        List<String> results = new ArrayList<>();
        char c = chars[index];

        for (char replacement : characterSubstitutions(c)) {
            chars[index] = replacement;
            results.addAll(generatePasswordPermutations(chars, index + 1));
        }

        // Perform backtracking
        chars[index] = c;
        return results;
    }

    /**
     * Returns the possible substitutions for a given character. This includes:
     * <ul>
     *   <li>The lowercase form of the character</li>
     *   <li>The uppercase form of the character</li>
     *   <li>If applicable, a "leet" style substitution ('a' → '@', 's' → '5', 'o' → '0')</li>
     * </ul>
     *
     * @param c the character to substitute
     * @return an array of characters representing the allowed substitutions
     */
    private char[] characterSubstitutions(char c) {
        switch (Character.toLowerCase(c)) {
            case 'a':
                return new char[]{'a', 'A', '@'};
            case 's':
                return new char[]{'s', 'S', '5'};
            case 'o':
                return new char[]{'o', 'O', '0'};
            default:
                return new char[]{Character.toLowerCase(c), Character.toUpperCase(c)};
        }
    }
}
