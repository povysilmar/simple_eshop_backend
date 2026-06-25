package cz.cvut.fit.tjv_semestral.Controller;

import cz.cvut.fit.tjv_semestral.controller.OrderController;
import cz.cvut.fit.tjv_semestral.controller.dto.OrderDTO;
import cz.cvut.fit.tjv_semestral.domain.Order;
import cz.cvut.fit.tjv_semestral.domain.Product;
import cz.cvut.fit.tjv_semestral.services.OrderServiceInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderServiceInterface orderService;


    @BeforeEach
    void setup() {
        // Před každým testem
    }

    @Test
    void getTotal_ShouldReturn200_WhenOrderExists() throws Exception {
        Long orderId = 1L;
        when(orderService.getTotal(orderId)).thenReturn(150);

        mockMvc.perform(get("/order/total/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(content().string("150"));
    }

    @Test
    void getTotal_ShouldReturn404_WhenOrderNotFound() throws Exception {
        Long orderId = 1L;
        when(orderService.getTotal(orderId)).thenThrow(new RuntimeException("Order not found"));

        mockMvc.perform(get("/order/total/{id}", orderId))
                .andExpect(status().isNotFound());
    }

    @Test
    void finishOrder_ShouldReturn200_WhenOrderExists() throws Exception {
        Long orderId = 1L;
        doNothing().when(orderService).finishOrder(orderId);

        mockMvc.perform(post("/order/{id}", orderId))
                .andExpect(status().isOk());
    }

    @Test
    void finishOrder_ShouldReturn404_WhenOrderNotFound() throws Exception {
        Long orderId = 1L;
        doThrow(new RuntimeException("Order not found")).when(orderService).finishOrder(orderId);

        mockMvc.perform(post("/order/{id}", orderId))
                .andExpect(status().isNotFound());
    }

    @Test
    void addItem_ShouldReturn200_WhenProductAdded() throws Exception {
        Long orderId = 1L;
        Long productId = 2L;
        doNothing().when(orderService).addItem(orderId, productId);

        mockMvc.perform(put("/order/{id}/{productID}", orderId, productId))
                .andExpect(status().isOk());
    }

    @Test
    void addItem_ShouldReturn409_WhenProductAlreadyAdded() throws Exception {
        Long orderId = 1L;
        Long productId = 2L;
        doThrow(new RuntimeException("Product already in Order")).when(orderService).addItem(orderId, productId);

        mockMvc.perform(put("/order/{id}/{productID}", orderId, productId))
                .andExpect(status().isConflict());
    }

    @Test
    void getNewOrderID_ShouldReturn200_WhenNewOrderIDFetched() throws Exception {
        Long newOrderId = 10L;
        when(orderService.getNewOrderID()).thenReturn(newOrderId);

        mockMvc.perform(get("/order/new"))
                .andExpect(status().isOk())
                .andExpect(content().string("10"));
    }

    @Test
    void getOrder_ShouldReturn200_WhenOrderExists() throws Exception {
        Long orderId = 1L;
        OrderDTO orderDTO = new OrderDTO();
        when(orderService.getOrderByID(orderId)).thenReturn(new Order());

        mockMvc.perform(get("/order/{id}", orderId))
                .andExpect(status().isOk());
    }

    @Test
    void getOrder_ShouldReturn404_WhenOrderNotFound() throws Exception {
        Long orderId = 1L;
        when(orderService.getOrderByID(orderId)).thenThrow(new RuntimeException("Order not found"));

        mockMvc.perform(get("/order/{id}", orderId))
                .andExpect(status().isNotFound());
    }

    @Test
    void checkOrderNumber_ShouldReturnTrue_WhenOrderExists() throws Exception {
        Long orderId = 1L;
        when(orderService.getOrderByID(orderId)).thenReturn(new Order());

        mockMvc.perform(get("/order/check/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void checkOrderNumber_ShouldReturnFalse_WhenOrderNotExists() throws Exception {
        Long orderId = 1L;
        when(orderService.getOrderByID(orderId)).thenThrow(new RuntimeException("Order not found"));

        mockMvc.perform(get("/order/check/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void cleanEmptyOrders_ShouldReturn200_WhenOrdersAreDeleted() throws Exception {
        LocalDate date = LocalDate.now().minusDays(1);
        Order order = new Order();
        order.setDate(date.minusDays(1));
        ArrayList<Order> orders = new ArrayList<>();
        orders.add(order);

        when(orderService.getAllOrdersBeforeDate(date)).thenReturn(orders);
        doNothing().when(orderService).deleteItem(order);

        mockMvc.perform(delete("/order/{date}", date))
                .andExpect(status().isOk());
    }

    @Test
    void cleanEmptyOrders_ShouldReturn204_WhenNoOrdersToDelete() throws Exception {
        LocalDate date = LocalDate.now().minusDays(1);
        when(orderService.getAllOrdersBeforeDate(date)).thenReturn(List.of());

        mockMvc.perform(delete("/order/{date}", date))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteItem_ShouldReturn200_WhenItemDeleted() throws Exception {
        Long orderId = 1L;
        Long productId = 2L;
        doNothing().when(orderService).deleteItemFromOrder(orderId, productId);

        mockMvc.perform(delete("/order/{orderId}/delete/{productId}", orderId, productId))
                .andExpect(status().isOk());
    }

    @Test
    void deleteItem_ShouldReturn500_WhenInternalErrorOccurs() throws Exception {
        Long orderId = 1L;
        Long productId = 2L;
        doThrow(new RuntimeException("Internal server error")).when(orderService).deleteItemFromOrder(orderId, productId);

        mockMvc.perform(delete("/order/{orderId}/delete/{productId}", orderId, productId))
                .andExpect(status().isInternalServerError());
    }
}
