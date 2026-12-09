package com.demo.security;

import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

/**
 * 教學版 RSA 金鑰提供者。
 * 每次後端啟動會在記憶體產生新的 2048-bit RSA 金鑰，不把私鑰放進 Git。
 * 因此後端重啟後，舊 Token 會自然失效；正式環境應改讀取祕密管理服務中的固定金鑰。
 */
@Component
public class JwtKeyProvider {
    private final KeyPair keyPair;

    public JwtKeyProvider() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            this.keyPair = generator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("目前的 Java 環境不支援 RSA", e);
        }
    }

    // 功能：執行「privateKey」這個步驟並回傳處理結果。
    public PrivateKey privateKey() {
        return keyPair.getPrivate();
    }

    // 功能：執行「publicKey」這個步驟並回傳處理結果。
    public PublicKey publicKey() {
        return keyPair.getPublic();
    }

    /** 公鑰可公開，用於 Postman 或其他服務驗證 JWT 簽章。 */
    // 功能：執行「publicKeyPem」這個步驟並回傳處理結果。
    public String publicKeyPem() {
        String encoded = Base64.getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(publicKey().getEncoded());
        return "-----BEGIN PUBLIC KEY-----\n" + encoded + "\n-----END PUBLIC KEY-----";
    }
}
