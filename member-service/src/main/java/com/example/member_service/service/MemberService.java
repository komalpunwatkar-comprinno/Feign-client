package com.example.member_service.service;

import com.example.member_service.client.BookClient;
import com.example.member_service.dto.Book;

import com.example.member_service.*;
import com.example.member_service.entity.Member;
import com.example.member_service.repository.MemberRepository;
import org.springframework.stereotype.Service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class MemberService {
    private final MemberRepository memberRepository;
    private final BookClient bookClient;



    public MemberService(MemberRepository memberRepository, BookClient bookClient) {
        this.memberRepository = memberRepository;
        this.bookClient = bookClient;
    }

    public Member addMember(Member member) {
        return memberRepository.save(member);
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Object bookFallback(Long memberId, Exception ex) {

        Member member = memberRepository.findById(memberId).orElse(null);

        Book book = new Book();
        book.setId(0L);
        book.setTitle("Book Service Unavailable");
        book.setAuthor("Fallback Response");

        return new Object() {
            public final Member m = member;
            public final Book b = book;
        };
    }

    private static final Logger log =
            LoggerFactory.getLogger(MemberService.class);


    @CircuitBreaker(
            name = "bookService",
            fallbackMethod = "bookFallback"
    )
    public Object getMemberWithBook(Long memberId) {
        log.info("Before calling Book Service");
        Member member = memberRepository.findById(memberId).orElse(null);

        if (member == null) {
            return "Member not found";
        }

        var book = bookClient.getBookById(member.getBookId());

        return new Object() {
            public final Member m = member;
            public final Object b = book;
        };
    }
}
