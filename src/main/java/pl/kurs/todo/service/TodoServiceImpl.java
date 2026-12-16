package pl.kurs.todo.service;

import lombok.RequiredArgsConstructor;
import pl.kurs.todo.domain.Todo;
import pl.kurs.todo.dto.CreateTodoRequest;
import pl.kurs.todo.dto.TodoResponse;
import pl.kurs.todo.exception.TodoNotFoundException;
import pl.kurs.todo.exception.ValidationException;
import pl.kurs.todo.repository.TodoRepository;

import java.util.List;

@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;

    @Override
    public TodoResponse create(CreateTodoRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new ValidationException("Title is required");
        }

        Todo todo = new Todo(null, request.title(), request.description());
        Todo saved = todoRepository.save(todo);
        return toResponse(saved);
    }

    @Override
    public TodoResponse findById(Long id) {
        return todoRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    public List<TodoResponse> findAll(Boolean completed) {
        List<Todo> todos = (completed == null) ? todoRepository.findAll() : todoRepository.findByCompleted(completed);
        return todos.stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public TodoResponse complete(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        todo.complete();
        return toResponse(todoRepository.save(todo));
    }

    @Override
    public void delete(Long id) {
        if (!todoRepository.existsById(id)) {
            throw new TodoNotFoundException(id);
        }
        todoRepository.deleteById(id);
    }

    private TodoResponse toResponse(Todo todo) {
        return new TodoResponse(todo.getId(), todo.getTitle(), todo.getDescription(), todo.isCompleted(), todo.getCreatedAt(), todo.getCompletedAt());
    }
}
