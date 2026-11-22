package expiryhero;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Module owner: Yj. Sends prompts to ILMU and reads the answer in the content field. */
public class AIHelper {
    private static final String ENDPOINT = "https://api.ilmu.ai/v1/chat/completions";
    private static final String NO_KEY = "AI is offline (no API key in config.txt). "
            + "Showing a local suggestion instead.";
    private static final String UNREADABLE = "ILMU returned no readable content.";
    private String apiKey;
    private String model;

    /** Make one chat request. A failed request lets the feature use local rules. */
    public String ask(String prompt) throws AIServiceException {
        readConfig();
        if (prompt.isEmpty()) {
            throw new AIServiceException("No ingredients to send to ILMU.");
        }
        HttpURLConnection connection = null;
        try {
            URL url = URI.create(ENDPOINT).toURL();
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(15000);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setDoOutput(true);
            send(connection, prompt);
            int status = connection.getResponseCode();
            if (status != 200) {
                throw new AIServiceException("ILMU returned HTTP " + status + ".");
            }
            return readContent(readBody(connection));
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

    /** Read one NAME=value setting per line from the program's working directory. */
    private void readConfig() throws AIServiceException {
        File config = new File("config.txt");
        if (!config.isFile()) {
            throw new AIServiceException(NO_KEY);
        }
        apiKey = "";
        model = "ilmu-mini-v3.3";
        try (BufferedReader in = new BufferedReader(
                new FileReader(config, StandardCharsets.UTF_8))) {
            String line = in.readLine();
            while (line != null) {
                int split = line.indexOf('=');
                if (split > 0) {
                    String name = line.substring(0, split).trim();
                    String value = line.substring(split + 1).trim();
                    if (name.equalsIgnoreCase("API_KEY")) {
                        apiKey = value;
                    }
                    if (name.equalsIgnoreCase("MODEL") && !value.isEmpty()) {
                        model = value;
                    }
                }
                line = in.readLine();
            }
        } catch (IOException error) {
            throw new AIServiceException("Cannot read config.txt.");
        }
        if (apiKey.isEmpty()) {
            throw new AIServiceException(NO_KEY);
        }
    }

    /** Build the supported ILMU chat JSON using string concatenation. */
    private void send(HttpURLConnection connection, String prompt) throws IOException {
        String body = "{\"model\":" + quote(model) + ",\"messages\":[{\"role\":\"user\","
                + "\"content\":" + quote(prompt) + "}],\"max_tokens\":700}";
        try (OutputStream out = connection.getOutputStream()) {
            out.write(body.getBytes(StandardCharsets.UTF_8));
        }
    }

    /** Encode quotes and line breaks inside a JSON string. */
    private String quote(String value) {
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        escaped = escaped.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
        return "\"" + escaped + "\"";
    }

    /** Read the response as UTF-8 text. */
    private String readBody(HttpURLConnection connection) throws IOException {
        String response = "";
        InputStreamReader input = new InputStreamReader(connection.getInputStream(),
                StandardCharsets.UTF_8);
        try (BufferedReader in = new BufferedReader(input)) {
            String line = in.readLine();
            while (line != null) {
                response += line;
                line = in.readLine();
            }
        }
        return response;
    }

    /** Read the quoted content, skipping an escaped quote when looking for its end. */
    private String readContent(String json) throws AIServiceException {
        int field = json.indexOf("\"content\"");
        int colon = json.indexOf(':', field);
        if (field < 0 || colon < 0) {
            throw new AIServiceException(UNREADABLE);
        }
        String value = json.substring(colon + 1).trim();
        if (!value.startsWith("\"")) {
            throw new AIServiceException(UNREADABLE);
        }
        String answer = "";
        for (int i = 1; i < value.length(); i++) {
            char letter = value.charAt(i);
            if (letter == '"') {
                if (!answer.trim().isEmpty()) {
                    return answer;
                }
                break;
            }
            if (letter == '\\') {
                i++;
                if (i == value.length()) {
                    break;
                }
                letter = value.charAt(i);
                if (letter == 'u') {
                    letter = readUnicode(value, i + 1);
                    i += 4;
                } else {
                    letter = readEscape(letter);
                }
            }
            answer += letter;
        }
        throw new AIServiceException(UNREADABLE);
    }

    /** Convert four hexadecimal digits into one Java char. */
    private char readUnicode(String value, int start) throws AIServiceException {
        if (start + 4 > value.length()) {
            throw new AIServiceException(UNREADABLE);
        }
        String digits = value.substring(start, start + 4);
        for (int i = 0; i < digits.length(); i++) {
            if ("0123456789abcdefABCDEF".indexOf(digits.charAt(i)) < 0) {
                throw new AIServiceException(UNREADABLE);
            }
        }
        return (char) Integer.parseInt(digits, 16);
    }

    /** Decode the single-letter escapes allowed inside a JSON string. */
    private char readEscape(char letter) throws AIServiceException {
        switch (letter) {
            case 'n':
                return '\n';
            case 'r':
                return '\r';
            case 't':
                return '\t';
            case 'b':
                return '\b';
            case 'f':
                return '\f';
            case '"':
            case '\\':
            case '/':
                return letter;
            default:
                throw new AIServiceException(UNREADABLE);
        }
    }
}
