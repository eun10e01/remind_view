package remindview.remindview_server.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Sha256ToHex { 
    public String encrypt(String text) {
        if (text == null || text.isBlank()) {
            throw new ServiceException("비밀번호는 비어 있을 수 없습니다.");
        }

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(text.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(md.digest());
        }
        catch (NoSuchAlgorithmException e) {
            throw new ServiceException("SHA-256 알고리즘을 사용할 수 없습니다.");
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        
        for (byte b : bytes) {
            builder.append(String.format("%02x", b));
        }
        
        return builder.toString();
    }
}