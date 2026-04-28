package com.jet.mealdecider.controller;

import com.jet.mealdecider.model.Meal;
import com.jet.mealdecider.service.AiAgentService;
import com.jet.mealdecider.service.MealService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meals")
@RequiredArgsConstructor // 🌟 继续用 Lombok 魔法省去构造函数！
public class MealController {

    private final MealService mealService;
    private final AiAgentService aiAgentService;

    @GetMapping
    public List<Meal> showAll() { return mealService.getAllMeals(); }

    @PostMapping
    public Meal addMeal(@RequestBody Meal meal) { return mealService.addMeal(meal); }

    @DeleteMapping("/{id}")
    public String deleteMeal(@PathVariable Long id) {
        mealService.deleteMeal(id);
        return "✅ 删除成功";
    }

    // 🌟 AI Agent 专属接口
    @GetMapping("/agent")
    public String agentCommand(@RequestParam String command) {
        return aiAgentService.chatWithAgent(command);
    }
}