package com.atharv.trading.service;

import com.atharv.trading.domain.OrderType;
import com.atharv.trading.model.Coin;
import com.atharv.trading.model.Order;
import com.atharv.trading.model.OrderItem;
import com.atharv.trading.model.User;

import java.util.List;

public interface OrderService {

    Order createOrder(User user, OrderItem orderItem, OrderType orderType);

    Order getOrderById(Long orderId) throws Exception;

    List<Order> getAllOrdersOfUser(Long userId,String OrderType,String OrderStatus);

    Order processOrder(Coin coin, double quantity, OrderType orderType, User user) throws Exception;

}
