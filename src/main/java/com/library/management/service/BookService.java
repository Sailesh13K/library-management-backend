package com.library.management.service;

import com.library.management.dto.BookRequest;
import com.library.management.entity.Book;
import com.library.management.entity.BookCopy;
import com.library.management.entity.CopyStatus;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.repository.BookCopyRepository;
import com.library.management.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;

    public BookService(BookRepository bookRepository, BookCopyRepository bookCopyRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    // ADD BOOK
    public Book addBook(BookRequest request) {

        Book book = Book.builder()
                .isbn(request.getIsbn())
                .title(request.getTitle())
                .author(request.getAuthor())
                .category(request.getCategory())
                .build();

        return bookRepository.save(book);
    }

    // ADD COPIES
    public void addBookCopies(Long bookId, int count) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        for (int i = 0; i < count; i++) {
            BookCopy copy = BookCopy.builder()
                    .book(book)
                    .status(CopyStatus.AVAILABLE)
                    .build();

            bookCopyRepository.save(copy);
        }
    }

    // LIST BOOKS
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
}
