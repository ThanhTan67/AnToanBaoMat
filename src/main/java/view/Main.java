package view;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import javax.swing.*;
import java.security.Security;

public class Main {
    public static void main(String[] args) {
        Security.addProvider(new BouncyCastleProvider());
        SwingUtilities.invokeLater(() -> {
            new TrangChu().setVisible(true);
        });
    }
}
