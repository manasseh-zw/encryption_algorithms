public class App {

    static final String RESET  = "\u001B[0m";
    static final String BOLD   = "\u001B[1m";
    static final String CYAN   = "\u001B[36m";
    static final String GREEN  = "\u001B[32m";
    static final String YELLOW = "\u001B[33m";

    public static void main(String[] args) throws Exception {
        String message = "Hello Encryption World";
        printHeader("Encryption & Decryption Demo");
        System.out.println(YELLOW + "Original message: " + RESET + message + "\n");

        demoDES(message);
        demoAES(message);
        demoRSA(message);
        demoMonoalphabetic(message);
        demoPlayfair(message);
        demoSHA1(message);
        demoMD5(message);
    }

    static void demoDES(String message) throws Exception {
        printHeader("DES (Data Encryption Standard)");
        DESCipher des = new DESCipher();
        String encrypted = des.encrypt(message);
        String decrypted = des.decrypt(encrypted);
        printResult(encrypted, decrypted);
    }

    static void demoAES(String message) throws Exception {
        printHeader("AES (Advanced Encryption Standard)");
        AESCipher aes = new AESCipher();
        String encrypted = aes.encrypt(message);
        String decrypted = aes.decrypt(encrypted);
        printResult(encrypted, decrypted);
    }

    static void demoRSA(String message) throws Exception {
        printHeader("RSA (Asymmetric Encryption)");
        RSACipher rsa = new RSACipher();
        String encrypted = rsa.encrypt(message);
        String decrypted = rsa.decrypt(encrypted);
        printResult(encrypted, decrypted);
    }

    static void demoMonoalphabetic(String message) throws Exception {
        printHeader("Monoalphabetic Substitution Cipher");
        String key = "zyxwvutsrqponmlkjihgfedcba"; // reverse alphabet as key
        MonoalphabeticCipher mono = new MonoalphabeticCipher(key);
        System.out.println("  Key: " + key);
        String encrypted = mono.encrypt(message);
        String decrypted = mono.decrypt(encrypted);
        printResult(encrypted, decrypted);
    }

    static void demoPlayfair(String message) throws Exception {
        printHeader("Playfair Cipher");
        String keyword = "MONARCHY";
        PlayfairCipher playfair = new PlayfairCipher(keyword);
        System.out.println("  Keyword: " + keyword);
        String encrypted = playfair.encrypt(message);
        String decrypted = playfair.decrypt(encrypted);
        printResult(encrypted, decrypted);
    }

    static void demoSHA1(String message) throws Exception {
        printHeader("SHA-1 (Secure Hash Algorithm 1)");
        SHA1Hash sha1 = new SHA1Hash();
        String hash = sha1.hash(message);
        boolean verified = sha1.verify(message, hash);
        System.out.println("  " + CYAN + "Hash:     " + RESET + hash);
        System.out.println("  " + CYAN + "Verified: " + RESET + GREEN + verified + RESET);
        System.out.println("  Note: SHA-1 is a one-way hash — decryption is not possible.\n");
    }

    static void demoMD5(String message) throws Exception {
        printHeader("MD5 (Message Digest 5)");
        MD5Hash md5 = new MD5Hash();
        String hash = md5.hash(message);
        boolean verified = md5.verify(message, hash);
        System.out.println("  " + CYAN + "Hash:     " + RESET + hash);
        System.out.println("  " + CYAN + "Verified: " + RESET + GREEN + verified + RESET);
        System.out.println("  Note: MD5 is a one-way hash — decryption is not possible.\n");
    }

    static void printHeader(String title) {
        System.out.println(BOLD + CYAN + "══════════════════════════════════════" + RESET);
        System.out.println(BOLD + "  " + title + RESET);
        System.out.println(BOLD + CYAN + "══════════════════════════════════════" + RESET);
    }

    static void printResult(String encrypted, String decrypted) {
        System.out.println("  " + CYAN + "Encrypted: " + RESET + encrypted);
        System.out.println("  " + CYAN + "Decrypted: " + RESET + GREEN + decrypted + RESET);
        System.out.println();
    }
}
