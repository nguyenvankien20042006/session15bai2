package com.example.bai2.service;

import com.example.bai2.model.Order;
import com.example.bai2.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void cancelOrder(Long orderId) throws RuntimeException {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            // Ném ngoại lệ để controller xử lý
            throw new RuntimeException("Đơn hàng không tồn tại");
        }
        if (order.getStatus().equals("PROCESSING")) {
            throw new RuntimeException("Đơn hàng đang được giao");
        }
        orderRepository.cancelOrder(orderId);
    }
}
