package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import controller.AuthController;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;

public class Server {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080),
                0
        );

        // =========================
        // API ROUTES (backend)
        // =========================

        server.createContext(
                "/signup",
                new AuthController.SignupHandler()
        );

        server.createContext(
                "/login",
                new AuthController.LoginHandler()
        );

        // =========================
        // FRONTEND ROUTES (static files)
        // =========================

        server.createContext("/", new StaticHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("Server running at http://localhost:8080/");
    }

    // =========================
    // STATIC FILE SERVER
    // =========================
    static class StaticHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            String path = exchange.getRequestURI().getPath();

            if (path.equals("/")) {
                path = "/signup.html"; // default page
            }

            String filePath = "frontend" + path;

            File file = new File(filePath);

            if (!file.exists()) {
                String response = "404 File Not Found";
                exchange.sendResponseHeaders(404, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            byte[] bytes = Files.readAllBytes(file.toPath());

            exchange.getResponseHeaders().add(
                    "Content-Type",
                    getContentType(path)
            );

            exchange.sendResponseHeaders(200, bytes.length);

            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }

        private String getContentType(String path) {

            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";

            return "text/plain";
        }
    }
}