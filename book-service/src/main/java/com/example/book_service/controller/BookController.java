package com.example.book_service.controller;

import com.example.book_service.model.Book;
import com.example.book_service.repository.BookRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    @Value("${server.port}")
    private String port;

    private final BookRepository repository;

    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    // Get all books
    @GetMapping
    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    private static final Logger log =
            LoggerFactory.getLogger(BookController.class);

    @PutMapping("/reserve/{id}")
    public Book reserveBook(@PathVariable Long id) {

        Book book = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Book not found"));

        if(book.getQuantity() <= 0){
            throw new RuntimeException("Out of stock");
        }

        book.setQuantity(book.getQuantity() - 1);

        return repository.save(book);
    }


    @PutMapping("/restore/{id}")
    public Book restoreBook(@PathVariable Long id) {

        Book book = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Book not found"));

        book.setQuantity(book.getQuantity() + 1);

        return repository.save(book);
    }


    // Get book by id
    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        log.info("Book endpoint called");

        Book book = repository.findById(id).orElse(null);

        if(book != null){
            book.setInstancePort(port);
        }

        return book;
    }

    // Add book
    @PostMapping
    public Book addBook(@RequestBody Book book) {
        return repository.save(book);
    }

    // Delete book
    @DeleteMapping("/{id}")
    public String deleteBook(@PathVariable Long id) {
        repository.deleteById(id);
        return "Book deleted successfully";
    }
}
