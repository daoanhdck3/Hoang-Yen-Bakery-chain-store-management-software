package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.MaterialCode;
import com.example.hoangyenbakery.entity.ProductCode;
import com.example.hoangyenbakery.entity.Recipe;
import com.example.hoangyenbakery.entity.RecipeDetail;
import com.example.hoangyenbakery.entity.dto.request.CreateRecipeReq;
import com.example.hoangyenbakery.entity.dto.request.CreateRecipeSubReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateRecipeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateRecipeSubReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.RecipeDetailRepository;
import com.example.hoangyenbakery.repository.RecipeRepository;
import com.example.hoangyenbakery.service.MaterialCodeService;
import com.example.hoangyenbakery.service.ProductCodeService;
import com.example.hoangyenbakery.service.RecipeService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.AllArgsConstructor;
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

    @Override
    public ServiceResult<Page<Recipe>> findAllRecipes(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("recipeId").descending());
        Page<Recipe> recipes = recipeRepository.findByIsDeletedFalse(pageable);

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
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndProductCode(productCode)
                .orElseThrow(() -> new NotFound("Recipe Not Found"));
        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByName(String name) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndName(name)
                .orElseThrow(() -> new NotFound("Recipe Not Found"));
        return ServiceResult.success(recipe, "Get Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> findByRecipeCode(String recipeCode) {
        Recipe recipe = recipeRepository.findByIsDeletedFalseAndRecipeCode(recipeCode)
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

        return ServiceResult.success(newRecipe, "Create Recipe Successfully");
    }

    @Override
    public ServiceResult<Recipe> updateRecipe(Long recipeId, UpdateRecipeReq recipe) {
        ServiceResult<Recipe> serviceResult = findByRecipeId(recipeId);

        Recipe recipeExist = serviceResult.getData();

        recipeExist.setName(recipe.getName());
        recipeExist.setUpdatedAt(LocalDateTime.now());
        recipeExist.setBatchSize(recipe.getBatchSize());

        List<Long> recipedetailIds = recipe.getSubReqs().stream()
                .map(UpdateRecipeSubReq::getRecipeDetailId)
                .toList();

        List<RecipeDetail> recipeDetails = recipeDetailRepository.findByIsDeletedIsFalseAndRecipeDetailIdIn(recipedetailIds);

        Map<Long, UpdateRecipeSubReq> reqMap = recipe.getSubReqs().stream()
                .collect(Collectors.toMap(UpdateRecipeSubReq::getRecipeDetailId, r -> r));

        List<RecipeDetail> listSave = new ArrayList<>();
        for (RecipeDetail recipeDetail : recipeDetails) {
            UpdateRecipeSubReq recipeDetailReq = reqMap.get(recipeDetail.getRecipeDetailId());
            MaterialCode materialCode = materialCodeService.findByMaterialCode(recipeDetailReq.getMaterialCode()).getData();

            recipeDetail.setMaterialCode(materialCode.getMaterialCode());
            recipeDetail.setQuantityRequired(recipeDetailReq.getQuantityRequired());
            recipeDetail.setUnit(recipeDetailReq.getUnit());

            listSave.add(recipeDetail);
        }

        recipeRepository.save(recipeExist);
        recipeDetailRepository.saveAll(listSave);
        return serviceResult.success(recipeExist, "Update Recipe Successfully");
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
