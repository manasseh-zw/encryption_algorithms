public class PlayfairCipher {

    private final char[][] grid = new char[5][5];
    private final int[] row = new int[26];
    private final int[] col = new int[26];

    public PlayfairCipher(String keyword) {
        buildGrid(keyword.toLowerCase());
    }

    private void buildGrid(String keyword) {
        boolean[] used = new boolean[26];
        int pos = 0;
        String chars = keyword.replaceAll("[^a-z]", "") + "abcdefghiklmnopqrstuvwxyz";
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
                if (cleaned.charAt(i) == cleaned.charAt(i + 1)) {
                    sb.append('x');
                } else {
                    sb.append(cleaned.charAt(i + 1));
                    i++;
                }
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
            char a = text.charAt(i);
            char b = text.charAt(i + 1);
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

    public String encrypt(String plaintext) {
        return processDigraphs(prepareText(plaintext), 1);
    }

    public String decrypt(String ciphertext) {
        String cleaned = ciphertext.toLowerCase().replaceAll("[^a-z]", "").replace('j', 'i');
        return processDigraphs(cleaned, -1);
    }
}
