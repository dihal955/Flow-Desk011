package com.flowdesk.steps;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class UserApiHelper {

    public static void registerUser(String name, String email, String password) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .build();

            String json = "{\"name\":\"" + name + "\",\"email\":\"" + email
                    + "\",\"password\":\"" + password + "\"}";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(Hooks.API_URL + "/api/auth/register"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(90))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 201) {
                throw new RuntimeException("Failed to register user via API: "
                        + resp.statusCode() + " - " + resp.body());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error calling register API", e);
        }
    }

    public static String uniqueEmail() {
        return "test" + System.currentTimeMillis() + "@flowdesk.test";
    }

    public static String uniqueProjectKey() {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder("T");
        long seed = System.nanoTime();
        for (int i = 0; i < 4; i++) {
            sb.append(alphabet.charAt((int) Math.abs(seed % alphabet.length())));
            seed = seed / alphabet.length() + 7;
        }
        return sb.toString();
    }
}