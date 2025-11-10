package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.RecipeDetail;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface RecipeDetailService {
    ServiceResult<List<RecipeDetail>> viewDetailByRecipeId(Long recipeId);

}
