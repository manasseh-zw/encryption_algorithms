public class MonoalphabeticCipher {

    private final char[] substitutionKey;

    /*
     * substitutionKey must be a permutation of all 26 letters (a-z).
     * Position i maps plaintext letter (a + i) to substitutionKey[i].
     */
    public MonoalphabeticCipher(String key) {
        if (key.length() != 26) throw new IllegalArgumentException("Key must be 26 unique letters");
        this.substitutionKey = key.toLowerCase().toCharArray();
    }

    public String encrypt(String plaintext) {
        StringBuilder sb = new StringBuilder();
        for (char c : plaintext.toCharArray()) {
            if (Character.isLetter(c)) {
                boolean upper = Character.isUpperCase(c);
                int idx = Character.toLowerCase(c) - 'a';
                char enc = substitutionKey[idx];
                sb.append(upper ? Character.toUpperCase(enc) : enc);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public String decrypt(String ciphertext) {
        char[] reverseKey = new char[26];
        for (int i = 0; i < 26; i++) {
            reverseKey[substitutionKey[i] - 'a'] = (char) ('a' + i);
        }
        StringBuilder sb = new StringBuilder();
        for (char c : ciphertext.toCharArray()) {
            if (Character.isLetter(c)) {
                boolean upper = Character.isUpperCase(c);
                int idx = Character.toLowerCase(c) - 'a';
                char dec = reverseKey[idx];
                sb.append(upper ? Character.toUpperCase(dec) : dec);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
