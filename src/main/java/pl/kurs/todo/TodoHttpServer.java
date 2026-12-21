package pl.kurs.todo;

import pl.kurs.todo.controller.TodoController;
import pl.kurs.todo.dto.CreateTodoRequest;
import pl.kurs.todo.repository.InMemoryTodoRepository;
import pl.kurs.todo.repository.TodoRepository;
import pl.kurs.todo.service.TodoService;
import pl.kurs.todo.service.TodoServiceImpl;

public class TodoHttpServer {

    public static void main(String[] args) {
        TodoRepository repository = new InMemoryTodoRepository();
        TodoService todoService = new TodoServiceImpl(repository);
        TodoController todoController = new TodoController(todoService);

        var request = new CreateTodoRequest("test", "test");
        var response = todoController.handleCreate(request);
        System.out.println(response);

        var all = todoController.handleGetAll(null);

        todoController.handleComplete(response.id());
        System.out.println(todoController.handleGetById(response.id()));
    }
}
