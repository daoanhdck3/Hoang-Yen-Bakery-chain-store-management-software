package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Employee;
import com.example.hoangyenbakery.entity.Shift;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.dto.request.shift.AddEmployeeToShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.CloseShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.CreateShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.UpdateShiftRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.ShiftService;

import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static com.example.hoangyenbakery.entity.enums.ShiftStatus.*;

@Service
@RequiredArgsConstructor
public class ShiftServiceImpl implements ShiftService {

    private final ShiftRepository shiftRepository;
    private final EmployeeRepository employeeRepository;
    private final OrderRepository orderRepository;
    private final PreOrderRepository preOrderRepository;
    private final GeneralService generalService;
    private final PaymentTransactionRepository transactionRepository;

    @Override
    public ServiceResult<?> getWeeklyShifts() {

        User currentUser = generalService.getCurrentUser();

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isBranchManager = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_BRANCHMANAGER"));


        // Ngày hiện tại
        LocalDate today = LocalDate.now();

        // Thứ 2 của tuần hiện tại
        LocalDate monday = today.with(DayOfWeek.MONDAY);

        // Chủ nhật của tuần hiện tại
        LocalDate sunday = monday.plusDays(6);

        if (isBranchManager) return ServiceResult.success(
                shiftRepository.findShiftsInWeek(
                        currentUser.getBranchId(),
                        monday,
                        sunday
                ),
                "Get shift success"
        );
        else return ServiceResult.success(
                shiftRepository.findShiftsInWeekStaff(
                        currentUser.getBranchId(),
                        monday,
                        sunday
                ),
                "Get shift success"
        );
    }


    @Transactional
    public ServiceResult<?> addEmployeeToShifts(List<AddEmployeeToShiftRequest> requests) {

        if (requests == null || requests.isEmpty()) {
            throw new ResourceNotFoundException("Requests is null or empty");
        }

        User currentUser = generalService.getCurrentUser();
        List<Shift> shifts = new ArrayList<>();

        for (AddEmployeeToShiftRequest req : requests) {

            Shift shift = shiftRepository
                    .findAllByShiftIdAndIsDeletedFalse(req.getShiftId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Shift not found: " + req.getShiftId())
                    );

            if (shift.getEmployeeId() != null) {
                throw new BadRequestException(
                        "Shift " + shift.getShiftId() + " already has employee"
                );
            }

            if (shift.getEndTimeReal() != null) {
                throw new BadRequestException(
                        "Shift " + shift.getShiftId() + " already ended"
                );
            }

            Employee employee = employeeRepository
                    .findById(req.getEmployeeId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Employee not found: " + req.getEmployeeId())
                    );

            if (!employee.getBranchId().equals(currentUser.getBranchId())) {
                throw new BadRequestException("Employee does not belong to your branch");
            }

            shift.setEmployeeId(employee.getEmployeeId());
            shift.setBranchId(currentUser.getBranchId());
            shift.setNote(req.getNote());
            shift.setModifiedBy(currentUser.getUsername());
            shift.setUpdatedAt(LocalDateTime.now());

            shifts.add(shift);
        }

        shiftRepository.saveAll(shifts);

        return ServiceResult.success(
                true,
                "Gán nhân viên cho " + shifts.size() + " ca làm thành công"
        );
    }

    @Override
    @Transactional
    public ServiceResult<?> openShift(Long shiftId) {

        if (shiftId == null) {
            throw new BadRequestException("Shift id is null");
        }

        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isBranchManager = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_BRANCHMANAGER"));

        Shift shift;
        if (isBranchManager) {
            shift = shiftRepository.findById(shiftId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Shift not found: " + shiftId)
                    );
        } else {
            shift = shiftRepository.findByShiftIdAndEmployeeId(
                    shiftId,
                    employee.getEmployeeId()
            ).orElseThrow(() ->
                    new ResourceNotFoundException("Shift not found: " + shiftId)
            );
        }

        // Không mở lại ca đã mở
        if (shift.getStartTimeReal() != null) {
            throw new BadRequestException("Shift is already opened");
        }

        // Check đúng ngày
        if (!shift.getShiftDate().equals(LocalDate.now())) {
            throw new BadRequestException("Shift date is not today");
        }

        // Check còn ca nào chưa đóng không
        boolean hasOpeningShift = shiftRepository.existsOpeningShift(shift.getBranchId());
        if (hasOpeningShift) {
            throw new BadRequestException("There is another opening shift not closed yet");
        }

        // Check trùng thời gian real
        LocalDateTime now = LocalDateTime.now();
        boolean overlap = shiftRepository.existsOverlappingOpeningShift(
                shift.getBranchId(),
                shift.getShiftId(),
                now
        );

        if (overlap) {
            throw new BadRequestException("Shift time overlaps with another opening shift");
        }

        // 5️⃣ Open shift
        shift.setStartTimeReal(now);
        shift.setStatus(String.valueOf(OPENING));
        shift.setModifiedBy(currentUser.getUsername());
        shift.setUpdatedAt(now);

        shiftRepository.save(shift);

        return ServiceResult.success(shift, "Open shift successfully");
    }


    @Override
    @Transactional
    public ServiceResult<?> createMultipleShifts(List<CreateShiftRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new ResourceNotFoundException("Requests is null or empty");
        }

        List<Shift> shifts = new ArrayList<>();

        for (CreateShiftRequest req : requests) {

            // Check employee exists
            employeeRepository.findById(req.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getEmployeeId()));

            Shift shift = new Shift();
            shift.setShiftName(req.getShiftName());
            shift.setEmployeeId(req.getEmployeeId());
            shift.setBranchId(req.getBranchId());
            shift.setShiftDate(req.getShiftDate());
            shift.setStartTime(req.getStartTime());
            shift.setEndTime(req.getEndTime());
            shift.setNote(req.getNote());
            shift.setStatus(String.valueOf(NOT_STARTED));
            shift.setIsDeleted(false);
            shift.setCreatedAt(LocalDateTime.now());

            shifts.add(shift);
        }

        shiftRepository.saveAll(shifts);

        return ServiceResult.success(true, "Tạo " + shifts.size() + " ca làm thành công");
    }

    @Override
    @Transactional
    public ServiceResult<?> closeShift(CloseShiftRequest request) {

        if (request == null || request.getShiftId() == null) {
            throw new BadRequestException("Shift id is required");
        }

        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isBranchManager = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_BRANCHMANAGER"));

        Shift shift;
        if (isBranchManager) {
            shift = shiftRepository.findById(request.getShiftId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Shift not found: " + request.getShiftId())
                    );
        } else {
            shift = shiftRepository.findByShiftIdAndEmployeeId(
                    request.getShiftId(),
                    employee.getEmployeeId()
            ).orElseThrow(() ->
                    new ResourceNotFoundException("Shift not found: " + request.getShiftId())
            );
        }

        // Check đúng chi nhánh
        if (!shift.getBranchId().equals(employee.getBranchId())) {
            throw new BadRequestException("You cannot close shift of another branch");
        }

        // Check ca đã mở chưa
        if (shift.getStartTimeReal() == null) {
            throw new BadRequestException("Shift has not been opened yet");
        }

        // Không cho đóng ca đã đóng
        if (shift.getEndTimeReal() != null) {
            throw new BadRequestException("Shift already closed");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = shift.getStartTimeReal();

        // Close shift
        shift.setEndTimeReal(now);

        // --- Tổng tiền ---
        BigDecimal totalCashOrder =
                defaultZero(orderRepository.getTotalCashOrder(shift.getBranchId(), start, now));

        BigDecimal totalCashPreorderDeposit =
                defaultZero(preOrderRepository.getTotalCashPreorderDeposit(shift.getBranchId(), start, now));

        BigDecimal totalCashPreorderPaid =
                defaultZero(preOrderRepository.getTotalCashPreorderPaid(shift.getBranchId(), start, now));

        BigDecimal totalTransferOrder =
                defaultZero(orderRepository.getTotalTransferOrder(shift.getBranchId(), start, now));

        BigDecimal totalTransferPreorderDeposit =
                defaultZero(preOrderRepository.getTotalTransferPreorderDeposit(shift.getBranchId(), start, now));

        BigDecimal totalTransferPreorderPaid =
                defaultZero(preOrderRepository.getTotalTransferPreorderPaid(shift.getBranchId(), start, now));

        BigDecimal totalCash = totalCashOrder
                .add(totalCashPreorderDeposit)
                .add(totalCashPreorderPaid);

        BigDecimal totalTransfer = totalTransferOrder
                .add(totalTransferPreorderDeposit)
                .add(totalTransferPreorderPaid);

        shift.setTotalCash(totalCash);
        shift.setTotalTransfer(totalTransfer);

        // Đối soát tiền mặt
        shift.setStatus(String.valueOf(NOT_ENOUGH));

        if (request.getTotalCashReal() != null) {

            shift.setTotalCashReal(request.getTotalCashReal());
            if (request.getTotalCashReal().compareTo(totalCash) == 0) shift.setStatus(String.valueOf(ENOUGH));
            else shift.setStatus(String.valueOf(NOT_ENOUGH));
        }

        // Tổng đơn
        Integer totalOrders =
                orderRepository.countByTimeRange(shift.getBranchId(), start, now)
                        + preOrderRepository.countByTimeRange(shift.getBranchId(), start, now);

        shift.setTotalOrders(totalOrders);
        shift.setNote(request.getNote());
        shift.setUpdatedAt(now);
        shift.setModifiedBy(currentUser.getUsername());

        shiftRepository.save(shift);

        return ServiceResult.success(shift, "Close shift successfully");
    }

    @Override
    @Transactional
    public ServiceResult<?> completeShift(Long shiftId) {

        if (shiftId == null) {
            throw new BadRequestException("Shift id is required");
        }

        User currentUser = generalService.getCurrentUser();

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Shift not found: " + shiftId)
                );

        // Đúng chi nhánh
        if (!shift.getBranchId().equals(currentUser.getBranchId())) {
            throw new BadRequestException("You cannot complete shift of another branch");
        }

        // Không complete 2 lần
        if (String.valueOf(COMPLETED).equals(shift.getStatus())) {
            throw new BadRequestException("Shift already completed");
        }

        // Phải đã open
        if (shift.getStartTimeReal() == null) {
            throw new BadRequestException("Shift has not been opened");
        }

        // Phải đã close
        if (shift.getEndTimeReal() == null) {
            throw new BadRequestException("Shift has not been closed");
        }

        // COMPLETE
        shift.setStatus(String.valueOf(COMPLETED));
        shift.setUpdatedAt(LocalDateTime.now());
        shift.setModifiedBy(currentUser.getUsername());

        shiftRepository.save(shift);

        return ServiceResult.success(shift, "Shift completed successfully");
    }


    @Override
    @Transactional
    public ServiceResult<?> updateMultipleShifts(List<UpdateShiftRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new ResourceNotFoundException("Requests is null or empty");
        }

        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        List<Shift> updatedShifts = new ArrayList<>();

        for (UpdateShiftRequest req : requests) {

            Shift shift = shiftRepository.findById(req.getShiftId())
                    .orElseThrow(() -> new ResourceNotFoundException("Shift not found: " + req.getShiftId()));

            // --- Cập nhật thông tin cơ bản ---
            shift.setShiftName(req.getShiftName());
            shift.setEmployeeId(employee.getEmployeeId());
            shift.setBranchId(employee.getBranchId());
            shift.setShiftDate(req.getShiftDate());
            shift.setStartTime(req.getStartTime());
            shift.setEndTime(req.getEndTime());
            List<Shift> overlappingReal = shiftRepository.findOverlappingShiftsReal(
                    req.getShiftDate(),
                    req.getStartTimeReal(),
                    req.getEndTimeReal(),
                    employee.getBranchId(),
                    req.getShiftId()
            );
            if (!overlappingReal.isEmpty()) {
                throw new BadRequestException("Real time is overlapping another shift");
            }
            shift.setStartTimeReal(req.getStartTimeReal());
            shift.setEndTimeReal(req.getEndTimeReal());
            // --- Tính tổng tiền theo thời gian ---
            LocalDateTime start = req.getStartTimeReal();
            LocalDateTime end = req.getEndTimeReal();

            BigDecimal totalCashOrder =
                    defaultZero(orderRepository.getTotalCashOrder(currentUser.getBranchId(), start, end));

            BigDecimal totalCashPreorderDeposit =
                    defaultZero(preOrderRepository.getTotalCashPreorderDeposit(currentUser.getBranchId(), start, end));

            BigDecimal totalCashPreorderPaid =
                    defaultZero(preOrderRepository.getTotalCashPreorderPaid(currentUser.getBranchId(), start, end));

            BigDecimal totalTransferOrder =
                    defaultZero(orderRepository.getTotalTransferOrder(currentUser.getBranchId(), start, end));

            BigDecimal totalTransferPreorderDeposit =
                    defaultZero(preOrderRepository.getTotalTransferPreorderDeposit(currentUser.getBranchId(), start, end));

            BigDecimal totalTransferPreorderPaid =
                    defaultZero(preOrderRepository.getTotalTransferPreorderPaid(currentUser.getBranchId(), start, end));

            // --- Tổng tiền ---
            BigDecimal totalCash = totalCashOrder
                    .add(totalCashPreorderDeposit)
                    .add(totalCashPreorderPaid);

            BigDecimal totalTransfer = totalTransferOrder
                    .add(totalTransferPreorderDeposit)
                    .add(totalTransferPreorderPaid);

            shift.setTotalCash(totalCash);
            shift.setTotalTransfer(totalTransfer);

            shift.setStatus(String.valueOf(NOT_ENOUGH));

            if (req.getTotalCashReal() != null
                    && req.getTotalCashReal().compareTo(totalCash) == 0) {

                shift.setTotalCashReal(req.getTotalCashReal());
                shift.setStatus(String.valueOf(ENOUGH));
            }

            Integer totalOrders =
                    orderRepository.countByTimeRange(currentUser.getBranchId(), start, end)
                            + preOrderRepository.countByTimeRange(currentUser.getBranchId(), start, end);

            shift.setTotalOrders(totalOrders);
            shift.setNote(req.getNote());
            shift.setUpdatedAt(LocalDateTime.now());
            shift.setModifiedBy(currentUser.getUsername());

            updatedShifts.add(shift);
        }

        shiftRepository.saveAll(updatedShifts);

        return ServiceResult.success(updatedShifts,"Updated shifts successfully");
    }

    /** Tránh null pointer khi DB trả về null */
    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    /**
     * Get all shifts (paged)
     */
    @Override
    public ServiceResult<Page<ShiftResponse>> findAllShift(Pageable pageable) {
        return ServiceResult.success(shiftRepository.findAllShift(pageable), "Find shift successfully");
    }

    /**
     * Search shifts with conditions
     */
    @Override
    public ServiceResult<Page<ShiftResponse>> searchShifts(Long employeeId,
                                                           String shiftName,
                                                           Long branchId,
                                                           LocalDate startDate,
                                                           LocalDate endDate,
                                                           Pageable pageable) {

        // Normalize shiftName (avoid LIKE null)
        if (shiftName != null && shiftName.trim().isEmpty()) {
            shiftName = null;
        }

        Page<ShiftResponse> shiftResponses = shiftRepository.searchShifts(
                employeeId,
                shiftName,
                branchId,
                startDate,
                endDate,
                pageable
        );

        return ServiceResult.success(shiftResponses, "Find shift successfully");
    }

    /**
     * Get 1 shift by id
     */
    @Override
    public ServiceResult<ShiftResponse> getShiftById(Long shiftId) {

        ShiftResponse shift = shiftRepository.getShiftById(shiftId).orElseThrow(null);
        if (shift == null) {
            throw new ResourceNotFoundException("Shift with id " + shiftId + " not found");
        }
        return ServiceResult.success(shift, "Find shift successfully");
    }


    @Transactional
    public ServiceResult<?>  createWeeklyShifts(
            Long branchId,
            LocalDate anyDateInWeek,
            String createdBy
    ) {

        // Lấy thứ 2 của tuần
        LocalDate monday = anyDateInWeek.with(DayOfWeek.MONDAY);

        List<Shift> shifts = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate shiftDate = monday.plusDays(i);

            // ===== CA 1: 06:00 - 14:00 =====
            shifts.add(buildShift(
                    branchId,
                    shiftDate,
                    LocalTime.of(6, 0),
                    LocalTime.of(14, 0),
                    "Ca sáng",
                    createdBy
            ));

            // ===== CA 2: 14:00 - 22:00 =====
            shifts.add(buildShift(
                    branchId,
                    shiftDate,
                    LocalTime.of(14, 0),
                    LocalTime.of(22, 0),
                    "Ca chiều",
                    createdBy
            ));
        }

        return ServiceResult.success(
                shiftRepository.saveAll(shifts),
                "Find shift successfully");
    }

    private Shift buildShift(
            Long branchId,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            String shiftName,
            String createdBy
    ) {
        Shift shift = new Shift();
        shift.setBranchId(branchId);
        shift.setShiftDate(date);
        shift.setShiftName(shiftName);
        shift.setStartTime(LocalDateTime.of(date, start));
        shift.setEndTime(LocalDateTime.of(date, end));
        shift.setCreatedBy(createdBy);
        shift.setCreatedAt(LocalDateTime.now());
        shift.setStatus(String.valueOf(NOT_STARTED));
        shift.setIsDeleted(false);
        return shift;
    }


    @Override
    public ServiceResult<ShiftResponse> getCurrentShift() {
        User currentUser = generalService.getCurrentUser();
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId());

        if (currentEmployee == null) {
            return ServiceResult.success(null, "User is not an employee");
        }
        Optional<Shift> shiftOpt = shiftRepository.findOpeningShift(currentUser.getBranchId());

        if (shiftOpt.isPresent()) {
            Shift shift = shiftOpt.get();

            if (shift.getEmployeeId() != null && shift.getEmployeeId().equals(currentEmployee.getEmployeeId())) {
                return ServiceResult.success(mapToResponse(shift), "Found active shift for current employee");
            }

            return ServiceResult.success(null, "Shift belongs to another employee");
        }
        return ServiceResult.success(null, "No active shift found");
    }

    private ShiftResponse mapToResponse(Shift shift) {
        ShiftResponse response = new ShiftResponse();

        response.setShiftId(shift.getShiftId());
        response.setShiftName(shift.getShiftName());
        response.setBranchId(shift.getBranchId());
        response.setShiftDate(shift.getShiftDate());
        response.setStartTime(shift.getStartTime());
        response.setEndTime(shift.getEndTime());
        response.setStartTimeReal(shift.getStartTimeReal());
        response.setEndTimeReal(shift.getEndTimeReal());

        response.setStatus(shift.getStatus());
        response.setTotalCash(shift.getTotalCash());
        response.setTotalCashReal(shift.getTotalCashReal());
        response.setTotalOrders(shift.getTotalOrders());

        response.setNote(shift.getNote());
        response.setEmployeeId(shift.getEmployeeId());


        return response;
    }

}
