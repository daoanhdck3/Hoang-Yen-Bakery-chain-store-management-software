package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.CreateNewAccDTO;
import com.example.hoangyenbakery.entity.dto.request.other.UpdateUom;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NoPermissionException;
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
}
