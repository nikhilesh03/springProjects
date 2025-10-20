package library.controller;

import library.dto.BorrowedBookRequest;
import library.model.Books;
import library.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/listBooks")
    public List<Books> listBooks() {
        return bookService.listBooks();
    }

    @PostMapping("/borrowBooks")
    public ResponseEntity<String> borrowBooks(@RequestBody BorrowedBookRequest borrowedBookRequest) {
        try {
            bookService.borrowBooks(borrowedBookRequest);
            return ResponseEntity.ok("Book borrowed successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }

    @PostMapping("/returnBooks")
    public ResponseEntity<String> returnBooks(@RequestBody BorrowedBookRequest borrowedBookRequest) {
        try {
            bookService.returnBooks(borrowedBookRequest);
            return ResponseEntity.ok("Book borrowed successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }

    }
}
