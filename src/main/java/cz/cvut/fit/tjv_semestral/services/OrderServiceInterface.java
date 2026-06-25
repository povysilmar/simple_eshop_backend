package cz.cvut.fit.tjv_semestral.services;

import cz.cvut.fit.tjv_semestral.domain.Order;

import java.time.LocalDate;
import java.util.List;

public interface OrderServiceInterface {

    int getTotal(Long id);

    void finishOrder(Long id);

    void addItem( Long orderID, Long itemID);

    Long getNewOrderID();

    Order getOrderByID(Long id );

    List<Order> getAllOrdersBeforeDate(LocalDate date);

    void deleteItem(Order order);

    void deleteItemFromOrder(Long orderID, Long itemID);

}
