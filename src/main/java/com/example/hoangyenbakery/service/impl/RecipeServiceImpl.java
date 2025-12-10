package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.CreateRecipeReq;
import com.example.hoangyenbakery.entity.dto.request.CreateRecipeSubReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateRecipeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateRecipeSubReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.ApprovalBeanName;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import com.example.hoangyenbakery.entity.enums.RecipeStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.repository.RecipeDetailRepository;
import com.example.hoangyenbakery.repository.RecipeRepository;
import com.example.hoangyenbakery.service.MaterialCodeService;
import com.example.hoangyenbakery.service.ProductCodeService;
import com.example.hoangyenbakery.service.RecipeService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final ProductCodeService productCodeService;
    private final RecipeDetailRepository recipeDetailRepository;
    private final MaterialCodeService materialCodeService;
    private final GeneralService generalService;
    private final ApproveMatrixService approveMatrixService;

    @Override
    public ServiceResult<Page<Recipe>> findAllRecipes(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("recipeId").descending());
        Page<Recipe> recipes = recipeRepository.findByIsDeletedFalseAndStatus(RecipeStatus.ACTIVE.toString(),pageable);

        return ServiceResult.success(recipes, "Get All Recipes Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByRecipeId(Long recipeId) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndRecipeId(recipeId)
                .orElseThrow(() -> new NotFound("Recipe Not Found"));
        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByProductCode(String productCode) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndProductCodeAndStatus(productCode,RecipeStatus.ACTIVE.toString())
                .orElseThrow(() -> new NotFound("Recipe Not Found"));
        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByName(String name) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndNameAndStatus(name,RecipeStatus.ACTIVE.toString())
                .orElseThrow(() -> new NotFound("Recipe Not Found"));
        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByRecipeCode(String recipeCode) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndRecipeCodeAndStatus(recipeCode,RecipeStatus.ACTIVE.toString())
                .orElseThrow(() -> new NotFound("Recipe Not Found"));

        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Transactional
    @Override
    public ServiceResult<Recipe> createRecipe(CreateRecipeReq recipeReq) {
        ProductCode productCode = productCodeService.findByProductCode(recipeReq.getProductCode()).getData();

        Recipe newRecipe = Recipe.builder()
                .productCode(productCode.getProductCode())
                .name(recipeReq.getName())
                .batchSize(recipeReq.getBatchSize())
                .recipeCode(generalService.generateRecipeCode())
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .status(RecipeStatus.PENDING.toString())
                .build();
        recipeRepository.save(newRecipe);

        List<CreateRecipeSubReq> listRecipeDetails = recipeReq.getSubReqs();
        List<RecipeDetail> recipeDetails = new ArrayList<>();
        for (CreateRecipeSubReq createRecipeSubReq : listRecipeDetails) {
            MaterialCode materialCode = materialCodeService.findByMaterialCode(createRecipeSubReq.getMaterialCode()).getData();
            RecipeDetail recipeDetail = RecipeDetail.builder()
                    .recipeId(newRecipe.getRecipeId())
                    .materialCode(materialCode.getMaterialCode())
                    .quantityRequired(createRecipeSubReq.getQuantityRequired())
                    .unit(createRecipeSubReq.getUnit())
                    .createdAt(LocalDateTime.now())
                    .isDeleted(false)
                    .build();

            recipeDetails.add(recipeDetail);
        }
        recipeDetailRepository.saveAll(recipeDetails);

        Applications application = Applications.builder()
                .applicationCode(generalService.generateApplicationCode())
                .applicationName("Tạo mới công thức sản xuất")
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .requestingDepartment(ModuleCode.PRODUCTION_STAFF_TO_MANAGER.name())
                .entityId(newRecipe.getRecipeId())
                .entityName("com.example.hoangyenbakery.repository.RecipeRepository")
                .entityCode(newRecipe.getRecipeCode())
                .beanName(ApprovalBeanName.CREATE_RECIPE.toString())
                .build();

        approveMatrixService.createRequest(application,
                ModuleCode.PRODUCTION_STAFF_TO_MANAGER,
                ApprovalBeanName.CREATE_RECIPE);

        return ServiceResult.success(newRecipe, "Create Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> updateRecipe(Long recipeId, UpdateRecipeReq recipe) {

        ServiceResult<Recipe> serviceResult = findByRecipeId(recipeId);
        Recipe recipeExist = serviceResult.getData();

        // copy recipe
        Recipe recipeCopy = new Recipe();
        BeanUtils.copyProperties(recipeExist, recipeCopy,"recipeId");
        recipeCopy.setName(recipe.getName());
        recipeCopy.setUpdatedAt(LocalDateTime.now());
        recipeCopy.setBatchSize(recipe.getBatchSize());
        recipeCopy.setStatus(RecipeStatus.PENDING.toString());
        recipeCopy.setRefCode(recipeId);
        recipeCopy.setRecipeCode(generalService.generateRecipeCode());
        recipeRepository.save(recipeCopy);

        List<UpdateRecipeSubReq> existingReqs = recipe.getSubReqs().stream()
                .filter(r -> r.getRecipeDetailId() != null)
                .toList();

        List<UpdateRecipeSubReq> newReqs = recipe.getSubReqs().stream()
                .filter(r -> r.getRecipeDetailId() == null)
                .toList();

        List<Long> detailIds = existingReqs.stream()
                .map(UpdateRecipeSubReq::getRecipeDetailId)
                .toList();

        List<RecipeDetail> existingDetails =
                recipeDetailRepository.findByIsDeletedIsFalseAndRecipeDetailIdIn(detailIds);

        // Map cho update
        Map<Long, UpdateRecipeSubReq> reqMap = existingReqs.stream()
                .collect(Collectors.toMap(UpdateRecipeSubReq::getRecipeDetailId, r -> r));

        List<RecipeDetail> listSave = new ArrayList<>();

        for (RecipeDetail old : existingDetails) {
            UpdateRecipeSubReq reqItem = reqMap.get(old.getRecipeDetailId());
            MaterialCode materialCode = materialCodeService
                    .findByMaterialCode(reqItem.getMaterialCode())
                    .getData();

            RecipeDetail copy = new RecipeDetail();
            BeanUtils.copyProperties(old, copy, "recipeDetailId");

            copy.setMaterialCode(materialCode.getMaterialCode());
            copy.setQuantityRequired(reqItem.getQuantityRequired());
            copy.setUnit(reqItem.getUnit());
            copy.setRecipeId(recipeCopy.getRecipeId());

            listSave.add(copy);
        }

        for (UpdateRecipeSubReq reqItem : newReqs) {
            MaterialCode materialCode = materialCodeService
                    .findByMaterialCode(reqItem.getMaterialCode())
                    .getData();

            RecipeDetail newDetail = new RecipeDetail();
            newDetail.setRecipeId(recipeCopy.getRecipeId());
            newDetail.setMaterialCode(materialCode.getMaterialCode());
            newDetail.setQuantityRequired(reqItem.getQuantityRequired());
            newDetail.setUnit(reqItem.getUnit());
            newDetail.setIsDeleted(false);

            listSave.add(newDetail);
        }

        recipeDetailRepository.saveAll(listSave);

        // Tạo request phê duyệt
        Applications application = Applications.builder()
                .applicationCode(generalService.generateApplicationCode())
                .applicationName("Cập nhật công thức sản xuất")
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .requestingDepartment(ModuleCode.PRODUCTION_STAFF_TO_MANAGER.name())
                .entityId(recipeCopy.getRecipeId())
                .entityName("com.example.hoangyenbakery.repository.RecipeRepository")
                .entityCode(recipeCopy.getRecipeCode())
                .beanName(ApprovalBeanName.UPDATE_RECIPE.toString())
                .build();

        approveMatrixService.createRequest(application,
                ModuleCode.PRODUCTION_STAFF_TO_MANAGER,
                ApprovalBeanName.UPDATE_RECIPE);

        return serviceResult.success(recipeCopy, "Update Recipe Successfully");
    }

    @Override
    public ServiceResult<String> deleteRecipe(Long recipeId) {
        ServiceResult<Recipe> serviceResult = findByRecipeId(recipeId);

        Recipe recipeExist = serviceResult.getData();

        recipeExist.setIsDeleted(true);

        recipeRepository.save(recipeExist);
        return ServiceResult.deleteSuccess("Delete Recipe Successfully");
    }
}
