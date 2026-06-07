package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import model.User;
import service.AuthService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class AuthController {

    private static final AuthService authService =
            new AuthService();

    public static class SignupHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange)
                throws IOException {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            String body = readRequestBody(exchange);

            Map<String, String> data =
                    parseFormData(body);

            User user = new User(
                    data.get("fullName"),
                    data.get("username"),
                    data.get("email"),
                    data.get("phone"),
                    data.get("password")
            );

            boolean success =
                    authService.register(user);

            String response;

            if (success) {
                response = "{\"success\":true}";
            } else {
                response = "{\"success\":false}";
            }

            sendJson(exchange, response);
        }
    }

    public static class LoginHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange)
                throws IOException {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            String body =
                    readRequestBody(exchange);

            Map<String, String> data =
                    parseFormData(body);

            boolean success =
                    authService.login(
                            data.get("username"),
                            data.get("password")
                    );

            String response;

            if (success) {
                response = "{\"success\":true}";
            } else {
                response = "{\"success\":false}";
            }

            sendJson(exchange, response);
        }
    }

    private static String readRequestBody(
            HttpExchange exchange
    ) throws IOException {

        InputStream input =
                exchange.getRequestBody();

        return new String(
                input.readAllBytes(),
                StandardCharsets.UTF_8
        );
    }

    private static Map<String, String> parseFormData(
            String body
    ) throws IOException {

        Map<String, String> map =
                new HashMap<>();

        String[] pairs = body.split("&");

        for (String pair : pairs) {

            String[] keyValue =
                    pair.split("=");

            if (keyValue.length == 2) {

                map.put(
                        URLDecoder.decode(
                                keyValue[0],
                                StandardCharsets.UTF_8
                        ),
                        URLDecoder.decode(
                                keyValue[1],
                                StandardCharsets.UTF_8
                        )
                );
            }
        }

        return map;
    }

    private static void sendJson(
            HttpExchange exchange,
            String response
    ) throws IOException {

        exchange.getResponseHeaders().add(
                "Content-Type",
                "application/json"
        );

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Origin",
                "*"
        );

        byte[] bytes =
                response.getBytes();

        exchange.sendResponseHeaders(
                200,
                bytes.length
        );

        OutputStream os =
                exchange.getResponseBody();

        os.write(bytes);
        os.close();
    }
}