package pl.kurs.todo.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import lombok.RequiredArgsConstructor;
import pl.kurs.todo.dto.CreateTodoRequest;
import pl.kurs.todo.dto.ErrorResponse;
import pl.kurs.todo.dto.TodoResponse;
import pl.kurs.todo.service.TodoService;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RequiredArgsConstructor
public class TodoController implements HttpHandler {

    private static final String BASE = "/api/todos";

    private final TodoService todoService;

    private final ObjectMapper objectMapper;

    public TodoResponse handleCreate(CreateTodoRequest request) {
        return todoService.create(request);
    }

    public TodoResponse handleGetById(Long id) {
        return todoService.findById(id);
    }

    public List<TodoResponse> handleGetAll(Boolean completed) {
        return todoService.findAll(completed);
    }

    public TodoResponse handleComplete(Long id) {
        return todoService.complete(id);
    }

    // DELETE /todos/{id} -> 204
    public void handleDelete(Long id) {
        todoService.delete(id);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json;charset=UTF-8");

        String path = exchange.getRequestURI().getPath().substring(BASE.length());
        String method = exchange.getRequestMethod().toUpperCase();

        if (path.isEmpty() || path.equals("/")) {
            handleCollection(exchange, method);
        } else {

        }



    }


    // /api/todos
    private void handleCollection(HttpExchange exchange, String method) throws IOException {
        switch (method) {
            case "GET" -> sendJson(exchange, 200, todoService.findAll(completedParam(exchange)));
            case "POST" -> {
                CreateTodoRequest request = readBody(exchange, CreateTodoRequest.class);
                TodoResponse created = todoService.create(request);
                exchange.getResponseHeaders().set("Location", BASE + "/" + created.id());
                sendJson(exchange, 201, created);
            }
            default -> sendJson(exchange, 405, new ErrorResponse(405, "Method Not Allowed", "Allowed: GET, POST"));

        }
    }

    // /api/todos/{id} , /api/todos/{id}/complete
    private void handleSingle(HttpExchange exchange, String method, String rest) throws IOException {
        String[] segments = rest.split("/");
        Long id;
        try {
            id = Long.valueOf(segments[0]);
        } catch (NumberFormatException e) {
            sendJson(exchange, 400, new ErrorResponse(400, "Bad Request", "Id has to be number"));
            return;
        }

        boolean complete = segments.length > 1 && segments[1].equals("complete");


        if (complete && method.equals("POST")) {
            sendJson(exchange, 200, todoService.complete(id));
        } else if (!complete && method.equals("GET")) {
            sendJson(exchange, 200, todoService.findById(id));
        } else if (!complete && method.equals("DELETE")) {
            todoService.delete(id);
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else {
            sendJson(exchange, 405, new ErrorResponse(405, "Method Not Allowed", "Method not allowed"));
        }

        switch (method) {
            case "GET" -> sendJson(exchange, 200, todoService.findAll(completedParam(exchange)));
            case "POST" -> {
                CreateTodoRequest request = readBody(exchange, CreateTodoRequest.class);
                TodoResponse created = todoService.create(request);
                exchange.getResponseHeaders().set("Location", BASE + "/" + created.id());
                sendJson(exchange, 201, created);
            }
            default -> sendJson(exchange, 405, new ErrorResponse(405, "Method Not Allowed", "Allowed: GET, POST"));

        }
    }

    private Boolean completedParam(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        if (query == null || !query.startsWith("completed=")) {
            return null;
        }
        return Boolean.valueOf(query.substring("completed=".length()));
    }


    private void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] json = objectMapper.writeValueAsBytes(body);
        exchange.sendResponseHeaders(status, json.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(json);
        }
    }

    private <T> T readBody(HttpExchange exchange, Class<T> type) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return objectMapper.readValue(body, type);
    }

}
