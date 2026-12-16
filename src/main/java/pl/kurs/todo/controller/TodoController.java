package pl.kurs.todo.controller;

import lombok.RequiredArgsConstructor;
import pl.kurs.todo.dto.CreateTodoRequest;
import pl.kurs.todo.dto.TodoResponse;
import pl.kurs.todo.service.TodoService;

import java.util.List;

@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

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
}
