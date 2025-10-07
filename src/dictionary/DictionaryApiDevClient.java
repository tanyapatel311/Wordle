package dictionary;

import util.LruCache;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

// Client for https://dictionaryapi.dev . 200 => valid, 404 => invalid, others => invalid
public class DictionaryApiDevClient implements DictionaryClient {
    private static final String BASE = "https://api.dictionaryapi.dev/api/v2/entries/en/";
    private static final int TIMEOUT_MS = 4000;
    private final Map<String, Boolean> cache = new LruCache<>(512);

    @Override
    public boolean isValidEnglishWord(String word) {
        if (word == null)
            return false;
        String w = word.trim().toLowerCase(Locale.ROOT);
        if (w.isEmpty())
            return false;
        Boolean c = cache.get(w);
        if (c != null)
            return c;
        boolean ok = false;
        HttpURLConnection conn = null;
        try {
            URL url = new URL(BASE + w);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", "WordleStudentApp/1.0");
            int code = conn.getResponseCode();
            if (code == 200) {
                ok = true;
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    while (br.readLine() != null) {}
                }
            } else if (code == 404) {
                ok = false;
            } else {
                ok = false;
            }
        } catch (IOException e) {
            ok = false;
        } finally {
            if (conn != null) conn.disconnect();
        }
        cache.put(w, ok);
        return ok;
    }
}
