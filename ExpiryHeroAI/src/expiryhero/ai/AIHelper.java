package expiryhero.ai;

import java.io.*;
import java.net.*;
import java.util.Scanner;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Module owner: Yj. Send a question to ILMU and read its text reply. */
public class AIHelper {
    private static final String ENDPOINT = "https://api.ilmu.ai/v1/chat/completions";
    private static final String UNREADABLE = "ILMU returned no readable content.";

    /** Ask ILMU for one reply or give the feature a reason to use its offline answer. */
    public String ask(String prompt) throws AIServiceException {
        String key = readSetting("API_KEY", "");
        if (key.isEmpty()) {
            throw new AIServiceException("AI is offline (no API key in config.txt). "
                    + "Showing a local suggestion instead.");
        }
        if (prompt.isEmpty()) {
            throw new AIServiceException("No ingredients to send to ILMU.");
        }
        String model = readSetting("MODEL", "ilmu-mini-v3.3");
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(ENDPOINT).toURL().openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(15000);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + key);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setDoOutput(true);
            send(connection, model, prompt);
            int status = connection.getResponseCode();
            if (status != 200) {
                throw new AIServiceException("ILMU returned HTTP " + status + ".");
            }
            try (InputStream reply = connection.getInputStream()) {
                return readContent(new String(reply.readAllBytes(), UTF_8));
            }
        } catch (SocketTimeoutException error) {
            throw new AIServiceException("ILMU timed out.");
        } catch (IOException error) {
            throw new AIServiceException("Cannot reach ILMU.");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /** Find one setting in config.txt or keep its default value. */
    private String readSetting(String name, String fallback) {
        try (Scanner in = new Scanner(new File("config.txt"), "UTF-8")) {
            while (in.hasNextLine()) {
                String line = in.nextLine();
                int split = line.indexOf('=');
                if (split >= 0 && line.substring(0, split).trim().equalsIgnoreCase(name)) {
                    String value = line.substring(split + 1).trim();
                    if (!value.isEmpty() || name.equals("API_KEY")) {
                        fallback = value;
                    }
                }
            }
        } catch (FileNotFoundException error) {
            return fallback;
        }
        return fallback;
    }

    /** Write the model and prompt into the request body. */
    private void send(HttpURLConnection connection, String model, String prompt)
            throws IOException {
        String body = "{\"model\":" + quote(model) + ",\"messages\":[{\"role\":\"user\","
                + "\"content\":" + quote(prompt) + "}],\"max_tokens\":700}";
        try (OutputStream out = connection.getOutputStream()) {
            out.write(body.getBytes(UTF_8));
        }
    }

    /** Put quotes around text and escape the characters used in JSON strings. */
    private String quote(String value) {
        String text = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + text.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + "\"";
    }

    /** Copy content until its closing quote, decoding escapes along the way. */
    private String readContent(String json) throws AIServiceException {
        int field = json.indexOf("\"content\"");
        int colon = json.indexOf(':', field);
        String value = json.substring(colon + 1).trim();
        if (field < 0 || colon < 0 || !value.startsWith("\"")) {
            throw new AIServiceException(UNREADABLE);
        }
        String answer = "";
        for (int i = 1; i < value.length(); i++) {
            char letter = value.charAt(i);
            if (letter == '"') {
                if (answer.isBlank()) {
                    break;
                }
                return answer;
            }
            if (letter == '\\' && i + 1 < value.length()) {
                i++;
                letter = value.charAt(i);
                if (letter == 'u') {
                    if (i + 4 >= value.length()) {
                        break;
                    }
                    letter = readUnicode(value.substring(i + 1, i + 5));
                    i += 4;
                } else {
                    letter = readEscape(letter);
                }
            }
            answer += letter;
        }
        throw new AIServiceException(UNREADABLE);
    }

    /** Turn four hexadecimal digits into one Java character. */
    private char readUnicode(String digits) throws AIServiceException {
        try {
            return (char) Integer.parseInt(digits, 16);
        } catch (NumberFormatException error) {
            throw new AIServiceException(UNREADABLE);
        }
    }

    /** Decode n, r and t and keep any other escaped character as written. */
    private char readEscape(char letter) {
        switch (letter) {
            case 'n': return '\n';
            case 'r': return '\r';
            case 't': return '\t';
            default: return letter;
        }
    }
}
