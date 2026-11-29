/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryheroai;

/**
 *
 * @author HP
 */
import java.io.*;
import java.net.*;
import java.util.Scanner;
import static java.nio.charset.StandardCharsets.UTF_8;

public class ILMUWebSearchTest {
    private static String setting(String name, String fallback) throws IOException {
        try (Scanner in = new Scanner(new File("config.txt"), "UTF-8")) {
            while (in.hasNextLine()) {
                String line = in.nextLine();
                int split = line.indexOf('=');
                if (split >= 0 && line.substring(0, split).trim().equalsIgnoreCase(name)) {
                    fallback = line.substring(split + 1).trim();
                }
            }
        }
        return fallback;
    }
    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + "\"";
    }
    public static void main(String[] args) {
        HttpURLConnection c = null;
        String key = "";
        try {
            key = setting("API_KEY", "");
            if (key.isBlank()) { System.out.println("STOP: API_KEY missing."); return; }
            String model = setting("MODEL", "ilmu-mini-v3.3");
            if (model.isBlank()) model = "ilmu-mini-v3.3";
            System.out.println("Model: " + model);
            System.out.println("Sending one experimental web search request...");
            String prompt = "Use live web search to find one food bank in Kuala Lumpur, Malaysia. "
                    + "Provide its official source URL and publicly listed donation contact details. "
                    + "If search is unavailable, say so. Do not guess.";
            String body = "{\"model\":" + quote(model)
                    + ",\"messages\":[{\"role\":\"user\",\"content\":" + quote(prompt)
                    + "}],\"tools\":[{\"type\":\"web_search\"}],\"max_tokens\":800,\"stream\":false}";
            c = (HttpURLConnection) URI.create("https://api.ilmu.ai/v1/chat/completions").toURL().openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(10000); c.setReadTimeout(90000);
            c.setRequestMethod("POST"); c.setDoOutput(true);
            c.setRequestProperty("Authorization", "Bearer " + key);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream out = c.getOutputStream()) { out.write(body.getBytes(UTF_8)); }
            int status = c.getResponseCode();
            System.out.println("HTTP status: " + status);
            InputStream stream = status >= 200 && status < 300 ? c.getInputStream() : c.getErrorStream();
            if (stream != null) {
                try (InputStream in = stream) {
                    String response = new String(in.readAllBytes(), UTF_8);
                    System.out.println(response.replace(key, "[REDACTED]"));
                }
            }
            System.out.println("TEST COMPLETE. HTTP 200 or a source URL alone does not prove web search ran.");
            System.out.println("Check tool execution metadata and ILMU usage records.");
        } catch (FileNotFoundException e) {
            System.out.println("STOP: config.txt not found in the working directory.");
        } catch (IOException | RuntimeException e) {
            System.out.println("STOP: " + e.getClass().getSimpleName());
        } finally { if (c != null) c.disconnect(); }
    }
}
