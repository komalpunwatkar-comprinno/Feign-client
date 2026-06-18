package com.example.member_service.client;

import com.example.member_service.dto.Book;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "BOOK-SERVICE")
public interface BookClient {
    @GetMapping("/books/{id}")
    Book getBookById(@PathVariable("id") Long id);
}
