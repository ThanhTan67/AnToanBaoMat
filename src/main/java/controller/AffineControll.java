package controller;

public class AffineControll {
    static int m = 26;

    public static int getIndexChar(char ch) {
        char base = Character.isUpperCase(ch) ? 'A' : 'a';
        return ch - base;
    }

    public static char getCharFromIndex(int index, boolean isUpperCase) {
        char base = isUpperCase ? 'A' : 'a';
        return (char) (index + base);
    }

    public static String encrypt(String plaintext, int a, int b) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < plaintext.length(); i++) {
            char ch = plaintext.charAt(i);
            if (Character.isLetter(ch)) {
                int indexChar = getIndexChar(ch);
                int encryptedIndex = (a * indexChar + b) % m;
                result.append(getCharFromIndex(encryptedIndex, Character.isUpperCase(ch)));
            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }

    public static int modInverse(int a, int m) {
        a = a % m;
        for (int x = 1; x < m; x++) {
            if ((a * x) % m == 1) {
                return x;
            }
        }
        return -1; // Không tồn tại nghịch đảo
    }

    public static String decrypt(String ciphertext, int a, int b) {
        StringBuilder result = new StringBuilder();
        int a_inv = modInverse(a, m);
        if (a_inv == -1) {
            throw new IllegalArgumentException("Hệ số a không có nghịch đảo trong mod 26!");
        }

        for (int i = 0; i < ciphertext.length(); i++) {
            char ch = ciphertext.charAt(i);
            if (Character.isLetter(ch)) {
                int indexChar = getIndexChar(ch);
                int decryptedIndex = (a_inv * (indexChar - b + m)) % m;
                result.append(getCharFromIndex(decryptedIndex, Character.isUpperCase(ch)));
            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }
}
