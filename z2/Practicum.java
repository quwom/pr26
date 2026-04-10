package z2;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

class HelloHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange httpExchange) throws IOException {
        String response;

        String method = httpExchange.getRequestMethod();

        switch(method) {
            case "POST":
                response = handlePostRequest(httpExchange);
                break;
            case "GET":
                response = handleGetRequest(httpExchange);
                break;
            default:
                httpExchange.sendResponseHeaders(404, 0);
                response = "Увы, наш сервер не поддерживает таких команд...";
                httpExchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
                break;
        }

        // устанавливаем заголовок типа контента с кодировкой
        httpExchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        // указываем длину ответа
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        httpExchange.sendResponseHeaders(200, responseBytes.length);
        try (OutputStream os = httpExchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    private static String handleGetRequest(HttpExchange httpExchange) {
        // обработайте GET-запрос в соответствии с условиями задания
        return "Здравствуйте!";
    }

    private static String handlePostRequest(HttpExchange httpExchange) throws IOException {
        // обработайте POST-запрос в соответствии с условиями задания

        // извлеките path из запроса
        String path = httpExchange.getRequestURI().getPath();
        // а из path — профессию и имя
        String[] splitString = path.split("/");
        String profession = splitString[2];
        String name = splitString[3];
        String body = "";

        // извлеките тело запроса
        try (InputStream is = httpExchange.getRequestBody()) {
            body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        String response = "";
        if(!body.isBlank())
            response = body + ", " + profession + " " + name + "!";

        // извлеките заголовок и в зависимости от условий дополните ответ
        Map<String, List<String>> requestHeaders = httpExchange.getRequestHeaders();
        // верните полученную строку ответа
        List<String> wishGoodDay = requestHeaders.get("X-Wish-Good-Day");
        if ((wishGoodDay != null) && (wishGoodDay.contains("true"))) {
            response += " Хорошего дня!";
            httpExchange.getResponseHeaders().set("wishGoodDay", "true");
        }
        return response;
    }
}

public class Practicum {
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer httpServer = HttpServer.create(new InetSocketAddress(PORT), 0);
        httpServer.createContext("/hello", new HelloHandler());
        httpServer.start();
        System.out.println("HTTP-сервер запущен на " + PORT + " порту!");
        //httpServer.stop(2);
    }
}