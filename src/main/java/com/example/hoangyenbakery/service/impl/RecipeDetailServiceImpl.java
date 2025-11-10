package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.RecipeDetail;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.repository.RecipeDetailRepository;
import com.example.hoangyenbakery.service.RecipeDetailService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RecipeDetailServiceImpl implements RecipeDetailService {

    private final RecipeDetailRepository recipeDetailRepository;

    @Override
    public ServiceResult<List<RecipeDetail>> viewDetailByRecipeId(Long recipeId) {
        List<RecipeDetail> recipeDetails = recipeDetailRepository.findByRecipeId(recipeId);

        return ServiceResult.success(recipeDetails,"Found Recipe Details");
    }

}
