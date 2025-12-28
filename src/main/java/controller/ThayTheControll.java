package controller;

public class ThayTheControll {

    // Phương thức mã hóa văn bản bằng bảng thay thế
    public static String encrypt(String text, String originalAlphabet, String substitutionAlphabet) {
        StringBuilder encryptedText = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int index = originalAlphabet.indexOf(Character.toUpperCase(c));

            if (index != -1) {
                char encryptedChar = substitutionAlphabet.charAt(index);
                if (Character.isLowerCase(c)) {
                    encryptedText.append(Character.toLowerCase(encryptedChar));
                } else {
                    encryptedText.append(encryptedChar);
                }
            } else {
                encryptedText.append(c); // Giữ nguyên các ký tự không phải chữ cái
            }
        }
        return encryptedText.toString();
    }

    // Phương thức giải mã văn bản bằng bảng thay thế
    public static String decrypt(String text, String originalAlphabet, String substitutionAlphabet) {
        StringBuilder decryptedText = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int index = substitutionAlphabet.indexOf(Character.toUpperCase(c));

            if (index != -1) {
                char decryptedChar = originalAlphabet.charAt(index);
                if (Character.isLowerCase(c)) {
                    decryptedText.append(Character.toLowerCase(decryptedChar));
                } else {
                    decryptedText.append(decryptedChar);
                }
            } else {
                decryptedText.append(c); // Giữ nguyên các ký tự không phải chữ cái
            }
        }
        return decryptedText.toString();
    }
}
