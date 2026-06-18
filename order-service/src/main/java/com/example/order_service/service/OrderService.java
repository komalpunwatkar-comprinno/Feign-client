package com.example.order_service.service;

import com.example.order_service.client.BookClient;
import com.example.order_service.client.MemberClient;
import com.example.order_service.dto.Book;
import com.example.order_service.dto.Member;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MemberClient memberClient;
    private final BookClient bookClient;

    public OrderService(OrderRepository orderRepository,
                        MemberClient memberClient,
                        BookClient bookClient) {
        this.orderRepository = orderRepository;
        this.memberClient = memberClient;
        this.bookClient = bookClient;
    }

    public Order placeOrder(OrderRequest request) {



        Order order = new Order();

        order.setMemberId(request.getMemberId());
        order.setBookId(request.getBookId());
        order.setStatus("PENDING");

        order = orderRepository.save(order);

        boolean bookReserved = false;

        try {

            Member member =
                    memberClient.getMemberById(
                            request.getMemberId());

            if(member == null){
                throw new RuntimeException("Member not found");
            }

            bookClient.reserveBook(
                    request.getBookId());

            bookReserved = true;

            order.setStatus("SUCCESS");

            return orderRepository.save(order);

        } catch (Exception ex) {

            if(bookReserved){

                bookClient.restoreBook(
                        request.getBookId());
            }

            order.setStatus("CANCELLED");

            return orderRepository.save(order);
        }
    }
}
