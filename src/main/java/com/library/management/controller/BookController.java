package com.library.management.controller;

import com.library.management.dto.BookRequest;
import com.library.management.entity.Book;
import com.library.management.service.BookService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // ADMIN / LIBRARIAN
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    @PostMapping
    public Book addBook(@RequestBody @Valid BookRequest request) {
        return bookService.addBook(request);
    }

    // ADMIN / LIBRARIAN
    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    @PostMapping("/{bookId}/copies")
    public String addCopies(@PathVariable Long bookId,
                            @RequestParam int count) {

        bookService.addBookCopies(bookId, count);
        return "Book copies added successfully";
    }

    // ALL AUTHENTICATED USERS
    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }
}
