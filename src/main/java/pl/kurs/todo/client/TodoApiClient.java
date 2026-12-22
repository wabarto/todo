package pl.kurs.todo.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import pl.kurs.todo.dto.CreateTodoRequest;
import pl.kurs.todo.dto.TodoResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class TodoApiClient {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static final String BASE = "http://localhost:8080/api/todos";


    public static void main(String[] args) throws IOException, InterruptedException {
        String json = MAPPER.writeValueAsString(new CreateTodoRequest("client", "client"));

        HttpRequest post = HttpRequest.newBuilder()
                .uri(URI.create(BASE))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();


        HttpResponse<String> created = CLIENT.send(post, HttpResponse.BodyHandlers.ofString());
        TodoResponse todo = MAPPER.readValue(created.body(), TodoResponse.class);
        System.out.println(todo);

        HttpResponse<String> one = CLIENT.send(HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/" + todo.id()))
                .header("Accept", "application/json")
                .GET()
                .build(), HttpResponse.BodyHandlers.ofString());

        TodoResponse fetched = MAPPER.readValue(one.body(), TodoResponse.class);
        System.out.println(fetched);


        HttpResponse<String> completed = CLIENT.send(HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/" + todo.id() + "/complete"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build(), HttpResponse.BodyHandlers.ofString());

        System.out.println(MAPPER.readValue(completed.body(), TodoResponse.class));


        HttpResponse<String> listResponse = CLIENT.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE))
                        .header("Accept", "application/json")
                        .GET()
                        .build(), HttpResponse.BodyHandlers.ofString()
        );

        List<TodoResponse> todos = MAPPER.readValue(listResponse.body(), new TypeReference<List<TodoResponse>>() {});
        System.out.println(todos);


        HttpResponse<Void> deleted = CLIENT.send(
                HttpRequest.newBuilder()
                        .uri(URI.create(BASE + "/" + todo.id()))
                        .DELETE()
                        .build(), HttpResponse.BodyHandlers.discarding()
        );

        System.out.println(deleted.statusCode());


        List<CompletableFuture<TodoResponse>> futures = Stream.of("1", "2", "3").map(
                id -> CLIENT.sendAsync(
                        HttpRequest.newBuilder()
                                .uri(URI.create(BASE + "/" + id))
                                .build(), HttpResponse.BodyHandlers.ofString()
                ).thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException("HTTP " + response.statusCode());
                    }

                    try {
                        return MAPPER.readValue(response.body(), TodoResponse.class);
                    } catch (Exception e) {
                        throw new IllegalStateException("JSON", e);
                    }
                })).toList();

        List<TodoResponse> all = CompletableFuture
                .allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(ignored -> futures.stream()
                        .map(CompletableFuture::join).toList())
                .join();

        all.forEach(t -> System.out.println("ASYNC id" + t.id()));

    }
}
