import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.util.Base64;

public class App {

    // ─── DES ─────────────────────────────────────────────────────────────────

    static class DESCipher {
        private final SecretKey key;
        private final IvParameterSpec iv;

        DESCipher() throws Exception {
            KeyGenerator kg = KeyGenerator.getInstance("DES");
            kg.init(56);
            key = kg.generateKey();
            iv = new IvParameterSpec(new byte[8]);
        }

        String encrypt(String plaintext) throws Exception {
            Cipher c = Cipher.getInstance("DES/CBC/PKCS5Padding");
            c.init(Cipher.ENCRYPT_MODE, key, iv);
            return Base64.getEncoder().encodeToString(c.doFinal(plaintext.getBytes("UTF-8")));
        }

        String decrypt(String ciphertext) throws Exception {
            Cipher c = Cipher.getInstance("DES/CBC/PKCS5Padding");
            c.init(Cipher.DECRYPT_MODE, key, iv);
            return new String(c.doFinal(Base64.getDecoder().decode(ciphertext)), "UTF-8");
        }
    }

    // ─── AES ─────────────────────────────────────────────────────────────────

    static class AESCipher {
        private final SecretKey key;
        private final IvParameterSpec iv;

        AESCipher() throws Exception {
            KeyGenerator kg = KeyGenerator.getInstance("AES");
            kg.init(128);
            key = kg.generateKey();
            iv = new IvParameterSpec(new byte[16]);
        }

        String encrypt(String plaintext) throws Exception {
            Cipher c = Cipher.getInstance("AES/CBC/PKCS5Padding");
            c.init(Cipher.ENCRYPT_MODE, key, iv);
            return Base64.getEncoder().encodeToString(c.doFinal(plaintext.getBytes("UTF-8")));
        }

        String decrypt(String ciphertext) throws Exception {
            Cipher c = Cipher.getInstance("AES/CBC/PKCS5Padding");
            c.init(Cipher.DECRYPT_MODE, key, iv);
            return new String(c.doFinal(Base64.getDecoder().decode(ciphertext)), "UTF-8");
        }
    }

    // ─── RSA ─────────────────────────────────────────────────────────────────

    static class RSACipher {
        private final KeyPair keyPair;

        RSACipher() throws Exception {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            keyPair = kpg.generateKeyPair();
        }

        String encrypt(String plaintext) throws Exception {
            Cipher c = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            c.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
            return Base64.getEncoder().encodeToString(c.doFinal(plaintext.getBytes("UTF-8")));
        }

        String decrypt(String ciphertext) throws Exception {
            Cipher c = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            c.init(Cipher.DECRYPT_MODE, keyPair.getPrivate());
            return new String(c.doFinal(Base64.getDecoder().decode(ciphertext)), "UTF-8");
        }
    }

    // ─── Monoalphabetic Substitution Cipher ──────────────────────────────────

    static class MonoalphabeticCipher {
        private final char[] key;

        MonoalphabeticCipher(String key) {
            this.key = key.toLowerCase().toCharArray();
        }

        String encrypt(String plaintext) {
            StringBuilder sb = new StringBuilder();
            for (char c : plaintext.toCharArray()) {
                if (Character.isLetter(c)) {
                    boolean upper = Character.isUpperCase(c);
                    char enc = key[Character.toLowerCase(c) - 'a'];
                    sb.append(upper ? Character.toUpperCase(enc) : enc);
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        String decrypt(String ciphertext) {
            char[] reverseKey = new char[26];
            for (int i = 0; i < 26; i++) reverseKey[key[i] - 'a'] = (char) ('a' + i);
            StringBuilder sb = new StringBuilder();
            for (char c : ciphertext.toCharArray()) {
                if (Character.isLetter(c)) {
                    boolean upper = Character.isUpperCase(c);
                    char dec = reverseKey[Character.toLowerCase(c) - 'a'];
                    sb.append(upper ? Character.toUpperCase(dec) : dec);
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }
    }

    // ─── Playfair Cipher ─────────────────────────────────────────────────────

    static class PlayfairCipher {
        private final char[][] grid = new char[5][5];
        private final int[] row = new int[26], col = new int[26];

        PlayfairCipher(String keyword) {
            boolean[] used = new boolean[26];
            int pos = 0;
            String chars = keyword.toLowerCase().replaceAll("[^a-z]", "") + "abcdefghiklmnopqrstuvwxyz";
            for (char c : chars.toCharArray()) {
                if (c == 'j') c = 'i';
                if (!used[c - 'a']) {
                    used[c - 'a'] = true;
                    grid[pos / 5][pos % 5] = c;
                    row[c - 'a'] = pos / 5;
                    col[c - 'a'] = pos % 5;
                    pos++;
                }
            }
        }

        private String prepareText(String text) {
            String cleaned = text.toLowerCase().replaceAll("[^a-z]", "").replace('j', 'i');
            StringBuilder sb = new StringBuilder();
            int i = 0;
            while (i < cleaned.length()) {
                sb.append(cleaned.charAt(i));
                if (i + 1 < cleaned.length()) {
                    if (cleaned.charAt(i) == cleaned.charAt(i + 1)) sb.append('x');
                    else { sb.append(cleaned.charAt(i + 1)); i++; }
                } else {
                    sb.append('x');
                }
                i++;
            }
            return sb.toString();
        }

        private String processDigraphs(String text, int shift) {
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < text.length(); i += 2) {
                char a = text.charAt(i), b = text.charAt(i + 1);
                int ra = row[a - 'a'], ca = col[a - 'a'];
                int rb = row[b - 'a'], cb = col[b - 'a'];
                if (ra == rb) {
                    result.append(grid[ra][(ca + shift + 5) % 5]);
                    result.append(grid[rb][(cb + shift + 5) % 5]);
                } else if (ca == cb) {
                    result.append(grid[(ra + shift + 5) % 5][ca]);
                    result.append(grid[(rb + shift + 5) % 5][cb]);
                } else {
                    result.append(grid[ra][cb]);
                    result.append(grid[rb][ca]);
                }
            }
            return result.toString();
        }

        String encrypt(String plaintext) { return processDigraphs(prepareText(plaintext), 1); }
        String decrypt(String ciphertext) {
            return processDigraphs(ciphertext.toLowerCase().replaceAll("[^a-z]", "").replace('j', 'i'), -1);
        }
    }

    // ─── SHA-1 ────────────────────────────────────────────────────────────────

    static class SHA1Hash {
        String hash(String input) throws Exception {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        }
        boolean verify(String input, String expected) throws Exception {
            return hash(input).equalsIgnoreCase(expected);
        }
    }

    // ─── MD5 ─────────────────────────────────────────────────────────────────

    static class MD5Hash {
        String hash(String input) throws Exception {
            byte[] digest = MessageDigest.getInstance("MD5").digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        }
        boolean verify(String input, String expected) throws Exception {
            return hash(input).equalsIgnoreCase(expected);
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    static void header(String title) {
        System.out.println("\n\u001B[1m\u001B[36m══════════════════════════════════════\u001B[0m");
        System.out.println("\u001B[1m  " + title + "\u001B[0m");
        System.out.println("\u001B[1m\u001B[36m══════════════════════════════════════\u001B[0m");
    }

    static void show(String label, String value) {
        System.out.println("  \u001B[36m" + label + ":\u001B[0m " + value);
    }

    // ─── Main ─────────────────────────────────────────────────────────────────

    public static void main(String[] args) throws Exception {
        String message = "Hello Encryption World";

        header("Encryption & Decryption Demo");
        show("Original message", message);

        // ── DES ──────────────────────────────────────────────────────────────
        header("DES  (Data Encryption Standard)");
        DESCipher des = new DESCipher();
        String desEncrypted = des.encrypt(message);
        String desDecrypted = des.decrypt(desEncrypted);
        show("Encrypted", desEncrypted);
        show("Decrypted", "\u001B[32m" + desDecrypted + "\u001B[0m");

        // ── AES ──────────────────────────────────────────────────────────────
        header("AES  (Advanced Encryption Standard)");
        AESCipher aes = new AESCipher();
        String aesEncrypted = aes.encrypt(message);
        String aesDecrypted = aes.decrypt(aesEncrypted);
        show("Encrypted", aesEncrypted);
        show("Decrypted", "\u001B[32m" + aesDecrypted + "\u001B[0m");

        // ── RSA ──────────────────────────────────────────────────────────────
        header("RSA  (Asymmetric Encryption, 2048-bit)");
        RSACipher rsa = new RSACipher();
        String rsaEncrypted = rsa.encrypt(message);
        String rsaDecrypted = rsa.decrypt(rsaEncrypted);
        show("Encrypted", rsaEncrypted);
        show("Decrypted", "\u001B[32m" + rsaDecrypted + "\u001B[0m");

        // ── Monoalphabetic ───────────────────────────────────────────────────
        header("Monoalphabetic Substitution Cipher");
        String monoKey = "zyxwvutsrqponmlkjihgfedcba"; // reverse-alphabet key
        MonoalphabeticCipher mono = new MonoalphabeticCipher(monoKey);
        String monoEncrypted = mono.encrypt(message);
        String monoDecrypted = mono.decrypt(monoEncrypted);
        show("Key      ", monoKey);
        show("Encrypted", monoEncrypted);
        show("Decrypted", "\u001B[32m" + monoDecrypted + "\u001B[0m");

        // ── Playfair ─────────────────────────────────────────────────────────
        header("Playfair Cipher");
        PlayfairCipher playfair = new PlayfairCipher("MONARCHY");
        String pfEncrypted = playfair.encrypt(message);
        String pfDecrypted = playfair.decrypt(pfEncrypted);
        show("Keyword  ", "MONARCHY");
        show("Encrypted", pfEncrypted);
        show("Decrypted", "\u001B[32m" + pfDecrypted + "\u001B[0m");

        // ── SHA-1 ─────────────────────────────────────────────────────────────
        header("SHA-1  (one-way hash — no decryption)");
        SHA1Hash sha1 = new SHA1Hash();
        String sha1Hash = sha1.hash(message);
        show("Hash    ", sha1Hash);
        show("Verified", "\u001B[32m" + sha1.verify(message, sha1Hash) + "\u001B[0m");

        // ── MD5 ───────────────────────────────────────────────────────────────
        header("MD5  (one-way hash — no decryption)");
        MD5Hash md5 = new MD5Hash();
        String md5Hash = md5.hash(message);
        show("Hash    ", md5Hash);
        show("Verified", "\u001B[32m" + md5.verify(message, md5Hash) + "\u001B[0m");

        System.out.println();
    }
}
