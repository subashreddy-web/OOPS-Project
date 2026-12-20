import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure Java Web Server (using built-in com.sun.net.httpserver.HttpServer).
 * Serves the Personal Expense Tracker GUI at http://localhost:8080
 * and connects browser actions directly to ExpenseManager backend functions.
 */
public class WebMain {
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        final ExpenseManager manager = new ExpenseManager("expenses.csv");

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Route 1: Serve the HTML/CSS/JS Graphical User Interface
        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    sendResponse(exchange, 405, "text/plain; charset=UTF-8", "Method Not Allowed");
                    return;
                }
                sendResponse(exchange, 200, "text/html; charset=UTF-8", buildHtmlPage());
            }
        });

        // Route 2: Backend API to list/filter expenses, compute daily analysis, and add expenses
        server.createContext("/api/expenses", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String method = exchange.getRequestMethod();
                if ("GET".equalsIgnoreCase(method)) {
                    Map<String, String> query = parseParams(exchange.getRequestURI().getRawQuery());
                    String date = query.containsKey("date") ? query.get("date") : "All";
                    String category = query.containsKey("category") ? query.get("category") : "All";
                    String json = buildExpensesJson(manager, date, category);
                    sendResponse(exchange, 200, "application/json; charset=UTF-8", json);
                } else if ("POST".equalsIgnoreCase(method)) {
                    String body = readBody(exchange.getRequestBody());
                    Map<String, String> form = parseParams(body);
                    try {
                        String date = form.get("date");
                        String category = form.get("category");
                        String description = form.get("description");
                        double amount = Double.parseDouble(form.get("amount"));

                        // Calls the backend Java function in ExpenseManager
                        Expense added = manager.addExpense(date, category, description, amount);
                        log("[Java Backend] addExpense() -> Added ID #" + added.getId()
                            + " (" + added.getDate() + ", " + added.getCategory()
                            + ", " + added.getDescription() + ", " + added.getAmount() + ")");
                        sendResponse(exchange, 200, "application/json; charset=UTF-8", "{\"ok\":true}");
                    } catch (NumberFormatException e) {
                        sendResponse(exchange, 400, "application/json; charset=UTF-8",
                            "{\"ok\":false,\"error\":\"Please enter a valid numeric amount.\"}");
                    } catch (IllegalArgumentException e) {
                        sendResponse(exchange, 400, "application/json; charset=UTF-8",
                            "{\"ok\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
                    }
                } else {
                    sendResponse(exchange, 405, "application/json; charset=UTF-8",
                        "{\"ok\":false,\"error\":\"Method not allowed\"}");
                }
            }
        });

        // Route 3: Backend API to delete an expense by ID
        server.createContext("/api/expenses/delete", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    sendResponse(exchange, 405, "application/json; charset=UTF-8",
                        "{\"ok\":false,\"error\":\"Method not allowed\"}");
                    return;
                }
                Map<String, String> query = parseParams(exchange.getRequestURI().getRawQuery());
                try {
                    int id = Integer.parseInt(query.get("id"));
                    boolean deleted = manager.deleteExpense(id);
                    log("[Java Backend] deleteExpense(" + id + ") -> " + deleted);
                    sendResponse(exchange, 200, "application/json; charset=UTF-8",
                        "{\"ok\":" + deleted + "}");
                } catch (Exception e) {
                    sendResponse(exchange, 400, "application/json; charset=UTF-8",
                        "{\"ok\":false,\"error\":\"Invalid expense ID.\"}");
                }
            }
        });

        // Route 4: Return ExpenseManager.java source code + live backend execution logs
        server.createContext("/api/backend-info", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    sendResponse(exchange, 405, "application/json; charset=UTF-8",
                        "{\"ok\":false,\"error\":\"Method not allowed\"}");
                    return;
                }
                String code = readFileSafe("src/ExpenseManager.java");
                String logs = readFileSafe("server.log");
                String json = "{\"code\":\"" + escapeJson(code) + "\",\"logs\":\"" + escapeJson(logs) + "\"}";
                sendResponse(exchange, 200, "application/json; charset=UTF-8", json);
            }
        });

        server.setExecutor(null);
        server.start();
        resetLogFile();
        log("Personal Expense Tracker GUI is running at: http://localhost:" + PORT);
    }

    private static void resetLogFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("server.log", false))) {
            pw.print("");
        } catch (IOException ignored) {
        }
    }

    private static synchronized void log(String message) {
        System.out.println(message);
        try (PrintWriter pw = new PrintWriter(new FileWriter("server.log", true))) {
            pw.println(message);
        } catch (IOException ignored) {
        }
    }

    private static String buildExpensesJson(ExpenseManager manager, String date, String category) {
        List<Expense> filtered = manager.filterExpenses(date, category);
        double total = manager.calculateTotalAmount(filtered);
        double avgDaily = manager.getAverageDailySpending();
        String topCategory = manager.getTopSpendingCategory();
        String highestDay = manager.getHighestSpendingDay();
        Map<String, Double> categoryTotals = manager.getCategoryTotals();
        Map<String, Double> dailyTotals = manager.getDailyTotals();
        log("[Java Backend] filterExpenses(date=" + date + ", category=" + category
            + ") -> count=" + filtered.size()
            + ", calculateTotalAmount()=" + String.format(Locale.US, "%.2f", total)
            + ", getAverageDailySpending()=" + String.format(Locale.US, "%.2f", avgDaily));

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"total\":").append(String.format(Locale.US, "%.2f", total)).append(",");
        sb.append("\"count\":").append(filtered.size()).append(",");
        sb.append("\"avgDaily\":").append(String.format(Locale.US, "%.2f", avgDaily)).append(",");
        sb.append("\"topCategory\":\"").append(escapeJson(topCategory)).append("\",");
        sb.append("\"highestDay\":\"").append(escapeJson(highestDay)).append("\",");

        sb.append("\"expenses\":[");
        for (int i = 0; i < filtered.size(); i++) {
            Expense e = filtered.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
              .append("\"id\":").append(e.getId()).append(",")
              .append("\"date\":\"").append(escapeJson(e.getDate())).append("\",")
              .append("\"category\":\"").append(escapeJson(e.getCategory())).append("\",")
              .append("\"description\":\"").append(escapeJson(e.getDescription())).append("\",")
              .append("\"amount\":").append(String.format(Locale.US, "%.2f", e.getAmount()))
              .append("}");
        }
        sb.append("],");

        sb.append("\"categoryTotals\":{");
        int idx = 0;
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            if (idx++ > 0) sb.append(",");
            sb.append("\"").append(escapeJson(entry.getKey())).append("\":")
              .append(String.format(Locale.US, "%.2f", entry.getValue()));
        }
        sb.append("},");

        sb.append("\"dailyTotals\":{");
        int dIdx = 0;
        for (Map.Entry<String, Double> entry : dailyTotals.entrySet()) {
            if (dIdx++ > 0) sb.append(",");
            sb.append("\"").append(escapeJson(entry.getKey())).append("\":")
              .append(String.format(Locale.US, "%.2f", entry.getValue()));
        }
        sb.append("}");
        sb.append("}");
        return sb.toString();
    }

    private static Map<String, String> parseParams(String raw) {
        Map<String, String> map = new HashMap<String, String>();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        String[] pairs = raw.split("&");
        for (String pair : pairs) {
            int eq = pair.indexOf('=');
            if (eq >= 0) {
                String key = urlDecode(pair.substring(0, eq));
                String val = urlDecode(pair.substring(eq + 1));
                map.put(key, val);
            }
        }
        return map;
    }

    private static String urlDecode(String s) {
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    private static String readBody(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = in.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void sendResponse(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String readFileSafe(String path) {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String buildHtmlPage() {
        String html = readFileSafe("web/index.html");
        if (!html.isEmpty()) {
            return html;
        }
        return "<!DOCTYPE html><html><body><h2>web/index.html not found</h2></body></html>";
    }
}
