package com.example.hoangyenbakery.matrix.production;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.Recipe;
import com.example.hoangyenbakery.entity.enums.RecipeStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.RecipeRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component("UPDATE_RECIPE")
@AllArgsConstructor
public class UpdateRecipe implements ApprovalActionHandler {

    private final RecipeRepository recipeRepository;
    private final GeneralMatrixService generalMatrixService;

    @Override
    public void onApproved(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);
        Recipe recipe = recipeRepository.findById(applications.getEntityId())
                .orElseThrow(() -> new NotFound("recipe not found"));

        recipe.setStatus(RecipeStatus.ACTIVE.toString());
        recipeRepository.save(recipe);

        Recipe recipeRef =  recipeRepository.findById(recipe.getRefCode())
                .orElseThrow(() -> new NotFound("recipe not found"));
        recipeRef.setStatus(RecipeStatus.DEACTIVATED.toString());
        recipeRepository.save(recipeRef);
    }

    @Override
    public void onRejected(Long recordId) {

    }
}
