package com.polycafe.api.service;

import com.polycafe.api.entity.Order;
import com.polycafe.api.entity.OrderDetail;
import com.polycafe.api.entity.Product;
import com.polycafe.api.entity.Voucher;
import com.polycafe.api.repository.OrderRepository;
import com.polycafe.api.repository.ProductRepository;
import com.polycafe.api.repository.VoucherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final VoucherRepository voucherRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, VoucherRepository voucherRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.voucherRepository = voucherRepository;
    }

    // Người dùng xem đơn hàng của mình
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    // Admin xem tất cả đơn (kèm thông tin user, staff, sản phẩm)
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAllWithDetails();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + id));
    }

    // Helper: Hoàn trả tồn kho và lượt dùng voucher khi đơn bị hủy
    private void restoreStockAndVoucher(Order order) {
        // Hoàn trả tồn kho
        if (order.getOrderDetails() != null) {
            for (OrderDetail detail : order.getOrderDetails()) {
                Product product = detail.getProduct();
                if (product != null) {
                    product.setStockQuantity(product.getStockQuantity() + detail.getQuantity());
                    productRepository.save(product);
                }
            }
        }
        
        // Hoàn trả lượt dùng voucher
        if (order.getVoucherCode() != null && !order.getVoucherCode().isEmpty()) {
            voucherRepository.findByCodeIgnoreCaseAndIsActiveTrue(order.getVoucherCode())
                .ifPresent(v -> {
                    if (v.getUsedCount() > 0) {
                        v.setUsedCount(v.getUsedCount() - 1);
                        voucherRepository.save(v);
                    }
                });
        }
    }

    // Admin/KDS cập nhật trạng thái đơn hàng
    @Transactional
    public Order updateStatus(Long id, String newStatus) {
        Order order = getById(id);
        
        // Nếu chuyển sang CANCELLED, hoàn trả tồn kho và lượt dùng voucher
        if ("CANCELLED".equals(newStatus) && !"CANCELLED".equals(order.getStatus())) {
            restoreStockAndVoucher(order);
        }
        
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    // Tự động hủy đơn hàng READY quá 1 giờ
    @Transactional
    public void autoCancelExpiredOrders() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<Order> expiredOrders = orderRepository.findByStatusAndUpdatedAtBefore("READY", oneHourAgo);
        
        for (Order order : expiredOrders) {
            order.setStatus("CANCELLED");
            order.setNote(order.getNote() + " (Hệ thống tự động hủy do quá 1 giờ không nhận)");
            restoreStockAndVoucher(order);
            orderRepository.save(order);
            System.out.println(">>> [AUTO-CANCEL] Đơn hàng #" + order.getId() + " đã bị hủy do quá hạn.");
        }
    }

    // Khách hàng tự hủy đơn (Chỉ khi PENDING)
    @Transactional
    public Order cancelOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        
        // Kiểm tra đúng chủ đơn
        if (order.getUser() == null || !order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền hủy đơn hàng này.");
        }
        
        // Kiểm tra trạng thái - chỉ cho phép hủy khi PENDING
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("Đơn hàng đã được xử lý (Pha chế/Hoàn tất), không thể tự hủy.");
        }
        
        order.setStatus("CANCELLED");
        restoreStockAndVoucher(order);
        
        return orderRepository.save(order);
    }
}
