package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.ProcessPlanSuccessReq;
import com.example.hoangyenbakery.entity.dto.request.productionplan.PlanDetailReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.impl.ProductionPlanDetailImpl;
import com.example.hoangyenbakery.utils.GeneralService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductionPlanDetailImplTest {

    @Mock private ProductionPlanRepository productionPlanRepository;
    @Mock private ProductionPlanDetailRepository productionPlanDetailRepository;
    @Mock private RecipeDetailRepository recipeDetailRepository;
    @Mock private MaterialRepository materialRepository;
    @Mock private MaterialForProductionRepository materialForProductionRepository;
    @Mock private MaterialCodeRepository materialCodeRepository;
    @Mock private RecipeService recipeService;
    @Mock private ProductCodeService productCodeService;
    @Mock private GeneralService generalService;
    @Mock private PreOrderDetailRepository preOrderDetailRepository;

    private ProductionPlanDetailImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ProductionPlanDetailImpl(
                productionPlanDetailRepository,
                productionPlanRepository,
                generalService,
                recipeDetailRepository,
                materialRepository,
                materialForProductionRepository,
                recipeService,
                productCodeService,
                materialCodeRepository,
                preOrderDetailRepository
        );
    }

    // =====================================================================================
    //  CREATE LIST PRODUCTION PLAN DETAIL - SUCCESS
    // =====================================================================================
    @Test
    void createListProductionPlanDetail_Success() {

        Long planId = 1L;

        ProductionPlan plan = new ProductionPlan();
        plan.setPlanId(planId);

        PlanDetailReq req = new PlanDetailReq();
        req.setProductCode("B01");
        req.setQuantity(15);
        req.setFromBranchId(1L);
        req.setPreorderId(99L);

        List<PlanDetailReq> reqList = List.of(req);

        Recipe recipe = new Recipe();
        recipe.setRecipeId(10L);
        recipe.setBatchSize(10);

        RecipeDetail rd = new RecipeDetail();
        rd.setRecipeId(10L);
        rd.setMaterialCode("M01");
        rd.setQuantityRequired(BigDecimal.valueOf(2));

        MaterialCode mc = new MaterialCode();
        mc.setMaterialCode("M01");
        mc.setMaterialName("Sugar");
        mc.setPrice(BigDecimal.TEN);
        mc.setUom("kg");

        ProductCode pc = new ProductCode();
        pc.setProductCode("B01");
        pc.setProductName("Bánh mì");

        User mockUser = new User();
        mockUser.setUsername("admin");

        when(productionPlanRepository.findByPlanId(planId)).thenReturn(Optional.of(plan));
        when(recipeService.findByProductCode("B01"))
                .thenReturn(ServiceResult.success(recipe, "OK"));
        when(productCodeService.findByProductCode("B01"))
                .thenReturn(ServiceResult.success(pc, "OK"));

        when(recipeDetailRepository.findByRecipeIdIn(Set.of(10L)))
                .thenReturn(List.of(rd));

        when(materialCodeRepository.findByMaterialCodeIn(Set.of("M01")))
                .thenReturn(List.of(mc));

        when(generalService.getCurrentUser()).thenReturn(mockUser);

        ServiceResult<List<ProductionPlanDetail>> result =
                service.createListProductionPlanDetail(planId, reqList);

        assertTrue(result.isSuccess());
        assertFalse(result.getData().isEmpty());

        verify(materialForProductionRepository, times(1)).saveAll(any());
        verify(productionPlanDetailRepository, times(1)).saveAll(any());
    }

    // =====================================================================================
    //  CREATE LIST PRODUCTION PLAN DETAIL - PLAN NOT FOUND
    // =====================================================================================
    @Test
    void createListProductionPlanDetail_PlanNotFound_ShouldThrow() {

        when(productionPlanRepository.findByPlanId(1L))
                .thenReturn(Optional.empty());

        assertThrows(NotFound.class,
                () -> service.createListProductionPlanDetail(1L, List.of()));
    }

    // =====================================================================================
    // VIEW DETAIL PRODUCTION PLAN
    // =====================================================================================
    @Test
    void viewDetailProductionPlan_Success() {

        List<ProductionPlanDetail> data = List.of(new ProductionPlanDetail());
        Page<ProductionPlanDetail> page = new PageImpl<>(data);

        when(productionPlanDetailRepository.findByPlanIdAndIsDeletedIsFalse(
                1L, PageRequest.of(0, 10)))
                .thenReturn(page);

        ServiceResult<Page<ProductionPlanDetail>> result =
                service.viewDetailProductionPlan(1L, 0, 10);

        assertTrue(result.isSuccess());
        assertEquals(1, result.getData().getTotalElements());
    }

    // =====================================================================================
    // PROCESS SUCCESS
    // =====================================================================================
    @Test
    void processSuccess_Success() {

        ProcessPlanSuccessReq req = new ProcessPlanSuccessReq();
        req.setPlanId(1L);
        req.setRealQuantity(Map.of(100L, 50));

        ProductionPlanDetail detail = new ProductionPlanDetail();
        detail.setPlanDetailId(100L);

        User u = new User();
        u.setUsername("admin");

        when(productionPlanDetailRepository.findByPlanId(1L))
                .thenReturn(List.of(detail));

        when(generalService.getCurrentUser()).thenReturn(u);

        ServiceResult<List<ProductionPlanDetail>> result =
                service.proccessSuccess(req);

        assertTrue(result.isSuccess());
        assertEquals(50, result.getData().get(0).getRealQuantity());

        verify(productionPlanDetailRepository, times(1)).saveAll(any());
    }

    // =====================================================================================
    // PROCESS SUCCESS - PLAN DETAIL EMPTY
    // =====================================================================================
    @Test
    void processSuccess_EmptyList_ShouldReturnEmpty() {

        ProcessPlanSuccessReq req = new ProcessPlanSuccessReq();
        req.setPlanId(1L);
        req.setRealQuantity(Map.of());

        when(productionPlanDetailRepository.findByPlanId(1L))
                .thenReturn(List.of());

        ServiceResult<List<ProductionPlanDetail>> result =
                service.proccessSuccess(req);

        assertTrue(result.isSuccess());
        assertEquals(0, result.getData().size());
    }
}
