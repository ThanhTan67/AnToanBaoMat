package controller;

public class DichChuyenControll {

    public DichChuyenControll() {
    }

    // Phương thức mã hóa văn bản
    public String encrypt(String text, int shift) {
        StringBuilder encryptedText = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (isVietnameseLetter(c)) {
                encryptedText.append(shiftVietnameseLetter(c, shift)); // Mã hóa ký tự tiếng Việt
            } else if (isEnglishLetter(c)) {
                encryptedText.append(shiftEnglishLetter(c, shift)); // Mã hóa ký tự tiếng Anh
            } else {
                encryptedText.append(c); // Ký tự không phải chữ cái giữ nguyên
            }
        }
        return encryptedText.toString();
    }

    // Phương thức giải mã văn bản
    public String decrypt(String text, int shift) {
        StringBuilder decryptedText = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (isVietnameseLetter(c)) {
                decryptedText.append(shiftVietnameseLetter(c, -shift)); // Giải mã ký tự tiếng Việt
            } else if (isEnglishLetter(c)) {
                decryptedText.append(shiftEnglishLetter(c, -shift)); // Giải mã ký tự tiếng Anh
            } else {
                decryptedText.append(c); // Ký tự không phải chữ cái giữ nguyên
            }
        }
        return decryptedText.toString();
    }

    // Phương thức kiểm tra ký tự tiếng Việt
    private boolean isVietnameseLetter(char c) {
        // Kiểm tra nếu ký tự có dấu
        String vietnameseLetters = "áàảãạăắằẳẵặâấầẩẫậéèẻẽẹêếềểễệíìỉĩịóòỏõọôốồổỗộơớờởỡợúùủũụưứừửữựýỳỷỹỵđĐ";
        return vietnameseLetters.indexOf(c) != -1;
    }

    // Phương thức kiểm tra ký tự tiếng Anh
    private boolean isEnglishLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    // Phương thức dịch chuyển ký tự tiếng Anh
    private char shiftEnglishLetter(char c, int shift) {
        char base = Character.isLowerCase(c) ? 'a' : 'A';
        return (char) ((c - base + shift + 26) % 26 + base);
    }

    // Phương thức dịch chuyển ký tự tiếng Việt
    private char shiftVietnameseLetter(char c, int shift) {
        // Tiến hành dịch chuyển theo bảng tiếng Việt, tương tự như bảng dịch chuyển cho tiếng Anh
        // Tuy nhiên, tiếng Việt có dấu và chúng ta dịch chuyển trong dãy các ký tự có dấu tương ứng
        String vietnameseLetters = "áàảãạăắằẳẵặâấầẩẫậéèẻẽẹêếềểễệíìỉĩịóòỏõọôốồổỗộơớờởỡợúùủũụưứừửữựýỳỷỹỵđĐ";
        int index = vietnameseLetters.indexOf(c);
        if (index != -1) {
            // Dịch chuyển ký tự trong nhóm tiếng Việt
            int newIndex = (index + shift + vietnameseLetters.length()) % vietnameseLetters.length();
            return vietnameseLetters.charAt(newIndex);
        }
        return c; // Nếu không phải ký tự tiếng Việt, trả về nguyên bản
    }
}
