package com.re.ss15_b.service;

import com.re.ss15_b.entity.Order;
import com.re.ss15_b.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public Page<Order> getOrders(
            Long userId,
            int page,
            int size,
            String status,
            String sortBy,
            String direction
    ) {

        if (page < 0) {
            page = 0;
        }

        List<String> validSortFields = List.of(
                "createdAt",
                "totalPrice"
        );

        if (!validSortFields.contains(sortBy)) {
            sortBy = "createdAt";
        }

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Order> orderPage;

        if (status != null && !status.equalsIgnoreCase("ALL")) {
            orderPage = orderRepository.findByUserIdAndStatus(
                    userId,
                    status,
                    pageable
            );
        } else {
            orderPage = orderRepository.findByUserId(
                    userId,
                    pageable
            );
        }

        if (page >= orderPage.getTotalPages()
                && orderPage.getTotalPages() > 0) {

            pageable = PageRequest.of(
                    orderPage.getTotalPages() - 1,
                    size,
                    sort
            );

            if (status != null && !status.equalsIgnoreCase("ALL")) {
                orderPage = orderRepository.findByUserIdAndStatus(
                        userId,
                        status,
                        pageable
                );
            } else {
                orderPage = orderRepository.findByUserId(
                        userId,
                        pageable
                );
            }
        }

        return orderPage;
    }
}
