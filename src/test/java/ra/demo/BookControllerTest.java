package ra.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ra.demo.advice.BookControllerAdvice;
import ra.demo.controller.BookController;
import ra.demo.exception.BookNotFound;
import ra.demo.model.entity.Book;
import ra.demo.service.BookService;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bookController)
                .setControllerAdvice(new BookControllerAdvice())
                .build();
    }

    @Test
    void getBooks_returnList() throws Exception {
        List<Book> books = Arrays.asList(
                Book.builder().id(1L).title("A").author("AA").category("C1").quantity(1).build(),
                Book.builder().id(2L).title("B").author("BB").category("C2").quantity(2).build()
        );
        when(bookService.getBooks()).thenReturn(books);

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));
    }

    @Test
    void getBookById_found() throws Exception {
        Book book = Book.builder().id(1L).title("A").author("AA").category("C1").quantity(1).build();
        when(bookService.getBookById(1L)).thenReturn(book);

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("A"));
    }

    @Test
    void getBookById_notFound() throws Exception {
        when(bookService.getBookById(1L)).thenThrow(new BookNotFound("Không tồn tại sách có mã 1"));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isNotFound());
    }
}
