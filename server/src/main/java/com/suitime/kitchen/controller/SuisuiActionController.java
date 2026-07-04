package com.suitime.kitchen.controller;

import com.suitime.kitchen.dto.KitchenDtos;
import com.suitime.kitchen.dto.RecipeDtos;
import com.suitime.kitchen.dto.SuisuiActionResp;
import com.suitime.kitchen.entity.User;
import com.suitime.kitchen.service.AuthService;
import com.suitime.kitchen.service.KitchenService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/suisui")
public class SuisuiActionController {

    private final AuthService authService;
    private final KitchenService kitchenService;

    public SuisuiActionController(AuthService authService, KitchenService kitchenService) {
        this.authService = authService;
        this.kitchenService = kitchenService;
    }

    @PostMapping("/action")
    public SuisuiActionResp<?> action(@RequestHeader(value = "X-WX-OPENID", required = false) String openid,
                                      @RequestHeader(value = "Authorization", required = false) String token,
                                      @RequestBody Map<String, Object> event) {
        try {
            User user = resolveUser(openid, token);
            String action = text(event.get("action"));
            return switch (action) {
                case "getCurrentUser", "getKitchenData" -> SuisuiActionResp.success(kitchenService.getContext(user));
                case "createKitchen" -> SuisuiActionResp.success(kitchenService.createKitchen(user, buildKitchenReq(event)));
                case "switchKitchen" -> SuisuiActionResp.success(kitchenService.switchKitchen(user, longValue(event.get("kitchenId"))));
                case "saveCategory" -> SuisuiActionResp.success(kitchenService.saveCategory(user, buildCategoryReq(event)));
                case "saveRecipe" -> SuisuiActionResp.success(kitchenService.saveRecipe(user, buildRecipeReq(event)));
                case "deleteRecipe" -> {
                    kitchenService.deleteRecipe(user, longValue(event.get("recipeId")));
                    yield SuisuiActionResp.success(Map.of());
                }
                case "addRecipeToDate" -> SuisuiActionResp.success(kitchenService.addDatePlan(user, buildDateReq(event)));
                case "removeRecipeFromDate" -> SuisuiActionResp.success(kitchenService.removeDatePlan(user, buildDateReq(event)));
                default -> SuisuiActionResp.fail("未知操作");
            };
        } catch (Exception e) {
            return SuisuiActionResp.fail(e.getMessage());
        }
    }

    private User resolveUser(String openid, String token) {
        if (token != null && !token.isBlank()) {
            return authService.currentUser(token);
        }
        User user = authService.resolveByOpenid(openid);
        if (user != null) {
            return user;
        }
        return authService.getUser(1L);
    }

    private KitchenDtos.SaveKitchenReq buildKitchenReq(Map<String, Object> event) {
        KitchenDtos.SaveKitchenReq req = new KitchenDtos.SaveKitchenReq();
        req.setName(text(event.get("name")).isBlank() ? "岁时厨房" : text(event.get("name")));
        return req;
    }

    @SuppressWarnings("unchecked")
    private KitchenDtos.SaveCategoryReq buildCategoryReq(Map<String, Object> event) {
        Map<String, Object> data = event.get("category") instanceof Map<?, ?> map ? (Map<String, Object>) map : event;
        KitchenDtos.SaveCategoryReq req = new KitchenDtos.SaveCategoryReq();
        req.setId(longValue(data.get("id")));
        req.setKitchenId(longValue(data.get("kitchenId")));
        req.setName(text(data.get("name")));
        req.setDescription(text(data.get("description")));
        req.setSort(intValue(data.get("sort")));
        req.setColor(text(data.get("color")));
        req.setEnabled(boolValue(data.get("enabled"), true));
        return req;
    }

    @SuppressWarnings("unchecked")
    private RecipeDtos.SaveRecipeReq buildRecipeReq(Map<String, Object> event) {
        Map<String, Object> data = event.get("recipe") instanceof Map<?, ?> map ? (Map<String, Object>) map : event;
        RecipeDtos.SaveRecipeReq req = new RecipeDtos.SaveRecipeReq();
        req.setId(longValue(data.get("id")));
        req.setKitchenId(longValue(data.get("kitchenId")));
        req.setCategoryId(longValue(data.get("categoryId")));
        req.setName(text(data.get("name")));
        req.setSummary(text(data.get("summary")));
        req.setImage(text(data.get("image")));
        req.setImageCloudPath(text(data.get("imageCloudPath")));
        req.setRealImage(text(data.get("realImage")));
        req.setRealImageCloudPath(text(data.get("realImageCloudPath")));
        req.setRealImageThumb(text(data.get("realImageThumb")));
        req.setRealImageThumbCloudPath(text(data.get("realImageThumbCloudPath")));
        req.setStars(intValue(data.get("stars")));
        req.setCookTime(text(data.get("cookTime")));
        req.setDifficulty(text(data.get("difficulty")));
        req.setServings(text(data.get("servings")));
        req.setPosterTitle(text(data.get("posterTitle")));
        req.setPosterAuthor(text(data.get("posterAuthor")));
        req.setPosterNote(text(data.get("posterNote")));
        req.setStatus(intValue(data.get("status")) == null ? 1 : intValue(data.get("status")));
        return req;
    }

    private KitchenDtos.SaveDatePlanReq buildDateReq(Map<String, Object> event) {
        KitchenDtos.SaveDatePlanReq req = new KitchenDtos.SaveDatePlanReq();
        req.setKitchenId(longValue(event.get("kitchenId")));
        req.setDate(text(event.get("date")));
        req.setRecipeId(longValue(event.get("recipeId")));
        return req;
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private Long longValue(Object value) {
        String text = text(value);
        return text.isBlank() ? null : Long.valueOf(text);
    }

    private Integer intValue(Object value) {
        String text = text(value);
        return text.isBlank() ? null : Integer.valueOf(text);
    }

    private Boolean boolValue(Object value, boolean fallback) {
        return value == null ? fallback : Boolean.valueOf(String.valueOf(value));
    }
}
