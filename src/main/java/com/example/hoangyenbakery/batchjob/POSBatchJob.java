package com.example.hoangyenbakery.batchjob;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.repository.BranchRepository;
import com.example.hoangyenbakery.repository.CustomerRepository;
import com.example.hoangyenbakery.repository.ShiftRepository;
import com.example.hoangyenbakery.service.OrderService;
import com.example.hoangyenbakery.service.ShiftService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static com.example.hoangyenbakery.entity.enums.MemberLevel.*;

@AllArgsConstructor
@Slf4j
@Component
public class POSBatchJob {
    private final OrderService orderService;
    private final CustomerRepository customerRepository;
    private final BranchRepository branchRepository;
    private final ShiftRepository shiftRepository;
    private final ShiftService shiftService;

//    @Scheduled(cron = "${batch-job.afternoon-shift}")
//    @Scheduled(cron = "${batch-job.every-minute}")
    public void printOrderToday() {
//        log.info("===== Starting POS Batch Job: printOrderToday() =====");
//
//        ServiceResult<List<Order>> result = orderService.getOrdersByDoneToday();
//
//        if (result.getData() == null || result.getData().isEmpty()) {
//            log.info("No DONE orders today.");
//        } else {
//            log.info("DONE orders today: {}", result.getData().size());
//            result.getData().forEach(order ->
//                    log.info("Order ID: {}, Total: {}, Created: {}",
//                            order.getOrderId(), order.getTotalAmount(), order.getCreatedAt())
//            );
//        }
//
//        log.info("===== POS Batch Job Finished =====");
    }

    @Scheduled(cron = "0 30 */2 * * *")
    public void updateMemberLevel(){
        log.info("===== Starting POS Batch Job: updateMemberLevel() =====");
        List<Customer> customers = customerRepository.findAll();

        for (Customer customer : customers) {
            int points = customer.getLoyaltyPoints();
            String newLevel = calculateMemberLevel(points);

            if (!newLevel.equals(customer.getMemberLevel())) {
                log.info("Updating level for customer {}: {} → {}",
                        customer.getCustomerId(),
                        customer.getMemberLevel(),
                        newLevel
                );

                customer.setMemberLevel(newLevel);
                customer.setUpdatedAt(LocalDateTime.now());
            }
        }

        customerRepository.saveAll(customers);
        log.info("===== Finished POS Batch Job: updateMemberLevel() =====");
    }

    private String calculateMemberLevel(int points) {
        if (points >= 1000) return String.valueOf(DIAMOND);
        if (points >= 500)  return String.valueOf(GOLD);
        if (points >= 200)  return String.valueOf(SILVER);
        return String.valueOf(STANDARD);
    }

    @Scheduled(cron = "0 0 19 ? * SUN")
    @Transactional
    public void autoCreateWeeklyShifts() {

        LocalDate nextMonday = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        LocalDate nextSunday = nextMonday.plusDays(6);

        log.info("⏰ Start auto create shifts for NEXT week: {} - {}", nextMonday, nextSunday);

        branchRepository.findAll().forEach(branch -> {

            boolean exists = shiftRepository.existsShiftInWeek(
                    branch.getBranchId(),
                    nextMonday,
                    nextSunday
            );

            if (exists) {
                log.info("⚠ Branch {} already has shifts for next week", branch.getBranchId());
                return;
            }

            shiftService.createWeeklyShifts(
                    branch.getBranchId(),
                    nextMonday,
                    "SYSTEM"
            );

            log.info("✅ Created weekly shifts for branch {}", branch.getBranchId());
        });
    }
}
