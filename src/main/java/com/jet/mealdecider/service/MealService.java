package com.jet.mealdecider.service;

import com.jet.mealdecider.model.Meal;
import com.jet.mealdecider.mapper.MealMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor // 🌟 Lombok 魔法：自动为所有 final 字段生成构造函数（极其优雅）
public class MealService {

    private final MealMapper mealMapper;
    private final Random random = new Random();

    // 1. 初始化数据
    @PostConstruct
    public void initData() {
        if (mealMapper.selectCount(null) == 0) {
            mealMapper.insert(new Meal("轻食沙拉", "健康餐"));
            mealMapper.insert(new Meal("兰州牛肉面", "面食"));
            mealMapper.insert(new Meal("麦当劳汉堡", "快餐"));
            mealMapper.insert(new Meal("重庆麻辣火锅", "重口味"));
        }
    }

    // 2. 基础增删改查
    public List<Meal> getAllMeals() { return mealMapper.selectList(null); }

    public void deleteMeal(Long id) { mealMapper.deleteById(id); }

    public Meal addMeal(Meal meal) {
        mealMapper.insert(meal);
        return meal;
    }

    public Meal getRandomMeal() {
        List<Meal> meals = mealMapper.selectList(null);
        if (meals.isEmpty()) return null;
        return meals.get(random.nextInt(meals.size()));
    }

    // 3. 辅助方法：生成带 ID 的菜单字符串 (专供 AI 读取)
    public String getMenuContextForAi() {
        StringBuilder sb = new StringBuilder();
        for (Meal meal : mealMapper.selectList(null)) {
            sb.append("[ID:").append(meal.getId()).append(" - ").append(meal.getName()).append("], ");
        }
        return sb.toString();
    }

    public List<Meal> getTopChineseMeals() {
        // 🌟 Service 层现在非常清爽！
        // 它只负责表达业务意图：“我要拿中餐、5分的菜”，至于怎么查，那是 Mapper 的事。
        return mealMapper.selectMealsByCategoryAndRating("中餐", 5);
    }
}