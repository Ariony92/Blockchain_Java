package org.univ_paris8.iut.montreuil.tp_blockchain;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Blockchain;
import org.univ_paris8.iut.montreuil.tp_blockchain.enums.TicketStatus;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Petite API HTTP minimale pour le TP :
 * - GET  /chain : renvoie la blockchain en JSON
 * - POST /add?eventId=...&artist=...&status=...&owner=... : ajoute un bloc
 */
public class BlockchainHttpApi {

    private final Blockchain blockchain;

    public BlockchainHttpApi(Blockchain blockchain) {
        this.blockchain = blockchain;
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/chain", new ChainHandler());
        server.createContext("/add", new AddBlockHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("-------------------------------------------------");
        System.out.println("API HTTP démarrée sur http://localhost:" + port);
        System.out.println("GET  /chain");
        System.out.println("POST /add?eventId=...&artist=...&status=CREATED|SOLD|RESOLD|USED|INVALID&owner=...");
        System.out.println("-------------------------------------------------");
    }

    private class ChainHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Méthode non autorisée. Utiliser GET.");
                return;
            }

            String json = blockchain.exportAsJson();
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private class AddBlockHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Méthode non autorisée. Utiliser POST.");
                return;
            }

            URI uri = exchange.getRequestURI();
            Map<String, String> params = parseQuery(uri.getRawQuery());

            String eventId = params.get("eventId");
            String artist = params.get("artist");
            String statusStr = params.get("status");
            String owner = params.get("owner");

            if (eventId == null || artist == null || statusStr == null || owner == null) {
                sendText(exchange, 400, "Paramètres requis : eventId, artist, status, owner");
                return;
            }

            TicketStatus status;
            try {
                status = TicketStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                sendText(exchange, 400, "Status invalide. Valeurs possibles : " +
                        "CREATED, SOLD, RESOLD, USED, INVALID");
                return;
            }

            blockchain.addBlock(eventId, artist, status, owner);
            String response = "Bloc ajouté avec succès. Taille actuelle de la chaine : "
                    + blockchain.getChain().size();
            sendText(exchange, 200, response);
        }
    }

    private static void sendText(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseQuery(String query) throws UnsupportedEncodingException {
        Map<String, String> result = new LinkedHashMap<String, String>();
        if (query == null || query.isEmpty()) {
            return result;
        }

        String[] pairs = query.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            if (idx > 0 && idx < pair.length() - 1) {
                String key = URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                String value = URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                result.put(key, value);
            }
        }
        return result;
    }
}

