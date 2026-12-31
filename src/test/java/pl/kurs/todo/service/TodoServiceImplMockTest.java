package pl.kurs.todo.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.kurs.todo.domain.Todo;
import pl.kurs.todo.dto.CreateTodoRequest;
import pl.kurs.todo.dto.TodoResponse;
import pl.kurs.todo.exception.TodoNotFoundException;
import pl.kurs.todo.repository.TodoRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TodoServiceImplMockTest {

    @Mock
    TodoRepository todoRepository;

    @InjectMocks
    TodoServiceImpl todoService;


    @Test
    void shouldReturnDtoWhenTodoExists() {
        // arrange
        Todo todoFromRepository = new Todo(5L, "Mocked title", "Opis");
        when(todoRepository.findById(5L)).thenReturn(Optional.of(todoFromRepository));

        // act
        TodoResponse response = todoService.findById(5L);

        // assert
        assertThat(response.id()).isNotNull();
        assertThat(response.title()).isEqualTo("Mocked title");
    }

    @Test
    void shouldThrowWhenRepositoryReturnsEmpty() {
        when(todoRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.findById(999L))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void shouldSaveExactlyOnce() {
        CreateTodoRequest request = new CreateTodoRequest("title", "description");
        when(todoRepository.save(any(Todo.class))).thenReturn(new Todo(1L, "title", "description"));

        TodoResponse response = todoService.create(request);

        assertThat(response.id()).isEqualTo(1L);

        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    void shouldNotDeleteWhenTodoIsMissing() {
        when(todoRepository.existsById(anyLong())).thenReturn(false);
        when(todoRepository.find(anyLong(), eq("123"))).thenReturn("123");

        assertThatThrownBy(() -> todoService.delete(99L))
                .isInstanceOf(TodoNotFoundException.class);

        verify(todoRepository, never()).deleteById(anyLong());
        verifyNoMoreInteractions(todoRepository);
    }

    // matchery - nie mieszamy matcherow z wartosciami, albo jedno albo drugie, a jak zalezy nam na wartosci to uzywamy eq()
    // anyBoolean, contains(), startsWith()


}
