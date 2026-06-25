package cz.cvut.fit.tjv_semestral.services;

import cz.cvut.fit.tjv_semestral.domain.Order;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.repository.OrderRepository;
import cz.cvut.fit.tjv_semestral.repository.ProductRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService implements OrderServiceInterface {

    @Autowired
    public OrderRepository orderRepository;

    @Autowired
    public ProductRepository productRepository;

    @Override
    public int getTotal(Long id) {
        Optional<Order> order =  orderRepository.findById(id);
        if ( order.isEmpty() ) {
            throw new IllegalArgumentException("Order not found");
        }

        int total = 0;
        for ( Product product : order.get().getProducts() ) {
            total += product.getBasePrice();
        }
        return total;
    }

    @Override
    public void finishOrder(Long id) {
        Optional<Order> order =  orderRepository.findById(id);
        if ( order.isEmpty() ) {
            throw new IllegalArgumentException("Order not found");
        }

        Order orderN = order.get();
        orderN.setStatus("finished");
        orderRepository.save( orderN );
    }

    @Override
    public void addItem(Long orderID, Long itemID) {
        Optional<Order> order =  orderRepository.findById(orderID);
        Optional<Product> product = productRepository.findById(itemID);

        if ( order.isEmpty() || product.isEmpty() ) {
            throw new IllegalArgumentException("Order or product not found");
        }

        if ( order.get().getProducts().contains(product.get()) ){
            throw new EntityExistsException("Product already in Order");
        }
        Order orderN = order.get();
        orderN.setSum(orderN.getSum() + product.get().getBasePrice());
        orderN.getProducts().add(product.get());
        orderRepository.save( orderN );
    }

    @Override
    public void deleteItemFromOrder(Long orderID, Long itemID) {
        Optional<Order> order =  orderRepository.findById(orderID);
        Optional<Product> product = productRepository.findById(itemID);

        if ( order.isEmpty() || product.isEmpty() ) {
            throw new IllegalArgumentException("Order or product not found");
        }
        if ( !order.get().getProducts().contains(product.get()) ){
            throw new EntityNotFoundException("Product not in Order");
        }
        order.get().getProducts().remove(product.get());
        order.get().setSum(order.get().getSum() - product.get().getBasePrice());
        orderRepository.save( order.get() );
    }

    @Override
    public Long getNewOrderID() {
        Order newOrder = orderRepository.save(new Order());
        return newOrder.getId();
    }

    @Override
    public Order getOrderByID(Long id) {
        Optional<Order> order =  orderRepository.findById(id);
        if ( order.isEmpty() ) {
            throw new IllegalArgumentException("Order not found");
        }
        return order.get();
    }

    @Override
    public List<Order> getAllOrdersBeforeDate(LocalDate date) {
        return orderRepository.findByDateBefore(date);
    }

    @Override
    public void deleteItem(Order order){
        orderRepository.delete(order);
    }
}
