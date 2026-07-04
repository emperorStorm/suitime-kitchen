package com.suitime.kitchen.mapper;

import com.suitime.kitchen.dto.DatePlanRow;
import com.suitime.kitchen.dto.KitchenDtos;
import com.suitime.kitchen.entity.Category;
import com.suitime.kitchen.entity.Feedback;
import com.suitime.kitchen.entity.Ingredient;
import com.suitime.kitchen.entity.Kitchen;
import com.suitime.kitchen.entity.KitchenMember;
import com.suitime.kitchen.entity.Recipe;
import com.suitime.kitchen.entity.RecipeStep;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface KitchenMapper {

    long countKitchens();

    List<Kitchen> selectKitchensByUser(@Param("userId") Long userId,
                                       @Param("keyword") String keyword,
                                       @Param("status") Integer status);

    Kitchen selectKitchenById(@Param("id") Long id);

    void insertKitchen(Kitchen kitchen);

    void updateKitchen(Kitchen kitchen);

    void insertMember(KitchenMember member);

    List<KitchenMember> selectMembersByKitchen(@Param("kitchenId") Long kitchenId);

    int countActiveMember(@Param("userId") Long userId, @Param("kitchenId") Long kitchenId);

    Category selectCategoryById(@Param("id") Long id);

    List<Category> selectCategories(@Param("kitchenId") Long kitchenId, @Param("activeOnly") boolean activeOnly);

    void insertCategory(Category category);

    void updateCategory(Category category);

    void softDeleteCategory(@Param("id") Long id);

    Recipe selectRecipeById(@Param("id") Long id);

    List<Recipe> selectRecipes(@Param("kitchenId") Long kitchenId,
                               @Param("categoryId") Long categoryId,
                               @Param("keyword") String keyword,
                               @Param("status") Integer status);

    void insertRecipe(@Param("recipe") Recipe recipe, @Param("tagsJson") String tagsJson);

    void updateRecipe(@Param("recipe") Recipe recipe, @Param("tagsJson") String tagsJson);

    void softDeleteRecipe(@Param("id") Long id);

    void deleteRecipeIngredients(@Param("recipeId") Long recipeId);

    void insertRecipeIngredient(@Param("recipeId") Long recipeId, @Param("item") Ingredient item, @Param("sort") int sort);

    List<Ingredient> selectRecipeIngredients(@Param("recipeId") Long recipeId);

    void deleteRecipeSteps(@Param("recipeId") Long recipeId);

    void insertRecipeStep(@Param("recipeId") Long recipeId, @Param("item") RecipeStep item, @Param("sort") int sort);

    List<RecipeStep> selectRecipeSteps(@Param("recipeId") Long recipeId);

    void insertDatePlan(@Param("kitchenId") Long kitchenId, @Param("date") String date, @Param("recipeId") Long recipeId);

    void deleteDatePlan(@Param("kitchenId") Long kitchenId, @Param("date") String date, @Param("recipeId") Long recipeId);

    void deleteDatePlanByRecipe(@Param("recipeId") Long recipeId);

    List<DatePlanRow> selectDatePlanRows(@Param("kitchenId") Long kitchenId);

    List<KitchenDtos.DatePlanItemResp> selectDatePlanItems(@Param("kitchenId") Long kitchenId, @Param("date") String date);

    void insertFeedback(Feedback feedback);

    List<Feedback> selectFeedbacks(@Param("status") String status, @Param("keyword") String keyword);

    Feedback selectFeedbackById(@Param("id") Long id);

    void updateFeedback(@Param("id") Long id, @Param("status") String status, @Param("reply") String reply);

    long countCategoriesByOwner(@Param("userId") Long userId);

    long countRecipesByOwner(@Param("userId") Long userId);

    long countTodayPlansByOwner(@Param("userId") Long userId, @Param("date") String date);

    long countPendingFeedback();
}
