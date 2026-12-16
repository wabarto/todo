package pl.kurs.todo.exception;

public class TodoNotFoundException extends RuntimeException {

    public TodoNotFoundException(Long id) {
        super("Not found todo: " + id);
    }
}
