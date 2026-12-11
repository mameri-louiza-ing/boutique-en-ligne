package com.boutique.notification_service.repository;
import com.boutique.notification_service.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    boolean existsByOrderIdAndType(Long orderId, NotificationType type);
    List<Notification> findAllByOrderByIdDesc();
    List<Notification> findByCustomerIdOrderByIdDesc(Long customerId);
    List<Notification> findByOrderIdOrderByIdDesc(Long orderId);
}