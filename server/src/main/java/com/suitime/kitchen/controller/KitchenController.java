package com.suitime.kitchen.controller;

import com.suitime.kitchen.common.ApiResponse;
import com.suitime.kitchen.dto.KitchenDtos;
import com.suitime.kitchen.dto.RecipeDtos;
import com.suitime.kitchen.entity.Category;
import com.suitime.kitchen.entity.Feedback;
import com.suitime.kitchen.entity.Kitchen;
import com.suitime.kitchen.entity.Recipe;
import com.suitime.kitchen.entity.User;
import com.suitime.kitchen.service.AuthService;
import com.suitime.kitchen.service.KitchenService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kitchen")
public class KitchenController {

    private final AuthService authService;
    private final KitchenService kitchenService;

    public KitchenController(AuthService authService, KitchenService kitchenService) {
        this.authService = authService;
        this.kitchenService = kitchenService;
    }

    @GetMapping("/context")
    public ApiResponse<KitchenDtos.KitchenContextResp> context(@RequestHeader("Authorization") String token) {
        return ApiResponse.success(kitchenService.getContext(current(token)));
    }

    @GetMapping("/kitchen")
    public ApiResponse<List<Kitchen>> listKitchens(@RequestHeader("Authorization") String token,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) Integer status) {
        return ApiResponse.success(kitchenService.listKitchens(current(token), keyword, status));
    }

    @PostMapping("/kitchen")
    public ApiResponse<Kitchen> createKitchen(@RequestHeader("Authorization") String token,
                                             @Valid @RequestBody KitchenDtos.SaveKitchenReq req) {
        return ApiResponse.success("厨房创建成功", kitchenService.createKitchen(current(token), req));
    }

    @PutMapping("/kitchen/{id}")
    public ApiResponse<Kitchen> updateKitchen(@RequestHeader("Authorization") String token,
                                             @PathVariable Long id,
                                             @Valid @RequestBody KitchenDtos.SaveKitchenReq req) {
        return ApiResponse.success("厨房保存成功", kitchenService.updateKitchen(current(token), id, req));
    }

    @DeleteMapping("/kitchen/{id}")
    public ApiResponse<Void> deleteKitchen(@RequestHeader("Authorization") String token, @PathVariable Long id) {
        kitchenService.deleteKitchen(current(token), id);
        return ApiResponse.success("厨房已停用", null);
    }

    @PostMapping("/kitchen/{id}/switch")
    public ApiResponse<Kitchen> switchKitchen(@RequestHeader("Authorization") String token, @PathVariable Long id) {
        return ApiResponse.success(kitchenService.switchKitchen(current(token), id));
    }

    @GetMapping("/category")
    public ApiResponse<List<Category>> listCategories(@RequestParam Long kitchenId) {
        return ApiResponse.success(kitchenService.listCategories(kitchenId));
    }

    @PostMapping("/category")
    public ApiResponse<Category> saveCategory(@RequestHeader("Authorization") String token,
                                             @Valid @RequestBody KitchenDtos.SaveCategoryReq req) {
        return ApiResponse.success("分类保存成功", kitchenService.saveCategory(current(token), req));
    }

    @PutMapping("/category/{id}")
    public ApiResponse<Category> updateCategory(@RequestHeader("Authorization") String token,
                                               @PathVariable Long id,
                                               @Valid @RequestBody KitchenDtos.SaveCategoryReq req) {
        req.setId(id);
        return ApiResponse.success("分类保存成功", kitchenService.saveCategory(current(token), req));
    }

    @DeleteMapping("/category/{id}")
    public ApiResponse<Void> deleteCategory(@RequestHeader("Authorization") String token, @PathVariable Long id) {
        kitchenService.deleteCategory(current(token), id);
        return ApiResponse.success("分类已删除", null);
    }

    @GetMapping("/recipe")
    public ApiResponse<List<Recipe>> listRecipes(@RequestParam Long kitchenId,
                                                @RequestParam(required = false) Long categoryId,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Integer status) {
        return ApiResponse.success(kitchenService.listRecipes(kitchenId, categoryId, keyword, status));
    }

    @GetMapping("/recipe/{id}")
    public ApiResponse<Recipe> getRecipe(@PathVariable Long id) {
        return ApiResponse.success(kitchenService.getRecipe(id));
    }

    @PostMapping("/recipe")
    public ApiResponse<Recipe> createRecipe(@RequestHeader("Authorization") String token,
                                           @Valid @RequestBody RecipeDtos.SaveRecipeReq req) {
        return ApiResponse.success("菜谱保存成功", kitchenService.saveRecipe(current(token), req));
    }

    @PutMapping("/recipe/{id}")
    public ApiResponse<Recipe> updateRecipe(@RequestHeader("Authorization") String token,
                                           @PathVariable Long id,
                                           @Valid @RequestBody RecipeDtos.SaveRecipeReq req) {
        req.setId(id);
        return ApiResponse.success("菜谱保存成功", kitchenService.saveRecipe(current(token), req));
    }

    @DeleteMapping("/recipe/{id}")
    public ApiResponse<Void> deleteRecipe(@RequestHeader("Authorization") String token, @PathVariable Long id) {
        kitchenService.deleteRecipe(current(token), id);
        return ApiResponse.success("菜谱已删除", null);
    }

    @PostMapping("/date-plan")
    public ApiResponse<Map<String, List<String>>> addDatePlan(@RequestHeader("Authorization") String token,
                                                             @Valid @RequestBody KitchenDtos.SaveDatePlanReq req) {
        return ApiResponse.success("已加入每日菜单", kitchenService.addDatePlan(current(token), req));
    }

    @DeleteMapping("/date-plan")
    public ApiResponse<Map<String, List<String>>> removeDatePlan(@RequestHeader("Authorization") String token,
                                                                @Valid @RequestBody KitchenDtos.SaveDatePlanReq req) {
        return ApiResponse.success("已移出每日菜单", kitchenService.removeDatePlan(current(token), req));
    }

    @GetMapping("/date-plan")
    public ApiResponse<List<KitchenDtos.DatePlanItemResp>> listDatePlan(@RequestHeader("Authorization") String token,
                                                                       @RequestParam Long kitchenId,
                                                                       @RequestParam String date) {
        return ApiResponse.success(kitchenService.listDatePlan(current(token), kitchenId, date));
    }

    @GetMapping("/shopping-list")
    public ApiResponse<List<Map<String, Object>>> shoppingList(@RequestParam Long kitchenId, @RequestParam String date) {
        return ApiResponse.success(kitchenService.buildShoppingList(kitchenId, date));
    }

    @PostMapping("/feedback")
    public ApiResponse<Feedback> submitFeedback(@RequestHeader("Authorization") String token,
                                               @Valid @RequestBody KitchenDtos.SaveFeedbackReq req) {
        return ApiResponse.success("反馈已提交", kitchenService.submitFeedback(current(token), req));
    }

    @GetMapping("/feedback")
    public ApiResponse<List<Feedback>> listFeedback(@RequestParam(required = false) String status,
                                                    @RequestParam(required = false) String keyword) {
        return ApiResponse.success(kitchenService.listFeedback(status, keyword));
    }

    @PutMapping("/feedback/{id}")
    public ApiResponse<Feedback> updateFeedback(@RequestHeader("Authorization") String token,
                                               @PathVariable Long id,
                                               @RequestBody KitchenDtos.UpdateFeedbackReq req) {
        return ApiResponse.success("反馈已处理", kitchenService.updateFeedback(current(token), id, req));
    }

    @GetMapping("/admin/summary")
    public ApiResponse<KitchenDtos.AdminSummaryResp> adminSummary(@RequestHeader("Authorization") String token) {
        return ApiResponse.success(kitchenService.adminSummary(current(token)));
    }

    private User current(String token) {
        return authService.currentUser(token);
    }
}
