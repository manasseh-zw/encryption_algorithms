import java.security.MessageDigest;

public class SHA1Hash {

    public String hash(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(input.getBytes("UTF-8"));
        return bytesToHex(digest);
    }

    public boolean verify(String input, String expectedHash) throws Exception {
        return hash(input).equalsIgnoreCase(expectedHash);
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
