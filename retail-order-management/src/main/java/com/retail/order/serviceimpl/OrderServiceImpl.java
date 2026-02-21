package com.retail.order.serviceimpl;

import com.retail.order.entity.Order;
import com.retail.order.model.OrderFood;
import com.retail.order.repository.OrderRepository;
import com.retail.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    public List<Order> getAllOrders() {
        System.out.println("Fetching all orders");
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Order createOrder(OrderFood order) {
        Order newOrder = new Order();
        newOrder.setName(order.getOrderName());
        newOrder.setType(order.getOrderType());
        newOrder.setCompleted(order.isCompleted());
        newOrder.setStatus(order.getOrderStatus());
        newOrder.setOrderedDate(LocalDate.now());
        newOrder.setTotalPayment(order.getTotalPayment());
        newOrder.setGst(order.getTotalPayment().multiply(BigDecimal.valueOf(0.15)));
        newOrder.setFood(order.getFood());
        return orderRepository.save(newOrder);
    }
}
