package pl.kurs.todo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpServer;
import pl.kurs.todo.controller.TodoController;
import pl.kurs.todo.repository.InMemoryTodoRepository;
import pl.kurs.todo.repository.TodoRepository;
import pl.kurs.todo.service.TodoService;
import pl.kurs.todo.service.TodoServiceImpl;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class TodoHttpServer {

    static ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static void main(String[] args) throws IOException {
        TodoRepository repository = new InMemoryTodoRepository();
        TodoService todoService = new TodoServiceImpl(repository);
        TodoController todoController = new TodoController(todoService, mapper);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/todos", todoController);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();

        System.out.println("Server started");
    }
}
