package com.suitime.kitchen.dto;

import com.suitime.kitchen.entity.Category;
import com.suitime.kitchen.entity.Kitchen;
import com.suitime.kitchen.entity.Recipe;
import com.suitime.kitchen.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class KitchenDtos {

    public static class SaveKitchenReq {
        @NotBlank(message = "请填写厨房名称")
        private String name;
        private Integer status;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }

    public static class SaveCategoryReq {
        private Long id;
        private Long kitchenId;
        @NotBlank(message = "请填写分类名称")
        private String name;
        private String description;
        private Integer sort;
        private String color;
        private Boolean enabled;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getKitchenId() {
            return kitchenId;
        }

        public void setKitchenId(Long kitchenId) {
            this.kitchenId = kitchenId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getSort() {
            return sort;
        }

        public void setSort(Integer sort) {
            this.sort = sort;
        }

        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }

        public Boolean getEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class SaveDatePlanReq {
        @NotNull(message = "请选择厨房")
        private Long kitchenId;
        @NotBlank(message = "请选择日期")
        private String date;
        @NotNull(message = "请选择菜谱")
        private Long recipeId;

        public Long getKitchenId() {
            return kitchenId;
        }

        public void setKitchenId(Long kitchenId) {
            this.kitchenId = kitchenId;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public Long getRecipeId() {
            return recipeId;
        }

        public void setRecipeId(Long recipeId) {
            this.recipeId = recipeId;
        }
    }

    public static class SaveFeedbackReq {
        private Long kitchenId;
        @NotBlank(message = "请填写反馈内容")
        private String content;
        private String contact;

        public Long getKitchenId() {
            return kitchenId;
        }

        public void setKitchenId(Long kitchenId) {
            this.kitchenId = kitchenId;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getContact() {
            return contact;
        }

        public void setContact(String contact) {
            this.contact = contact;
        }
    }

    public static class UpdateFeedbackReq {
        private String status;
        private String reply;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getReply() {
            return reply;
        }

        public void setReply(String reply) {
            this.reply = reply;
        }
    }

    public static class DatePlanItemResp {
        private Long kitchenId;
        private String date;
        private Long recipeId;
        private String recipeName;
        private String thumbImage;

        public Long getKitchenId() {
            return kitchenId;
        }

        public void setKitchenId(Long kitchenId) {
            this.kitchenId = kitchenId;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public Long getRecipeId() {
            return recipeId;
        }

        public void setRecipeId(Long recipeId) {
            this.recipeId = recipeId;
        }

        public String getRecipeName() {
            return recipeName;
        }

        public void setRecipeName(String recipeName) {
            this.recipeName = recipeName;
        }

        public String getThumbImage() {
            return thumbImage;
        }

        public void setThumbImage(String thumbImage) {
            this.thumbImage = thumbImage;
        }
    }

    public static class AdminSummaryResp {
        private long kitchenCount;
        private long categoryCount;
        private long recipeCount;
        private long todayPlanCount;
        private long pendingFeedbackCount;

        public long getKitchenCount() {
            return kitchenCount;
        }

        public void setKitchenCount(long kitchenCount) {
            this.kitchenCount = kitchenCount;
        }

        public long getCategoryCount() {
            return categoryCount;
        }

        public void setCategoryCount(long categoryCount) {
            this.categoryCount = categoryCount;
        }

        public long getRecipeCount() {
            return recipeCount;
        }

        public void setRecipeCount(long recipeCount) {
            this.recipeCount = recipeCount;
        }

        public long getTodayPlanCount() {
            return todayPlanCount;
        }

        public void setTodayPlanCount(long todayPlanCount) {
            this.todayPlanCount = todayPlanCount;
        }

        public long getPendingFeedbackCount() {
            return pendingFeedbackCount;
        }

        public void setPendingFeedbackCount(long pendingFeedbackCount) {
            this.pendingFeedbackCount = pendingFeedbackCount;
        }
    }

    public static class KitchenContextResp {
        private User user;
        private Kitchen kitchen;
        private List<Kitchen> kitchenList = new ArrayList<>();
        private String currentKitchenId = "";
        private Boolean isKitchenOwner = false;
        private List<Category> categories = new ArrayList<>();
        private List<Recipe> recipes = new ArrayList<>();
        private List<String> favoriteRecipeIds = new ArrayList<>();
        private List<String> recentRecipeIds = new ArrayList<>();
        private Map<String, List<String>> weekPlan = new LinkedHashMap<>();
        private Map<String, List<String>> datePlan = new LinkedHashMap<>();

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
        }

        public Kitchen getKitchen() {
            return kitchen;
        }

        public void setKitchen(Kitchen kitchen) {
            this.kitchen = kitchen;
        }

        public List<Kitchen> getKitchenList() {
            return kitchenList;
        }

        public void setKitchenList(List<Kitchen> kitchenList) {
            this.kitchenList = kitchenList;
        }

        public String getCurrentKitchenId() {
            return currentKitchenId;
        }

        public void setCurrentKitchenId(String currentKitchenId) {
            this.currentKitchenId = currentKitchenId;
        }

        public Boolean getIsKitchenOwner() {
            return isKitchenOwner;
        }

        public void setIsKitchenOwner(Boolean kitchenOwner) {
            isKitchenOwner = kitchenOwner;
        }

        public List<Category> getCategories() {
            return categories;
        }

        public void setCategories(List<Category> categories) {
            this.categories = categories;
        }

        public List<Recipe> getRecipes() {
            return recipes;
        }

        public void setRecipes(List<Recipe> recipes) {
            this.recipes = recipes;
        }

        public List<String> getFavoriteRecipeIds() {
            return favoriteRecipeIds;
        }

        public void setFavoriteRecipeIds(List<String> favoriteRecipeIds) {
            this.favoriteRecipeIds = favoriteRecipeIds;
        }

        public List<String> getRecentRecipeIds() {
            return recentRecipeIds;
        }

        public void setRecentRecipeIds(List<String> recentRecipeIds) {
            this.recentRecipeIds = recentRecipeIds;
        }

        public Map<String, List<String>> getWeekPlan() {
            return weekPlan;
        }

        public void setWeekPlan(Map<String, List<String>> weekPlan) {
            this.weekPlan = weekPlan;
        }

        public Map<String, List<String>> getDatePlan() {
            return datePlan;
        }

        public void setDatePlan(Map<String, List<String>> datePlan) {
            this.datePlan = datePlan;
        }
    }
}
