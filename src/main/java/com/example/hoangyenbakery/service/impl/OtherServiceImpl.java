package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.CreateNewAccDTO;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateMinOfStockForMaterialReq;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateMinOfStockForProductReq;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateMinOfStockSubForProductReq;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateUom;
import com.example.hoangyenbakery.entity.dto.response.BranchDTO;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.BranchStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.OtherService;
import com.example.hoangyenbakery.utils.GeneralService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OtherServiceImpl implements OtherService {
    @Autowired
    private UomConversionRepository uomConversionRepository;
    @Autowired
    private GeneralService generalService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private ApprovalMatrixRepository aMatrixRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private InventoryThresholdRepository inventoryThresholdRepository;
    @Autowired
    private BranchRepository branchRepository;
    @Autowired
    private WarehouseRepository warehouseRepository;

    @Override
    public ServiceResult<UomConversion> updateUom(Long uomId, UpdateUom newRate) {
        UomConversion uomConversion = uomConversionRepository.findById(uomId).orElseThrow(() -> new NotFound("Not Found Uom conversion"));

        uomConversion.setConversionRate(newRate.getNewRate());
        uomConversionRepository.save(uomConversion);
        return ServiceResult.success(uomConversion, "Uom conversion successful");
    }

    @Override
    public ServiceResult<Boolean> deleteUom(Long uomId) {
        UomConversion uomConversion = uomConversionRepository.findById(uomId).orElseThrow(() -> new NotFound("Not Found Uom conversion"));

        uomConversionRepository.delete(uomConversion);
        return ServiceResult.success(true, "Uom conversion Deleted successfully");
    }

    @Transactional
    @Override
    public ServiceResult<CreateNewAccDTO> createNewAcc(CreateNewAccDTO createNewAccDTO) {
        User isAdmin = generalService.getCurrentUser();
        User user = new User();

        if (createNewAccDTO.getUserName() != null) {
            if (!userRepository.existsUserByUsername(createNewAccDTO.getUserName())) {
                user.setUsername(createNewAccDTO.getUserName());
            } else throw new ResourceExistException("Username already exists");
        } else throw new RequestNullException("Username is required");

        user.setPasswordHash(passwordEncoder.encode(createNewAccDTO.getPassword()));

        user.setEmail(createNewAccDTO.getEmail());
        Roles role = roleRepository.findById(createNewAccDTO.getRoleId()).orElseThrow(() -> new RequestNullException("Role not found"));
        user.getRoles().add(role);

        userRepository.save(user);

        String prefix = "POS";
        boolean canApprove = false;
        Long moduleId = null;
        switch (role.getName()) {
            case "POSSTAFF":
                prefix = "POS";
                break;
            case "BRANCHMANAGER":
                prefix = "POS";
                canApprove = true;
                moduleId = 1L;
                break;
            case "PRODUCTIONSTAFF":
                prefix = "PO";
                break;
            case "PRODUCTIONMANAGER":
                prefix = "PO";
                canApprove = true;
                moduleId = 2L;
                break;
            case "WHSTAFFHQ":
                prefix = "WH";
                break;
            case "WHMANAGERHQ":
                prefix = "WH";
                canApprove = true;
                moduleId = 3L;
                break;
            case "WHMANAGER":
                prefix = "POS";
                canApprove = true;
                moduleId = 1L;
                break;

        }
        //tạo employee
        Employee employee = Employee.builder()
                .employeeCode(generalService.generateEmployeeCode(prefix))
                .fullName(createNewAccDTO.getFullName())
                .position(role.getDescription())
                .department(role.getDescription())
                .startDate(LocalDate.now())
                .endDate(createNewAccDTO.getEndDate())
                .isCurrent(true)
                .createdDate(LocalDateTime.now())
                .createdBy(isAdmin.getUsername())
                .userId(user.getId())
                .build();
        employeeRepository.save(employee);

        //tạo ma trận phê duyêt cho tài khoản mới
        if (canApprove && moduleId != null) {
            ApprovalMatrix approvalMatrix = ApprovalMatrix.builder()
                    .moduleId(moduleId)
                    .levelId(moduleId)//levelId hiện đang config trong db giống với moduleId
                    .userId(user.getId())
                    .canApprove(canApprove)
                    .canView(canApprove)
                    .build();

            aMatrixRepository.save(approvalMatrix);
        }
        return ServiceResult.success(createNewAccDTO, "Successfully created new acc");
    }

    //nếu isUpdateAllWarehouse == false thì duyệt for cho tất cả bản ghi trong list
    //nếu == true thì lấy ra bản ghi đầu và cập nhật cho tất cả chi nhánh
    @Override
    public ServiceResult<UpdateMinOfStockForProductReq> updateMinOfStockForProduct(UpdateMinOfStockForProductReq updateMinOfStockForProductReq) {
        List<InventoryThreshold> list = new ArrayList<InventoryThreshold>();
        if (updateMinOfStockForProductReq.getUpdateMinOfStockSubReqList().size()>0) {
            if (updateMinOfStockForProductReq.isUpdateAllWarehouse() == false) {
                for (UpdateMinOfStockSubForProductReq u : updateMinOfStockForProductReq.getUpdateMinOfStockSubReqList()) {
                    InventoryThreshold inventoryThreshold = inventoryThresholdRepository
                            .findByProductIdandWarehouseId(u.getProductId()
                                    , u.getWarehouseId())
                            .orElseThrow(() -> new NotFound("Not Found Inventory Threshold"));
                    list.add(inventoryThreshold);
                }
            } else {
                if (updateMinOfStockForProductReq.getUpdateMinOfStockSubReqList().size() < 2) {
                    UpdateMinOfStockSubForProductReq updateMinOfStockSubReq = updateMinOfStockForProductReq.getUpdateMinOfStockSubReqList().get(0);

                    List<InventoryThreshold> thresholds =
                            inventoryThresholdRepository.findByProductId(updateMinOfStockSubReq.getProductId());

                    if (thresholds.isEmpty()) {
                        throw new NotFound("No InventoryThreshold found for product ID: " + updateMinOfStockSubReq.getProductId());
                    }

                    // Lấy danh sách ID để truyền vào query
                    List<Long> ids = thresholds.stream()
                            .map(InventoryThreshold::getId)
                            .toList();

                    // Gọi update query chỉ 1 lần
                    int updatedCount = inventoryThresholdRepository.updateWarningValueForProductByIds(
                            ids,
                            updateMinOfStockSubReq.getWarnningValue()
                    );

                    if (updatedCount == 0) {
                        throw new RequestNullException("No records were updated");
                    }
                }else throw new RequestNullException("update all need follow 1 record");
            }
            inventoryThresholdRepository.saveAll(list);
            return ServiceResult.success(updateMinOfStockForProductReq, "Successfully updated minimum stock for products");
        }else throw new RequestNullException("UpdateMinOfStockForProductReq is required");
    }

    @Override
    public ServiceResult<List<UpdateMinOfStockForMaterialReq>> updateMinOfStockForMaterial(List<UpdateMinOfStockForMaterialReq> updateMinOfStockForMaterialReq) {
        if (updateMinOfStockForMaterialReq == null || updateMinOfStockForMaterialReq.isEmpty()) {
            throw new RequestNullException("update all need follow 1 record");
        }

        // Lấy tất cả materialId từ request
        List<Long> materialIds = updateMinOfStockForMaterialReq.stream()
                .map(UpdateMinOfStockForMaterialReq::getMaterialId)
                .toList();

        // Lấy danh sách threshold tương ứng trong DB
        List<InventoryThreshold> thresholds = inventoryThresholdRepository.findByMaterialIdIn(materialIds);

        if (thresholds.isEmpty()) {
            throw new NotFound("No InventoryThreshold found");
        }

        // Dùng Map để tra nhanh theo materialId
        Map<Long, UpdateMinOfStockForMaterialReq> reqMap = updateMinOfStockForMaterialReq.stream()
                .collect(Collectors.toMap(UpdateMinOfStockForMaterialReq::getMaterialId, req -> req));

        // Cập nhật các bản ghi trong DB
        for (InventoryThreshold inventoryThreshold : thresholds) {
            UpdateMinOfStockForMaterialReq req = reqMap.get(inventoryThreshold.getMaterialId());
            if (req != null) {
                inventoryThreshold.setWarnningValue(req.getWarnningValue());
                inventoryThreshold.setDescription(req.getDescription());
            }
        }

        inventoryThresholdRepository.saveAll(thresholds);

        return ServiceResult.success(updateMinOfStockForMaterialReq,"updated minimum stock for materials");
    }

    //TODO: làm quản lý các chi nhánh lấy ra branch -> warehouse và lấy ra employee của chi nhánh đó
    @Override
    public ServiceResult<List<BranchDTO>> getAllBranches() {
        List<BranchDTO> resList = new ArrayList<>();

        List<Branch> branches = branchRepository.findByStatus(BranchStatus.ACTIVE.toString());

        branches.forEach(branch -> {
            Warehouse warehouse = warehouseRepository.findByBranchId(branch.getBranchId());
            List<Employee> employeeList = employeeRepository.findByBranchId(branch.getBranchId());

            BranchDTO allBranchRes = new BranchDTO();
            allBranchRes.setBranch(branch);
            allBranchRes.setWarehouse(warehouse);
            allBranchRes.setEmployees(employeeList);
            resList.add(allBranchRes);
        });

        return ServiceResult.success(resList,"Successfully retrieved all employees");
    }

    @Transactional
    @Override
    public ServiceResult<BranchDTO> updateAllBranch(long branchId,BranchDTO branchDTO) {
        Branch branch = branchRepository.findByBranchId(branchId)
                .orElseThrow(() -> new NotFound("Branch not found"));

        branch.setBranchName(branchDTO.getBranch().getBranchName());
        branch.setPhone(branchDTO.getBranch().getPhone());
        branch.setAddress(branchDTO.getBranch().getAddress());
        branch.setUpdatedAt(LocalDateTime.now());

        Warehouse warehouseDto = branchDTO.getWarehouse();

        Warehouse warehouse = warehouseRepository.findByBranchId(branch.getBranchId());
        warehouse.setWarehouseCode(warehouseDto.getWarehouseCode());
        warehouse.setWarehouseName(warehouseDto.getWarehouseName());
        warehouse.setLocation(warehouseDto.getLocation());
        warehouse.setStartDate(warehouseDto.getStartDate());
        warehouse.setEndDate(warehouseDto.getEndDate());
        warehouse.setModifiedBy(generalService.getCurrentUser().getUsername());
        warehouse.setModifiedDate(LocalDateTime.now());
        warehouseRepository.save(warehouse);

        return ServiceResult.success(branchDTO,"Successfully updated branch");
        //TODO: chưa có nghiệp vụ cho đoạn update branch thì employee điều chuyển như nào
        //chỗ này làm một api riêng cho update employee
    }
}
