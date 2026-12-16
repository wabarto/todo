package pl.kurs.todo.service;

import pl.kurs.todo.dto.CreateTodoRequest;
import pl.kurs.todo.dto.TodoResponse;

import java.util.List;

public interface TodoService {
    TodoResponse create(CreateTodoRequest request);
    TodoResponse findById(Long id);
    List<TodoResponse> findAll(Boolean completed);
    TodoResponse complete(Long id);
    void delete(Long id);
}
