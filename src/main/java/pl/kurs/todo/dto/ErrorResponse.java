package pl.kurs.todo.dto;

public record ErrorResponse(int status, String error, String message) {
}
