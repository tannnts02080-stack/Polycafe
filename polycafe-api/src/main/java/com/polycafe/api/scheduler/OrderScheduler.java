package com.polycafe.api.scheduler;

import com.polycafe.api.service.OrderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderScheduler {

    private final OrderService orderService;

    public OrderScheduler(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Tự động quét và hủy các đơn hàng quá hạn (READY > 1 tiếng)
     * Chạy định kỳ mỗi 5 phút (300,000 milliseconds)
     */
    @Scheduled(fixedRate = 300000)
    public void scheduleAutoCancel() {
        orderService.autoCancelExpiredOrders();
    }
}
