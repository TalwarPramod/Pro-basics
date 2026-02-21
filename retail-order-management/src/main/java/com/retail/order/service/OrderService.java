package com.retail.order.service;

import com.retail.order.entity.Order;
import com.retail.order.model.OrderFood;
import com.retail.order.repository.OrderRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface OrderService {


    public List<Order> getAllOrders();

    public Optional<Order> getOrderById(Long id);

    public Order createOrder(OrderFood order);
}
