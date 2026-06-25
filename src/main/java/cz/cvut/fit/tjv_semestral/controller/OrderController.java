package cz.cvut.fit.tjv_semestral.controller;

import cz.cvut.fit.tjv_semestral.controller.dto.OrderDTO;
import cz.cvut.fit.tjv_semestral.controller.dto.mapper.Mapper;
import cz.cvut.fit.tjv_semestral.domain.Order;
import cz.cvut.fit.tjv_semestral.services.OrderServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/order")
@Tag(name = "Orders", description = "API pro správu objednávek")
public class OrderController {

    @Autowired
    private OrderServiceInterface orderService;

    @Operation(summary = "Get the total price of an order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Total price fetched successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @GetMapping("/total/{id}")
    public ResponseEntity<Integer> getTotal(@PathVariable Long id) {
        try {
            int total = orderService.getTotal(id);
            return new ResponseEntity<>(total, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @Operation(summary = "Finish an order by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order finished successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PostMapping("/{id}")
    public ResponseEntity<Void> finishOrder(@PathVariable Long id) {
        try {
            orderService.finishOrder(id);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @Operation(summary = "Add a product to an order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product added successfully"),
            @ApiResponse(responseCode = "409", description = "Product already added"),
            @ApiResponse(responseCode = "500", description = "Internal server error - Product or Order no. not found")
    })
    @PutMapping("/{id}/{productID}")
    public ResponseEntity<Void> addItem(@PathVariable Long id, @PathVariable Long productID) {
        try {
            orderService.addItem(id, productID);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            if(Objects.equals(e.getMessage(), "Product already in Order"))
                {return new ResponseEntity<>(HttpStatus.CONFLICT);}
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Get a new order ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "New order ID fetched successfully")
    })
    @GetMapping("/new")
    public ResponseEntity<Long> getNewOrderID() {
        return new ResponseEntity<>(orderService.getNewOrderID(), HttpStatus.OK);
    }

    @Operation(summary = "Get details of an order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order fetched successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable Long id) {
        try {
            Order order = orderService.getOrderByID(id);
            return new ResponseEntity<>(Mapper.orderDOtoDTO(order), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @Operation(summary = "Check if an order exists by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order existence check successful")
    })
    @GetMapping("/check/{id}")
    public ResponseEntity<Boolean> checkOrderNumber(@PathVariable Long id) {
        try {
            orderService.getOrderByID(id);
            return new ResponseEntity<>(true, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(false, HttpStatus.OK);
        }
    }

    @Operation(summary = "Delete empty orders older then given date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders deleted"),
            @ApiResponse(responseCode = "204", description = "No orders to be deleted")
    })
    @DeleteMapping("/{date}")
    public ResponseEntity<Void> cleanEmptyOrders(@PathVariable LocalDate date) {
        List<Order> orders = orderService.getAllOrdersBeforeDate(date);
        if(orders.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        for(Order order : orders) {
            if(Objects.equals(order.getStatus(), "created") && (order.getProducts() == null || order.getProducts().isEmpty())){
                orderService.deleteItem(order);
            }
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/{orderId}/delete/{productId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long orderId, @PathVariable Long productId) {
        try{
            orderService.deleteItemFromOrder(orderId, productId);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch(Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
