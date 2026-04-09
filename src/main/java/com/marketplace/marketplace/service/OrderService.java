package com.marketplace.marketplace.service;

import com.marketplace.marketplace.entity.*;
import com.marketplace.marketplace.repository.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final KafkaProducerService kafkaProducerService;
    private final SimpMessagingTemplate messagingTemplate; // WebSocket yayıncısı

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                        CartRepository cartRepository,
                        UserRepository userRepository, KafkaProducerService kafkaProducerService,
                        SimpMessagingTemplate messagingTemplate) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.kafkaProducerService = kafkaProducerService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public Order checkout(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Sepet bulunamadı veya boş"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Sepetiniz boş, sipariş oluşturulamaz.");
        }

        Order order = new Order();
        order.setUser(user);
        
        // Ara toplam hesaplama
        double total = cart.getItems().stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
        order.setTotal(total);

        // Siparişi kaydet (ID oluşması için)
        order = orderRepository.save(order);

        // Sepetteki her ürünü sipariş kalemine dönüştür
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setPrice(cartItem.getProduct().getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItemRepository.save(orderItem);
        }

        // Sepeti boşalt
        cart.getItems().clear();
        cartRepository.save(cart);

        // Kafka Üzerinden Olay Fırlat (Event Driven)
        String kafkaMessage = "{\"orderId\":" + order.getId() + ", \"user\":\"" + userEmail + "\", \"total\":" + total + "}";
        kafkaProducerService.sendMessage("order-events", kafkaMessage);

        return order;
    }

    public List<Order> getUserOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
        return orderRepository.findByUserId(user.getId());
    }

    // Admin sipariş durumunu günceller → WebSocket ile kullanıcıya anlık bildirir
    @Transactional
    public Order updateOrderStatus(Long orderId, String newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Sipariş bulunamadı: " + orderId));

        order.setStatus(newStatus);
        order = orderRepository.save(order);

        // WebSocket: "/topic/orders/{id}" kanalına durum güncellemesi yayınla
        String payload = "{\"orderId\":" + orderId + ",\"status\":\"" + newStatus + "\"}";
        messagingTemplate.convertAndSend("/topic/orders/" + orderId, payload);
        System.out.println("📡 [WebSocket] Sipariş güncellendi → " + payload);

        return order;
    }
}
