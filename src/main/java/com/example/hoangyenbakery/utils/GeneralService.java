package com.example.hoangyenbakery.utils;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.Branch;
import com.example.hoangyenbakery.entity.UomConversion;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.enums.ProductionShift;
import com.example.hoangyenbakery.entity.enums.UOM;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@AllArgsConstructor
public class GeneralService {
    @PersistenceContext
    private final EntityManager entityManager;
    private final UserRepository userRepository;
    private final UomConversionRepository uomConversionRepository;
    private final PreOrderRepository preOrderRepository;
    private final ApplicationsRepository applicationsRepository;
    private final BranchRepository branchRepository;

    public String generateEmployeeCode(String prefix) {
        String sequenceName = switch (prefix.toUpperCase()) {
            case "WH" -> "seq_employee_wh";
            case "POS" -> "seq_employee_pos";
            case "PO" -> "seq_employee_po";
            default -> throw new IllegalArgumentException("Invalid prefix: " + prefix);
        };

        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('" + sequenceName + "')")
                .getSingleResult()).longValue();

        return prefix + String.format("%06d", nextVal);
    }

    public User getCurrentUser(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetails user = (UserDetails) auth.getPrincipal();

        return userRepository.findByUsername(user.getUsername()).orElseThrow(() -> new NotFound("Get User from token is invalid"));
    }
    public BigDecimal convertUom(UOM base, UOM target, BigDecimal baseConvert) {
        UomConversion rate = uomConversionRepository.findByBaseUomAndTargetUom(base.toString(),target.toString());
        return baseConvert.multiply(rate.getConversionRate());
    }

    public String generateNextPreOrderNumber(){
        Long nextVal = preOrderRepository.getNextPreorderSeq();

        return String.format("PREORDER%06d", nextVal);
    }

    public String generatePlanCode(LocalDate planDate, ProductionShift productionShift){
        if (ProductionShift.AM.equals(productionShift)){
            return "PL-"+ planDate +"-AM";
        }else{
            return "PL-"+ planDate+"-PM";
        }
    }

    public ProductionShift getProductionShift(LocalTime shipTime){
        LocalTime noon = LocalTime.NOON;
        if (shipTime.isBefore(noon)){
            return ProductionShift.AM;
        }else return ProductionShift.PM;
    }

    public String generateSupCode(){
        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('seq_sup_code')")
                .getSingleResult()).longValue();

        return "SUP" + String.format("%03d", nextVal);
    }

    public String generateMaterialCode(){
        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('seq_material_code')")
                .getSingleResult()).longValue();

        return "MAT" + String.format("%03d", nextVal);
    }

    public String generateProductCode(){
        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('seq_product_code')")
                .getSingleResult()).longValue();

        return "CAKE" + String.format("%05d", nextVal);
    }

    public String generateRecipeCode(){
        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('seq_recipe_code')")
                .getSingleResult()).longValue();

        return "RC" + String.format("%04d", nextVal);
    }
    public String generateApplicationCode(){
        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('application_code_seq')")
                .getSingleResult()).longValue();

        return "AP" + String.format("%06d", nextVal);
    }
    public String generatePOCode(){
        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('seq_po_code')")
                .getSingleResult()).longValue();

        return "PO" + String.format("%06d", nextVal);
    }
    public String generateProductSendCode(){
        Long nextVal = ((Number) entityManager
                .createNativeQuery("SELECT nextval('seq_product_send_code')")
                .getSingleResult()).longValue();

        return "SEND" + String.format("%06d", nextVal);
    }

    public Applications getApplication(Long id){
        return applicationsRepository.findById(id).orElseThrow(() -> new NotFound("Application Not Found"));
    }
    public Applications getApplicationsByPlanId(Long planId){
        return applicationsRepository.findByPlanId(planId).orElseThrow(() -> new NotFound("Application Not Found"));
    }
    public User getUserFromId(Long userId){
        return userRepository.findById(userId).orElseThrow(() -> new NotFound("User not found"));
    }
    public User getWHManager(){
        return userRepository.findById(12L).orElseThrow(() -> new NotFound("User not found"));
    }
    public String getBranchName(Long branchId){
        Branch branch = branchRepository.findById(branchId).orElseThrow(() -> new NotFound("Branch not found"));
        return branch.getBranchName();
    }
}
