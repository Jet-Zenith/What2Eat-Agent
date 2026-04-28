package com.jet.mealdecider.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jet.mealdecider.model.Meal;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper // 关键注解：告诉 Spring 这是一个 MyBatis 的 Mapper
public interface MealMapper  extends BaseMapper<Meal> {
    @Select("SELECT * FROM meals WHERE category = #{category} AND my_rating = #{rating}")
    List<Meal> selectMealsByCategoryAndRating(String category, Integer rating);
}
