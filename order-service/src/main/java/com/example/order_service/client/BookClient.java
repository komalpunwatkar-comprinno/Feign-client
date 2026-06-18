package com.example.order_service.client;

import com.example.order_service.dto.Book;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "BOOK-SERVICE")
public interface BookClient {

    @GetMapping("/books/{id}")
    Book getBookById(@PathVariable("id") Long id);

    @PutMapping("/books/reserve/{id}")
    Book reserveBook(@PathVariable("id") Long id);

    @PutMapping("/books/restore/{id}")
    Book restoreBook(@PathVariable("id") Long id);
}