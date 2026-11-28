package com.omnistock.order.service;

import com.omnistock.order.dto.CreateOrderRequest;
import com.omnistock.order.dto.InventoryResponse;
import com.omnistock.order.dto.OrderItemRequest;
import com.omnistock.order.dto.OrderResponse;
import com.omnistock.order.dto.ProductResponse;
import com.omnistock.order.dto.ReserveStockRequest;
import com.omnistock.order.entity.Order;
import com.omnistock.order.entity.OrderItem;
import com.omnistock.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestClient restClient;

    public OrderService(
            OrderRepository orderRepository,
            RestClient restClient) {

        this.orderRepository = orderRepository;
        this.restClient = restClient;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        if (request.getUsername() == null ||
                request.getUsername().isBlank()) {

            throw new IllegalArgumentException(
                    "Username is required"
            );
        }

        if (request.getItems() == null ||
                request.getItems().isEmpty()) {

            throw new IllegalArgumentException(
                    "Order must contain at least one item"
            );
        }

        Order order = new Order();

        order.setOrderNumber(
                "ORD-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase()
        );

        order.setUsername(request.getUsername());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {

            // -----------------------------------------
            // 1. Validate request
            // -----------------------------------------

            if (itemRequest.getProductId() == null) {
                throw new IllegalArgumentException(
                        "Product ID is required"
                );
            }

            if (itemRequest.getWarehouseId() == null) {
                throw new IllegalArgumentException(
                        "Warehouse ID is required"
                );
            }

            if (itemRequest.getQuantity() == null ||
                    itemRequest.getQuantity() <= 0) {

                throw new IllegalArgumentException(
                        "Quantity must be greater than zero"
                );
            }

            // -----------------------------------------
            // 2. Get product from Product Service
            // -----------------------------------------

            ProductResponse product = restClient
                    .get()
                    .uri(
                            "http://localhost:8082/api/products/{id}",
                            itemRequest.getProductId()
                    )
                    .retrieve()
                    .body(ProductResponse.class);

            if (product == null) {
                throw new IllegalArgumentException(
                        "Product not found"
                );
            }

            if (Boolean.FALSE.equals(product.getActive())) {
                throw new IllegalArgumentException(
                        "Product is not active"
                );
            }

            // -----------------------------------------
            // 3. Get inventory from Inventory Service
            // -----------------------------------------

            InventoryResponse inventory = restClient
                    .get()
                    .uri(
                            "http://localhost:8083/api/inventory/{productId}/{warehouseId}",
                            itemRequest.getProductId(),
                            itemRequest.getWarehouseId()
                    )
                    .retrieve()
                    .body(InventoryResponse.class);

            if (inventory == null) {
                throw new IllegalArgumentException(
                        "Inventory not found for product and warehouse"
                );
            }

            int availableQuantity =
                    inventory.getQuantity()
                            - inventory.getReservedQuantity();

            // -----------------------------------------
            // 4. Check available stock
            // -----------------------------------------

            if (availableQuantity < itemRequest.getQuantity()) {

                throw new IllegalArgumentException(
                        "Insufficient stock. Available quantity: "
                                + availableQuantity
                );
            }

            // -----------------------------------------
            // 5. Reserve stock
            // -----------------------------------------

            ReserveStockRequest reserveRequest =
                    new ReserveStockRequest(
                            itemRequest.getQuantity()
                    );

            restClient
                    .post()
                    .uri(
                            "http://localhost:8083/api/inventory/{productId}/{warehouseId}/reserve",
                            itemRequest.getProductId(),
                            itemRequest.getWarehouseId()
                    )
                    .body(reserveRequest)
                    .retrieve()
                    .body(InventoryResponse.class);

            // -----------------------------------------
            // 6. Calculate price
            // -----------------------------------------

            BigDecimal unitPrice = product.getPrice();

            BigDecimal subtotal =
                    unitPrice.multiply(
                            BigDecimal.valueOf(
                                    itemRequest.getQuantity()
                            )
                    );

            // -----------------------------------------
            // 7. Create order item
            // -----------------------------------------

            OrderItem orderItem = new OrderItem();

            orderItem.setProductId(
                    itemRequest.getProductId()
            );

            orderItem.setWarehouseId(
                    itemRequest.getWarehouseId()
            );

            orderItem.setQuantity(
                    itemRequest.getQuantity()
            );

            orderItem.setUnitPrice(unitPrice);

            orderItem.setSubtotal(subtotal);

            order.addItem(orderItem);

            totalAmount =
                    totalAmount.add(subtotal);
        }

        // -----------------------------------------
        // 8. Save order
        // -----------------------------------------

        order.setTotalAmount(totalAmount);

        Order savedOrder =
                orderRepository.save(order);

        return new OrderResponse(savedOrder);
    }

    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(OrderResponse::new)
                .collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long id) {

        Order order =
                orderRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                )
                        );

        return new OrderResponse(order);
    }

    public OrderResponse getOrderByNumber(
            String orderNumber) {

        Order order =
                orderRepository
                        .findByOrderNumber(orderNumber)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                )
                        );

        return new OrderResponse(order);
    }
}