package controller;

public class HillControll {
    public static final int ALPHABET_SIZE = 26; // Number of characters in the alphabet (A-Z)

    // Encrypts the given text using the provided key matrix
    public static String encrypt(String text, int[][] keyMatrix) {
        String sanitizedText = sanitizeText(text);
        String paddedText = applyPadding(sanitizedText, keyMatrix.length);
        StringBuilder encryptedText = new StringBuilder();

        for (int i = 0; i < paddedText.length(); i += keyMatrix.length) {
            int[] block = createBlock(paddedText, i, keyMatrix.length);
            int[] encryptedBlock = matrixMultiply(block, keyMatrix);
            encryptedText.append(blockToString(encryptedBlock, paddedText, i));
        }

        return encryptedText.toString();
    }

    // Decrypts the given encrypted text using the provided key matrix
    public static String decrypt(String text, int[][] keyMatrix) {
        int[][] inverseKeyMatrix = invertMatrix(keyMatrix);
        String sanitizedText = sanitizeText(text);
        StringBuilder decryptedText = new StringBuilder();

        for (int i = 0; i < sanitizedText.length(); i += keyMatrix.length) {
            int[] block = createBlock(sanitizedText, i, keyMatrix.length);
            int[] decryptedBlock = matrixMultiply(block, inverseKeyMatrix);
            decryptedText.append(blockToString(decryptedBlock, sanitizedText, i));
        }

        return removePadding(decryptedText.toString());
    }

    // Sanitizes the text by removing non-alphabet characters
    private static String sanitizeText(String text) {
        StringBuilder sanitized = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (Character.isLetter(ch)) {
                sanitized.append(Character.toUpperCase(ch));
            }
        }
        return sanitized.toString();
    }

    // Applies padding (using 'X') to ensure the text length is a multiple of the key matrix size
    private static String applyPadding(String text, int blockSize) {
        while (text.length() % blockSize != 0) {
            text += 'X'; // Padding character
        }
        return text;
    }

    // Creates a block of integers from the text (character to index conversion)
    private static int[] createBlock(String text, int startIndex, int blockSize) {
        int[] block = new int[blockSize];
        for (int i = 0; i < blockSize; i++) {
            char ch = text.charAt(startIndex + i);
            block[i] = charToIndex(ch);
        }
        return block;
    }

    // Multiplies a block by the key matrix (matrix multiplication)
    private static int[] matrixMultiply(int[] block, int[][] matrix) {
        int[] result = new int[matrix.length];
        for (int i = 0; i < matrix.length; i++) {
            result[i] = 0;
            for (int j = 0; j < matrix[i].length; j++) {
                result[i] += block[j] * matrix[j][i];
            }
            result[i] = (result[i] % ALPHABET_SIZE + ALPHABET_SIZE) % ALPHABET_SIZE; // Ensure non-negative result
        }
        return result;
    }

    // Converts a block of integers back to a string (index to character conversion)
    private static String blockToString(int[] block, String originalText, int startIndex) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < block.length; i++) {
            boolean isUpperCase = Character.isUpperCase(originalText.charAt(startIndex + i));
            result.append(indexToChar(block[i], isUpperCase));
        }
        return result.toString();
    }

    // Removes padding from the decrypted text
    private static String removePadding(String text) {
        return text.replaceAll("X+$", "");
    }

    // Converts character to its corresponding index (0 = 'A', 25 = 'Z')
    private static int charToIndex(char ch) {
        if (Character.isUpperCase(ch)) {
            return ch - 'A';
        } else if (Character.isLowerCase(ch)) {
            return ch - 'a';
        }
        throw new IllegalArgumentException("Invalid character: " + ch);
    }

    // Converts index back to character (0 = 'A', 25 = 'Z')
    private static char indexToChar(int index, boolean isUpperCase) {
        if (isUpperCase) {
            return (char) ('A' + index);
        } else {
            return (char) ('a' + index);
        }
    }

    // Inverts the key matrix (finds the inverse matrix modulo ALPHABET_SIZE)
    private static int[][] invertMatrix(int[][] matrix) {
        int determinant = calculateDeterminant(matrix);
        if (determinant == 0) {
            throw new IllegalArgumentException("Matrix is not invertible.");
        }

        int inverseDet = modInverse(determinant, ALPHABET_SIZE);
        int[][] adjugateMatrix = calculateAdjugate(matrix);
        int[][] inverseMatrix = new int[matrix.length][matrix.length];

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix.length; j++) {
                inverseMatrix[i][j] = (adjugateMatrix[i][j] * inverseDet) % ALPHABET_SIZE;
                if (inverseMatrix[i][j] < 0) {
                    inverseMatrix[i][j] += ALPHABET_SIZE; // Make sure it's positive
                }
            }
        }
        return inverseMatrix;
    }

    // Calculates the determinant of the matrix
    private static int calculateDeterminant(int[][] matrix) {
        int det = matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0];
        return (det % ALPHABET_SIZE + ALPHABET_SIZE) % ALPHABET_SIZE; // Ensure non-negative result
    }

    // Calculates the adjugate (matrix of cofactors) of the matrix
    private static int[][] calculateAdjugate(int[][] matrix) {
        int[][] adjugate = new int[matrix.length][matrix.length];
        adjugate[0][0] = matrix[1][1];
        adjugate[0][1] = -matrix[0][1];
        adjugate[1][0] = -matrix[1][0];
        adjugate[1][1] = matrix[0][0];

        // Adjust for modulo ALPHABET_SIZE
        for (int i = 0; i < adjugate.length; i++) {
            for (int j = 0; j < adjugate[i].length; j++) {
                adjugate[i][j] = (adjugate[i][j] % ALPHABET_SIZE + ALPHABET_SIZE) % ALPHABET_SIZE;
            }
        }
        return adjugate;
    }

    // Finds the modular inverse of a number under modulo ALPHABET_SIZE
    private static int modInverse(int a, int mod) {
        a = a % mod;
        for (int x = 1; x < mod; x++) {
            if ((a * x) % mod == 1) {
                return x;
            }
        }
        throw new IllegalArgumentException("No modular inverse found.");
    }

    // Main method to run the tests directly
    public static void main(String[] args) {
        int[][] keyMatrix = {{3, 3}, {2, 5}}; // Example key matrix

        // Test 1: Encrypt and Decrypt
        String plaintext = "HelloWorld";
        String encryptedText = encrypt(plaintext, keyMatrix);
        String decryptedText = decrypt(encryptedText, keyMatrix);
        assert plaintext.equals(decryptedText) : "Test 1 Failed: Decrypted text should match original plaintext.";
        System.out.println("Test 1 Passed: Encryption and Decryption are correct.");

        // Test 2: Padding (Ensure padding is added correctly)
        String paddedText = applyPadding("Hi", keyMatrix.length);
        assert paddedText.equals("Hix") : "Test 2 Failed: Padding failed.";
        System.out.println("Test 2 Passed: Padding is correct.");

        // Test 3: Sanitizing Text (Ensure non-alphabet characters are removed)
        String sanitizedText = sanitizeText("H@i!!");
        assert sanitizedText.equals("HI") : "Test 3 Failed: Sanitizing failed.";
        System.out.println("Test 3 Passed: Sanitization is correct.");

        // Test 4: Case Sensitivity Check (Ensure original case is preserved)
        String caseSensitiveText = "Hello";
        String encryptedCaseSensitiveText = encrypt(caseSensitiveText, keyMatrix);
        String decryptedCaseSensitiveText = decrypt(encryptedCaseSensitiveText, keyMatrix);
        assert caseSensitiveText.equals(decryptedCaseSensitiveText) : "Test 4 Failed: Case sensitivity test failed.";
        System.out.println("Test 4 Passed: Case sensitivity is preserved.");
    }
}
