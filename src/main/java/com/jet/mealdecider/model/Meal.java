package com.jet.mealdecider.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("meals")
public class Meal {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String category;
    private int myRating;

    public Meal(String name, String category) {
        this.name = name;
        this.category = category;
        this.myRating = 0;
    }
}
