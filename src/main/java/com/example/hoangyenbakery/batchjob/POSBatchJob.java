package com.example.hoangyenbakery.batchjob;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.OrderService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@AllArgsConstructor
@Slf4j
@Component
public class POSBatchJob {
    private final OrderService orderService;

//    @Scheduled(cron = "${batch-job.afternoon-shift}")
    @Scheduled(cron = "${batch-job.every-minute}")
    public void printOrderToday() {
        log.info("===== Starting POS Batch Job: printOrderToday() =====");

        ServiceResult<List<Order>> result = orderService.getOrdersByDoneToday();

        if (result.getData() == null || result.getData().isEmpty()) {
            log.info("No DONE orders today.");
        } else {
            log.info("DONE orders today: {}", result.getData().size());
            result.getData().forEach(order ->
                    log.info("Order ID: {}, Total: {}, Created: {}",
                            order.getOrderId(), order.getTotalAmount(), order.getCreatedAt())
            );
        }

        log.info("===== POS Batch Job Finished =====");
    }
}
