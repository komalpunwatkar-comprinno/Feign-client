package com.example.order_service.client;

import com.example.order_service.dto.Member;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "MEMBER-SERVICE")
public interface MemberClient {

    @GetMapping("/members/{id}")
    Member getMemberById(@PathVariable("id") Long id);
}
