package controller;

import java.util.ArrayList;
import java.util.List;

public class VigenereControll {
    static int m = 26;

    // Lấy chỉ số của ký tự (0-25)
    public static int getIndexChar(char ch) {
        char base = Character.isUpperCase(ch) ? 'A' : 'a';
        return ch - base;
    }

    // Lấy ký tự từ chỉ số (0-25)
    public static char getCharFromIndex(int index, boolean isUpperCase) {
        char base = isUpperCase ? 'A' : 'a';
        return (char) (index + base);
    }

    // Sinh danh sách chỉ số từ khóa
    public static List<Integer> genKey(String key) {
        List<Integer> keyIndex = new ArrayList<>();
        for (int i = 0; i < key.length(); i++) {
            keyIndex.add(getIndexChar(key.charAt(i)));
        }
        return keyIndex;
    }

    // Hàm mã hóa
    public static String encrypt(String text, String key) {
        StringBuilder result = new StringBuilder();
        List<Integer> keysIndex = genKey(key);

        for (int i = 0, j = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (!Character.isLetter(c)) {
                result.append(c); // Không mã hóa ký tự đặc biệt
                continue;
            }

            boolean isUpperCase = Character.isUpperCase(c);
            int indexEncrypt = (getIndexChar(c) + keysIndex.get(j)) % m;

            result.append(getCharFromIndex(indexEncrypt, isUpperCase));

            j = (j + 1) % keysIndex.size();
        }

        return result.toString();
    }

    // Hàm giải mã
    public static String decrypt(String ciphertext, String key) {
        StringBuilder result = new StringBuilder();
        List<Integer> keysIndex = genKey(key);

        for (int i = 0, j = 0; i < ciphertext.length(); i++) {
            char c = ciphertext.charAt(i);

            if (!Character.isLetter(c)) {
                result.append(c); // Không giải mã ký tự đặc biệt
                continue;
            }

            boolean isUpperCase = Character.isUpperCase(c);
            int indexDecrypt = (getIndexChar(c) - keysIndex.get(j) + m) % m;

            result.append(getCharFromIndex(indexDecrypt, isUpperCase));

            j = (j + 1) % keysIndex.size();
        }

        return result.toString();
    }

    public static void main(String[] args) {
        String key = "CIPHER";
        String text = "thiscryptosystemisnotsecure";
        String encrypted = encrypt(text, key);
        System.out.println("Encrypted: " + encrypted);
        String decrypted = decrypt(encrypted, key);
        System.out.println("Decrypted: " + decrypted);
    }
}
