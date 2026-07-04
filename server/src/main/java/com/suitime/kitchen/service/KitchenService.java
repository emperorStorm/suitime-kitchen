package com.suitime.kitchen.service;

import com.suitime.kitchen.common.BusinessException;
import com.suitime.kitchen.common.JsonUtils;
import com.suitime.kitchen.dto.DatePlanRow;
import com.suitime.kitchen.dto.KitchenDtos;
import com.suitime.kitchen.dto.RecipeDtos;
import com.suitime.kitchen.entity.Category;
import com.suitime.kitchen.entity.Feedback;
import com.suitime.kitchen.entity.Ingredient;
import com.suitime.kitchen.entity.Kitchen;
import com.suitime.kitchen.entity.KitchenMember;
import com.suitime.kitchen.entity.Recipe;
import com.suitime.kitchen.entity.RecipeStep;
import com.suitime.kitchen.entity.User;
import com.suitime.kitchen.mapper.KitchenMapper;
import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KitchenService {

    private static final List<String> WEEK_KEYS = List.of("mon", "tue", "wed", "thu", "fri", "sat", "sun");

    private final AuthService authService;
    private final KitchenMapper kitchenMapper;

    public KitchenService(AuthService authService, KitchenMapper kitchenMapper) {
        this.authService = authService;
        this.kitchenMapper = kitchenMapper;
    }

    @PostConstruct
    public void initSeedData() {
        if (kitchenMapper.countKitchens() > 0) {
            return;
        }
        User user = authService.getUser(1L);
        if (user == null) {
            return;
        }
        Kitchen kitchen = createKitchen(user, seedKitchenReq());
        Category breakfast = saveCategory(user, seedCategoryReq(kitchen.getId(), "早餐", "清爽省时", 1, "#2f8b57"));
        Category dinner = saveCategory(user, seedCategoryReq(kitchen.getId(), "家常菜", "一日三餐", 2, "#d97706"));
        saveRecipe(user, seedRecipeReq(kitchen.getId(), breakfast.getId(), "番茄鸡蛋开放吐司", "十分钟完成的早餐",
                "10分钟", "简单", "1人", List.of("番茄", "鸡蛋", "吐司"), List.of("早餐", "快手")));
        saveRecipe(user, seedRecipeReq(kitchen.getId(), dinner.getId(), "糖醋排骨", "酸甜开胃的家庭硬菜",
                "45分钟", "中等", "2-3人", List.of("排骨", "冰糖", "香醋"), List.of("家常", "下饭")));
    }

    public KitchenDtos.KitchenContextResp getContext(User user) {
        Kitchen kitchen = currentKitchen(user);
        KitchenDtos.KitchenContextResp resp = new KitchenDtos.KitchenContextResp();
        resp.setUser(user);
        resp.setKitchen(kitchen);
        resp.setKitchenList(listKitchens(user));
        resp.setCurrentKitchenId(kitchen == null ? "" : String.valueOf(kitchen.getId()));
        resp.setIsKitchenOwner(kitchen != null && Objects.equals(kitchen.getOwnerUserId(), user.getId()));
        resp.setWeekPlan(emptyWeekPlan());
        if (kitchen == null) {
            return resp;
        }
        resp.setCategories(listCategories(kitchen.getId()));
        resp.setRecipes(listRecipes(kitchen.getId(), null, null));
        resp.setFavoriteRecipeIds(new ArrayList<>());
        resp.setRecentRecipeIds(new ArrayList<>());
        resp.setDatePlan(datePlanMap(kitchen.getId()));
        return resp;
    }

    public List<Kitchen> listKitchens(User user) {
        return listKitchens(user, null, null);
    }

    public List<Kitchen> listKitchens(User user, String keyword, Integer status) {
        List<Kitchen> kitchens = kitchenMapper.selectKitchensByUser(user.getId(), clean(keyword), status);
        kitchens.forEach(item -> item.setMembers(kitchenMapper.selectMembersByKitchen(item.getId())));
        return kitchens;
    }

    @Transactional
    public Kitchen createKitchen(User user, KitchenDtos.SaveKitchenReq req) {
        Kitchen kitchen = new Kitchen();
        kitchen.setOwnerUserId(user.getId());
        kitchen.setName(limit(clean(req.getName()), 30, "岁时厨房"));
        kitchen.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        kitchenMapper.insertKitchen(kitchen);
        addMember(kitchen.getId(), user.getId(), "owner");
        authService.updateCurrentKitchen(user.getId(), kitchen.getId());
        user.setCurrentKitchenId(kitchen.getId());
        return kitchen;
    }

    @Transactional
    public Kitchen updateKitchen(User user, Long id, KitchenDtos.SaveKitchenReq req) {
        Kitchen kitchen = ensureWritableKitchen(user, id);
        kitchen.setName(limit(clean(req.getName()), 30, kitchen.getName()));
        kitchen.setStatus(req.getStatus() == null ? kitchen.getStatus() : req.getStatus());
        kitchenMapper.updateKitchen(kitchen);
        return kitchenMapper.selectKitchenById(id);
    }

    @Transactional
    public void deleteKitchen(User user, Long id) {
        Kitchen kitchen = ensureWritableKitchen(user, id);
        kitchen.setStatus(0);
        kitchenMapper.updateKitchen(kitchen);
        if (Objects.equals(user.getCurrentKitchenId(), id)) {
            authService.updateCurrentKitchen(user.getId(), null);
            user.setCurrentKitchenId(null);
        }
    }

    public Kitchen switchKitchen(User user, Long kitchenId) {
        ensureMember(user, kitchenId);
        Kitchen kitchen = kitchenMapper.selectKitchenById(kitchenId);
        if (kitchen == null || !Integer.valueOf(1).equals(kitchen.getStatus())) {
            throw new BusinessException("厨房不存在或已停用");
        }
        authService.updateCurrentKitchen(user.getId(), kitchenId);
        user.setCurrentKitchenId(kitchenId);
        return kitchen;
    }

    public List<Category> listCategories(Long kitchenId) {
        return kitchenMapper.selectCategories(kitchenId, true);
    }

    @Transactional
    public Category saveCategory(User user, KitchenDtos.SaveCategoryReq req) {
        Kitchen kitchen = ensureWritableKitchen(user, req.getKitchenId());
        Category category = req.getId() == null ? new Category() : kitchenMapper.selectCategoryById(req.getId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        category.setKitchenId(kitchen.getId());
        category.setName(limit(clean(req.getName()), 30, "未命名分类"));
        category.setDescription(limit(clean(req.getDescription()), 200, ""));
        category.setSort(req.getSort() == null ? 0 : req.getSort());
        category.setColor(clean(req.getColor()).isBlank() ? "#2f8b57" : req.getColor());
        category.setEnabled(req.getEnabled() == null || req.getEnabled());
        category.setStatus(1);
        if (category.getId() == null) {
            kitchenMapper.insertCategory(category);
        } else {
            kitchenMapper.updateCategory(category);
        }
        return category;
    }

    @Transactional
    public void deleteCategory(User user, Long id) {
        Category category = kitchenMapper.selectCategoryById(id);
        if (category == null) {
            return;
        }
        ensureWritableKitchen(user, category.getKitchenId());
        kitchenMapper.softDeleteCategory(id);
    }

    public List<Recipe> listRecipes(Long kitchenId, Long categoryId, String keyword) {
        return listRecipes(kitchenId, categoryId, keyword, null);
    }

    public List<Recipe> listRecipes(Long kitchenId, Long categoryId, String keyword, Integer status) {
        return kitchenMapper.selectRecipes(kitchenId, categoryId, clean(keyword), status).stream()
                .map(this::decorateRecipe)
                .toList();
    }

    public Recipe getRecipe(Long id) {
        Recipe recipe = kitchenMapper.selectRecipeById(id);
        if (recipe == null || Integer.valueOf(0).equals(recipe.getStatus())) {
            throw new BusinessException("菜谱不存在");
        }
        recipe.setIngredients(kitchenMapper.selectRecipeIngredients(id));
        recipe.setSteps(kitchenMapper.selectRecipeSteps(id));
        return decorateRecipe(recipe);
    }

    @Transactional
    public Recipe saveRecipe(User user, RecipeDtos.SaveRecipeReq req) {
        Kitchen kitchen = ensureWritableKitchen(user, req.getKitchenId());
        Recipe recipe = req.getId() == null ? new Recipe() : kitchenMapper.selectRecipeById(req.getId());
        if (recipe == null) {
            throw new BusinessException("菜谱不存在");
        }
        fillRecipe(recipe, kitchen.getId(), req);
        if (recipe.getId() == null) {
            kitchenMapper.insertRecipe(recipe, JsonUtils.toJson(recipe.getTags()));
        } else {
            kitchenMapper.updateRecipe(recipe, JsonUtils.toJson(recipe.getTags()));
        }
        saveRecipeChildren(recipe);
        return getRecipe(recipe.getId());
    }

    @Transactional
    public void deleteRecipe(User user, Long id) {
        Recipe recipe = kitchenMapper.selectRecipeById(id);
        if (recipe == null) {
            return;
        }
        ensureWritableKitchen(user, recipe.getKitchenId());
        kitchenMapper.softDeleteRecipe(id);
        kitchenMapper.deleteDatePlanByRecipe(id);
    }

    @Transactional
    public Map<String, List<String>> addDatePlan(User user, KitchenDtos.SaveDatePlanReq req) {
        ensureMember(user, req.getKitchenId());
        Recipe recipe = kitchenMapper.selectRecipeById(req.getRecipeId());
        if (recipe == null || !Objects.equals(recipe.getKitchenId(), req.getKitchenId()) || !Integer.valueOf(1).equals(recipe.getStatus())) {
            throw new BusinessException("菜谱不存在");
        }
        kitchenMapper.insertDatePlan(req.getKitchenId(), normalizeDate(req.getDate()), req.getRecipeId());
        return datePlanMap(req.getKitchenId());
    }

    @Transactional
    public Map<String, List<String>> removeDatePlan(User user, KitchenDtos.SaveDatePlanReq req) {
        ensureMember(user, req.getKitchenId());
        kitchenMapper.deleteDatePlan(req.getKitchenId(), normalizeDate(req.getDate()), req.getRecipeId());
        return datePlanMap(req.getKitchenId());
    }

    public List<KitchenDtos.DatePlanItemResp> listDatePlan(User user, Long kitchenId, String date) {
        ensureMember(user, kitchenId);
        return kitchenMapper.selectDatePlanItems(kitchenId, normalizeDate(date));
    }

    public List<Map<String, Object>> buildShoppingList(Long kitchenId, String date) {
        Map<String, Integer> amountMap = new LinkedHashMap<>();
        kitchenMapper.selectDatePlanItems(kitchenId, normalizeDate(date)).stream()
                .map(KitchenDtos.DatePlanItemResp::getRecipeId)
                .map(kitchenMapper::selectRecipeIngredients)
                .flatMap(List::stream)
                .forEach(item -> {
                    String name = clean(item.getName());
                    if (!name.isBlank()) {
                        amountMap.put(name, amountMap.getOrDefault(name, 0) + 1);
                    }
                });
        return amountMap.entrySet().stream()
                .map(item -> Map.<String, Object>of("name", item.getKey(), "count", item.getValue()))
                .toList();
    }

    @Transactional
    public Feedback submitFeedback(User user, KitchenDtos.SaveFeedbackReq req) {
        Kitchen kitchen = req.getKitchenId() == null ? currentKitchen(user) : kitchenMapper.selectKitchenById(req.getKitchenId());
        Feedback feedback = new Feedback();
        feedback.setUserId(user.getId());
        feedback.setKitchenId(kitchen == null ? null : kitchen.getId());
        feedback.setKitchenName(kitchen == null ? "" : kitchen.getName());
        feedback.setContent(limit(clean(req.getContent()), 500, ""));
        feedback.setContact(limit(clean(req.getContact()), 80, ""));
        feedback.setStatus("new");
        feedback.setReply("");
        kitchenMapper.insertFeedback(feedback);
        return feedback;
    }

    public List<Feedback> listFeedback() {
        return listFeedback(null, null);
    }

    public List<Feedback> listFeedback(String status, String keyword) {
        return kitchenMapper.selectFeedbacks(clean(status), clean(keyword));
    }

    @Transactional
    public Feedback updateFeedback(User user, Long id, KitchenDtos.UpdateFeedbackReq req) {
        Feedback feedback = kitchenMapper.selectFeedbackById(id);
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }
        String status = normalizeFeedbackStatus(req.getStatus());
        kitchenMapper.updateFeedback(id, status, limit(clean(req.getReply()), 500, ""));
        return kitchenMapper.selectFeedbackById(id);
    }

    public KitchenDtos.AdminSummaryResp adminSummary(User user) {
        KitchenDtos.AdminSummaryResp resp = new KitchenDtos.AdminSummaryResp();
        resp.setKitchenCount(listKitchens(user, null, 1).size());
        resp.setCategoryCount(kitchenMapper.countCategoriesByOwner(user.getId()));
        resp.setRecipeCount(kitchenMapper.countRecipesByOwner(user.getId()));
        resp.setTodayPlanCount(kitchenMapper.countTodayPlansByOwner(user.getId(), LocalDate.now().toString()));
        resp.setPendingFeedbackCount(kitchenMapper.countPendingFeedback());
        return resp;
    }

    private void fillRecipe(Recipe recipe, Long kitchenId, RecipeDtos.SaveRecipeReq req) {
        recipe.setKitchenId(kitchenId);
        recipe.setCategoryId(req.getCategoryId());
        recipe.setName(limit(clean(req.getName()), 60, "未命名菜谱"));
        recipe.setSummary(limit(clean(req.getSummary()), 500, ""));
        recipe.setImage(clean(req.getImage()));
        recipe.setImageCloudPath(clean(req.getImageCloudPath()));
        recipe.setRealImage(clean(req.getRealImage()));
        recipe.setRealImageCloudPath(clean(req.getRealImageCloudPath()));
        recipe.setRealImageThumb(clean(req.getRealImageThumb()));
        recipe.setRealImageThumbCloudPath(clean(req.getRealImageThumbCloudPath()));
        recipe.setStars(req.getStars() == null ? 5 : Math.max(1, Math.min(5, req.getStars())));
        recipe.setCookTime(limit(clean(req.getCookTime()), 30, ""));
        recipe.setDifficulty(limit(clean(req.getDifficulty()), 30, ""));
        recipe.setServings(limit(clean(req.getServings()), 30, ""));
        recipe.setPosterTitle(limit(clean(req.getPosterTitle()), 60, ""));
        recipe.setPosterAuthor(limit(clean(req.getPosterAuthor()), 60, ""));
        recipe.setPosterNote(limit(clean(req.getPosterNote()), 200, ""));
        recipe.setTags(req.getTags());
        recipe.setIngredients(normalizeIngredients(req.getIngredients()));
        recipe.setSteps(normalizeSteps(req.getSteps()));
        recipe.setStatus(req.getStatus() == null ? 1 : req.getStatus());
    }

    private void saveRecipeChildren(Recipe recipe) {
        kitchenMapper.deleteRecipeIngredients(recipe.getId());
        List<Ingredient> ingredients = recipe.getIngredients();
        for (int index = 0; index < ingredients.size(); index++) {
            kitchenMapper.insertRecipeIngredient(recipe.getId(), ingredients.get(index), index);
        }
        kitchenMapper.deleteRecipeSteps(recipe.getId());
        List<RecipeStep> steps = recipe.getSteps();
        for (int index = 0; index < steps.size(); index++) {
            kitchenMapper.insertRecipeStep(recipe.getId(), steps.get(index), index);
        }
    }

    private Kitchen currentKitchen(User user) {
        if (user.getCurrentKitchenId() != null) {
            Kitchen kitchen = kitchenMapper.selectKitchenById(user.getCurrentKitchenId());
            if (kitchen != null && Integer.valueOf(1).equals(kitchen.getStatus())) {
                return kitchen;
            }
        }
        List<Kitchen> list = listKitchens(user);
        if (list.isEmpty()) {
            return null;
        }
        Kitchen kitchen = list.get(0);
        authService.updateCurrentKitchen(user.getId(), kitchen.getId());
        user.setCurrentKitchenId(kitchen.getId());
        return kitchen;
    }

    private Kitchen ensureWritableKitchen(User user, Long kitchenId) {
        Kitchen kitchen = kitchenMapper.selectKitchenById(kitchenId == null ? user.getCurrentKitchenId() : kitchenId);
        if (kitchen == null) {
            throw new BusinessException("请先创建厨房");
        }
        if (!Objects.equals(kitchen.getOwnerUserId(), user.getId())) {
            throw new BusinessException("只有厨房创建者可以维护");
        }
        return kitchen;
    }

    private void ensureMember(User user, Long kitchenId) {
        if (kitchenId == null || kitchenMapper.countActiveMember(user.getId(), kitchenId) == 0) {
            throw new BusinessException("请先加入这个厨房");
        }
    }

    private void addMember(Long kitchenId, Long userId, String role) {
        KitchenMember member = new KitchenMember();
        member.setKitchenId(kitchenId);
        member.setUserId(userId);
        member.setRole(role);
        member.setStatus(1);
        kitchenMapper.insertMember(member);
    }

    private Recipe decorateRecipe(Recipe recipe) {
        recipe.setTags(JsonUtils.toStringList(recipe.getTagsJson()));
        recipe.setDisplayImage(firstNotBlank(recipe.getRealImage(), recipe.getImage(), "/static/recipe-placeholder.svg"));
        recipe.setThumbImage(firstNotBlank(recipe.getRealImageThumb(), recipe.getRealImage(), recipe.getImage(), "/static/recipe-placeholder.svg"));
        return recipe;
    }

    private Map<String, List<String>> datePlanMap(Long kitchenId) {
        Map<String, List<String>> plan = new LinkedHashMap<>();
        for (DatePlanRow row : kitchenMapper.selectDatePlanRows(kitchenId)) {
            plan.computeIfAbsent(row.getPlanDate(), key -> new ArrayList<>()).add(String.valueOf(row.getRecipeId()));
        }
        return plan;
    }

    private Map<String, List<String>> emptyWeekPlan() {
        Map<String, List<String>> plan = new LinkedHashMap<>();
        WEEK_KEYS.forEach(key -> plan.put(key, new ArrayList<>()));
        return plan;
    }

    private List<Ingredient> normalizeIngredients(List<Ingredient> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        return list.stream().filter(item -> !clean(item.getName()).isBlank()).toList();
    }

    private List<RecipeStep> normalizeSteps(List<RecipeStep> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        return list.stream()
                .filter(item -> !clean(item.getTitle()).isBlank() || !clean(item.getDescription()).isBlank())
                .toList();
    }

    private String normalizeDate(String date) {
        try {
            return LocalDate.parse(clean(date)).toString();
        } catch (Exception e) {
            throw new BusinessException("日期格式应为 yyyy-MM-dd");
        }
    }

    private String normalizeFeedbackStatus(String status) {
        String value = clean(status);
        if (List.of("new", "processing", "done").contains(value)) {
            return value;
        }
        return "new";
    }

    private String firstNotBlank(String... values) {
        for (String value : values) {
            if (!clean(value).isBlank()) {
                return value;
            }
        }
        return "";
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String limit(String value, int maxLength, String fallback) {
        String text = value.isBlank() ? fallback : value;
        return text.length() > maxLength ? text.substring(0, maxLength) : text;
    }

    private KitchenDtos.SaveKitchenReq seedKitchenReq() {
        KitchenDtos.SaveKitchenReq req = new KitchenDtos.SaveKitchenReq();
        req.setName("岁时厨房");
        req.setStatus(1);
        return req;
    }

    private KitchenDtos.SaveCategoryReq seedCategoryReq(Long kitchenId, String name, String description, int sort, String color) {
        KitchenDtos.SaveCategoryReq req = new KitchenDtos.SaveCategoryReq();
        req.setKitchenId(kitchenId);
        req.setName(name);
        req.setDescription(description);
        req.setSort(sort);
        req.setColor(color);
        req.setEnabled(true);
        return req;
    }

    private RecipeDtos.SaveRecipeReq seedRecipeReq(Long kitchenId, Long categoryId, String name, String summary,
                                                   String cookTime, String difficulty, String servings,
                                                   List<String> ingredientNames, List<String> tags) {
        RecipeDtos.SaveRecipeReq req = new RecipeDtos.SaveRecipeReq();
        req.setKitchenId(kitchenId);
        req.setCategoryId(categoryId);
        req.setName(name);
        req.setSummary(summary);
        req.setImage("/static/recipe-placeholder.svg");
        req.setStars(5);
        req.setCookTime(cookTime);
        req.setDifficulty(difficulty);
        req.setServings(servings);
        req.setTags(tags);
        req.setIngredients(ingredientNames.stream().map(nameItem -> {
            Ingredient item = new Ingredient();
            item.setName(nameItem);
            item.setAmount("适量");
            item.setNote("");
            item.setPosterLabel(nameItem);
            return item;
        }).toList());
        RecipeStep step = new RecipeStep();
        step.setTitle("准备并烹饪");
        step.setDescription("按食材顺序处理，控制火候，出锅前试味。");
        step.setTips("按家庭口味调整咸淡。");
        step.setPosterText(step.getDescription());
        req.setSteps(List.of(step));
        req.setStatus(1);
        return req;
    }
}
