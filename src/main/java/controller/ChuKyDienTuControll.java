package controller;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class ChuKyDienTuControll {
    private static KeyPairGenerator generator;
    private static KeyPair keypair;
    private static SecureRandom secureRandom;
    private static Signature signature;
    private static PublicKey publicKey;
    private static PrivateKey privateKey;

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(PublicKey publicKey) {
        this.publicKey = publicKey;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(PrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    public ChuKyDienTuControll(String alg, String algRandom, String prov) throws NoSuchAlgorithmException, NoSuchProviderException {
        generator = KeyPairGenerator.getInstance(alg, prov);
        secureRandom = SecureRandom.getInstance(algRandom, prov);
        generator.initialize(2048, secureRandom);  // Updated key size to 2048 bits
        keypair = generator.generateKeyPair();
        signature = Signature.getInstance("SHA256withDSA");  // Updated to SHA-256
        publicKey = keypair.getPublic();
        privateKey = keypair.getPrivate();
    }

    public void genKey() {
        if (keypair == null) return;
        publicKey = keypair.getPublic();
        privateKey = keypair.getPrivate();
        System.out.println("Pkeygen: " + publicKey);
        System.out.println("Prkeygen: " + privateKey);
    }

    public static String sign(String mes) throws InvalidKeyException, SignatureException {
        System.out.println("Pkey: " + publicKey.toString());
        System.out.println("Prkey: " + privateKey.toString());
        byte[] data = mes.getBytes();
        signature.initSign(privateKey);
        signature.update(data);
        byte[] sign = signature.sign();
        return Base64.getEncoder().encodeToString(sign);
    }

    public static String signFile(String src) throws InvalidKeyException, SignatureException, IOException {
        System.out.println("Pkey: " + publicKey);
        System.out.println("Prkey: " + privateKey);
        byte[] data = src.getBytes();
        signature.initSign(privateKey);
        BufferedInputStream bis = new BufferedInputStream(new FileInputStream(src));
        byte[] buff = new byte[1024];
        int read;
        while ((read = bis.read(buff)) != -1) {
            signature.update(buff, 0, read);
        }
        bis.close();
        byte[] sign = signature.sign();
        return Base64.getEncoder().encodeToString(sign);
    }

    public static boolean verify(String mes, String sign) throws InvalidKeyException, SignatureException {
        System.out.println("Pkey: " + publicKey);
        System.out.println("Prkey: " + privateKey);
        signature.initVerify(publicKey);
        byte[] data = mes.getBytes();
        byte[] signValue = Base64.getDecoder().decode(sign);
        signature.update(data);
        return signature.verify(signValue);
    }

    public static boolean verifyFile(String src, String sign) throws InvalidKeyException, SignatureException, IOException {
        System.out.println("Pkey: " + publicKey);
        System.out.println("Prkey: " + privateKey);
        signature.initVerify(publicKey);
        byte[] data = src.getBytes();
        byte[] signValue = Base64.getDecoder().decode(sign);
        BufferedInputStream bis = new BufferedInputStream(new FileInputStream(src));
        byte[] buff = new byte[1024];
        int read;
        while ((read = bis.read(buff)) != -1) {
            signature.update(buff, 0, read);
        }
        bis.close();
        return signature.verify(signValue);
    }


    public byte[] convertSignatureToBase64(String signatureText) {
        if (signatureText == null || signatureText.isEmpty()) {
            throw new IllegalArgumentException("Chuỗi chữ ký không được rỗng.");
        }
        try {
            // Giải mã chuỗi Base64
            return Base64.getDecoder().decode(signatureText);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Chuỗi chữ ký không hợp lệ hoặc không phải Base64.", e);
        }
    }

    public static void getPublicKeyFromString(String publicKeyText) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(publicKeyText);
        KeyFactory keyFactory = KeyFactory.getInstance("DSA", "SUN");
        publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(keyBytes));
        System.out.println("Public key: " + publicKey);
    }

    // Phương thức trả về public key dưới dạng Base64
    public String getPublicKeyString() {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    // Phương thức trả về private key dưới dạng Base64
    public String getPrivateKeyString() {
        return Base64.getEncoder().encodeToString(privateKey.getEncoded());
    }


}
