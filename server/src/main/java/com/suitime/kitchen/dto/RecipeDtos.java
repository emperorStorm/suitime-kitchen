package com.suitime.kitchen.dto;

import com.suitime.kitchen.entity.Ingredient;
import com.suitime.kitchen.entity.RecipeStep;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class RecipeDtos {

    public static class SaveRecipeReq {
        private Long id;
        @NotNull(message = "请选择厨房")
        private Long kitchenId;
        private Long categoryId;
        @NotBlank(message = "请填写菜谱名称")
        private String name;
        private String summary;
        private String image;
        private String imageCloudPath;
        private String realImage;
        private String realImageCloudPath;
        private String realImageThumb;
        private String realImageThumbCloudPath;
        private Integer stars;
        private String cookTime;
        private String difficulty;
        private String servings;
        private String posterTitle;
        private String posterAuthor;
        private String posterNote;
        private List<String> tags = new ArrayList<>();
        private List<Ingredient> ingredients = new ArrayList<>();
        private List<RecipeStep> steps = new ArrayList<>();
        private Integer status;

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

        public Long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Long categoryId) {
            this.categoryId = categoryId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getImageCloudPath() {
            return imageCloudPath;
        }

        public void setImageCloudPath(String imageCloudPath) {
            this.imageCloudPath = imageCloudPath;
        }

        public String getRealImage() {
            return realImage;
        }

        public void setRealImage(String realImage) {
            this.realImage = realImage;
        }

        public String getRealImageCloudPath() {
            return realImageCloudPath;
        }

        public void setRealImageCloudPath(String realImageCloudPath) {
            this.realImageCloudPath = realImageCloudPath;
        }

        public String getRealImageThumb() {
            return realImageThumb;
        }

        public void setRealImageThumb(String realImageThumb) {
            this.realImageThumb = realImageThumb;
        }

        public String getRealImageThumbCloudPath() {
            return realImageThumbCloudPath;
        }

        public void setRealImageThumbCloudPath(String realImageThumbCloudPath) {
            this.realImageThumbCloudPath = realImageThumbCloudPath;
        }

        public Integer getStars() {
            return stars;
        }

        public void setStars(Integer stars) {
            this.stars = stars;
        }

        public String getCookTime() {
            return cookTime;
        }

        public void setCookTime(String cookTime) {
            this.cookTime = cookTime;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(String difficulty) {
            this.difficulty = difficulty;
        }

        public String getServings() {
            return servings;
        }

        public void setServings(String servings) {
            this.servings = servings;
        }

        public String getPosterTitle() {
            return posterTitle;
        }

        public void setPosterTitle(String posterTitle) {
            this.posterTitle = posterTitle;
        }

        public String getPosterAuthor() {
            return posterAuthor;
        }

        public void setPosterAuthor(String posterAuthor) {
            this.posterAuthor = posterAuthor;
        }

        public String getPosterNote() {
            return posterNote;
        }

        public void setPosterNote(String posterNote) {
            this.posterNote = posterNote;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags == null ? new ArrayList<>() : tags;
        }

        public List<Ingredient> getIngredients() {
            return ingredients;
        }

        public void setIngredients(List<Ingredient> ingredients) {
            this.ingredients = ingredients == null ? new ArrayList<>() : ingredients;
        }

        public List<RecipeStep> getSteps() {
            return steps;
        }

        public void setSteps(List<RecipeStep> steps) {
            this.steps = steps == null ? new ArrayList<>() : steps;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }
}
