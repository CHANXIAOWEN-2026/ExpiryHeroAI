package expiryhero;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
/** Module owner: Yj. All ILMU calls go through this class. */
public class AIHelper {
    private static final String URL_TEXT = "https://api.ilmu.ai/v1/chat/completions";
    private String apiKey;
    private String model;
    /** Read local settings, request an answer and turn failures into a recoverable exception. */
    public String ask(String prompt) throws AIServiceException {
        readSettings();
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(URL_TEXT).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(15000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setDoOutput(true);
            String body = "{\"model\":" + quote(model) + ",\"messages\":[{\"role\":\"user\","
                    + "\"content\":" + quote(prompt) + "}],\"max_tokens\":700}";
            try (OutputStream out = connection.getOutputStream()) { out.write(body.getBytes(StandardCharsets.UTF_8)); }
            int status = connection.getResponseCode();
            if (status != 200) throw new AIServiceException("ILMU returned HTTP " + status + ".");
            String reply = answer(readBody(connection));
            if (reply.isEmpty() || reply.contains(apiKey)) throw new AIServiceException("ILMU returned an unusable answer.");
            return reply;
        } catch (SocketTimeoutException e) { throw new AIServiceException("ILMU timed out."); }
        catch (IOException | IllegalArgumentException e) { throw new AIServiceException("Cannot reach ILMU."); }
        finally { if (connection != null) connection.disconnect(); }
    }

    /** config.txt contains API_KEY and an optional MODEL, one setting per line. */
    private void readSettings() throws AIServiceException {
        apiKey = "";
        model = "ilmu-mini-v3.3";
        try (BufferedReader in = new BufferedReader(new FileReader("config.txt", StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                int split = line.indexOf('=');
                if (split < 1) continue;
                String name = line.substring(0, split).trim();
                String value = line.substring(split + 1).trim();
                if (name.equalsIgnoreCase("API_KEY") || name.equalsIgnoreCase("ILMU_API_KEY")) apiKey = value;
                if (name.equalsIgnoreCase("MODEL") && !value.isEmpty()) model = value;
            }
        } catch (IOException e) { throw new AIServiceException("Cannot read config.txt."); }
        if (apiKey.isEmpty()) throw new AIServiceException("API_KEY is empty in config.txt.");
    }
    /** Escape a prompt before putting it inside a JSON string. */
    private String quote(String value) {
        String text = value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
                .replace("\r", "\\r").replace("\t", "\\t").replace("\b", "\\b").replace("\f", "\\f");
        return "\"" + text + "\"";
    }

    private String readBody(HttpURLConnection connection) throws IOException, AIServiceException {
        String response = "";
        try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                response += line + "\n";
                if (response.length() > 200000) throw new AIServiceException("ILMU returned too much text.");
            }
        }
        return response;
    }
    /** Locate the chat message's content, then scan up to its first unescaped closing quote. */
    private String answer(String json) throws AIServiceException {
        int choices = json.indexOf("\"choices\"");
        int message = json.indexOf("\"message\"", choices);
        int content = json.indexOf("\"content\"", message);
        if (choices < 0 || message < 0 || content < 0) throw invalid();
        String value = json.substring(json.indexOf(':', content + 9) + 1).trim();
        if (!value.startsWith("\"")) throw invalid();
        String result = "";
        for (int i = 1; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '"') return result.trim();
            if (c == '\\') {
                if (++i >= value.length()) throw invalid();
                c = value.charAt(i);
                if (c == 'n') c = '\n';
                else if (c == 'r') c = '\r';
                else if (c == 't') c = '\t';
                else if (c == 'u' && i + 4 < value.length()) {
                    try { c = (char) Integer.parseInt(value.substring(i + 1, i + 5), 16); }
                    catch (NumberFormatException badHex) { throw invalid(); }
                    i += 4;
                } else if (c != '\\' && c != '"' && c != '/') throw invalid();
            }
            result += c;
        }
        throw invalid();
    }
    private AIServiceException invalid() { return new AIServiceException("ILMU returned no readable answer."); }
}
