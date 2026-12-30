package pl.kurs.todo.service;

import org.junit.jupiter.api.*;
import pl.kurs.todo.dto.CreateTodoRequest;
import pl.kurs.todo.dto.TodoResponse;
import pl.kurs.todo.exception.TodoNotFoundException;
import pl.kurs.todo.exception.ValidationException;
import pl.kurs.todo.repository.InMemoryTodoRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class TodoServiceImplTest {

    @BeforeAll // raz przed wszystkimi testami w klasie
    static void setupClass() {
        System.out.println("start klasy testowej");
    }

    @AfterAll // raz po wszystkich testach w klasie
    static void tearDownClass() {
        System.out.println("koniec klasy testowej");
    }

    private TodoService service;

    @BeforeEach // przed kazdym testem - swiezy stan
    void setUp() {
        service = new TodoServiceImpl(new InMemoryTodoRepository());
    }

    @AfterEach // po kazdym tescie - sprzatanie
    void tearDown() {
        service = new TodoServiceImpl(new InMemoryTodoRepository());
    }



    // AAA
    // Arrange - przygotowanie danych i stanu
    // Act - jedno wywolanie testowanej metody
    // Assert - sprawdzenie wyniku


    // Given-When-Then
    // Given - przygotowanie danych i stanu
    // When - jedno wywolanie testowanej metody
    // Then - sprawdzenie wyniku
    @Test
    @DisplayName("create() add identifier and save the title")
    void shouldAssignIdAndKeepTitle() {
        // arrange
        CreateTodoRequest request = new CreateTodoRequest("title", "description");

        // act
        TodoResponse response = service.create(request);

        // assert
        assertThat(response).isNotNull();
        assertThat(response.id()).isNotNull().isPositive();
        assertThat(response.title()).isEqualTo("title");
        assertThat(response.description()).isEqualTo("description");
        assertThat(response.completed()).isFalse();
        assertThat(response.createdAt()).isNotNull();


        // tekst
        String name = "Anna Nowak";
        assertThat(name)
                .isNotBlank()
                .startsWith("Anna")
                .endsWith("Nowak")
                .hasSize(10)
                .isEqualToIgnoringCase("anna nowak");

        // liczby
        double price = 49.99;
        assertThat(price)
                .isPositive()
                .isGreaterThan(10.0)
                .isCloseTo(50.0, within(0.1));


        // kolekcje
        List<String> items = List.of("java", "python", "c++");
        assertThat(items)
                .hasSize(3)
                .contains("java", "python")
                .doesNotContain("c")
                .containsExactly("java", "python", "c++")
                .containsExactlyInAnyOrder("python", "java", "c++")
                .anyMatch(s -> s.startsWith("j"))
                .noneMatch(String::isEmpty);

        // optional
        assertThat(Optional.of("value"))
                .isPresent()
                .hasValue("value");

        assertThat(Optional.empty()).isEmpty();


        // cale obiekty
        assertThat(response)
                .usingRecursiveComparison()
                .ignoringFields("id", "createdAt")
                .isEqualTo(new TodoResponse(null, "title", "description", false, null, null));
    }

    @Test
    void shouldThrowWhenTodoNotFound() {
        // given/when
        TodoNotFoundException exception = assertThrows(
                TodoNotFoundException.class,
                () -> service.findById(999L)
        );

        // then
        assertThat(exception.getMessage().contains("999"));
    }

    @Test
    void shouldThrowWhenTitleIsBlank() {
        assertThatThrownBy(() -> service.create(new CreateTodoRequest(" ", "description")))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Title");
    }

    @Test
    void shouldNotThrowForValidRequest() {
        assertThatNoException()
                .isThrownBy(() -> service.create(new CreateTodoRequest("Title", "description")));
    }



}
