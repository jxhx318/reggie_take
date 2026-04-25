package com.example.reggie_take_out.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.reggie_take_out.dto.SetmealDto;
import com.example.reggie_take_out.entity.Setmeal;

import java.util.List;

public interface SetmealService extends IService<Setmeal> {

    //新增套餐，同时插入套餐对应的菜品数据，需要操作两张表：setmeal、setmeal_dish
    public void saveWithSetmealDish(SetmealDto setmealDto);

    //根据id查询套餐包含的菜品
    public Setmeal getByIdWithDish(Long id);

    //更新套餐信息以及更新套餐包含的菜品
    public void updateWithDish(SetmealDto setmealDto);

    //套餐列表删除、批量删除方法接口
    public void removeIds(List<Long> ids);

    //套餐列表起售、停售和批量起售、停售的方法接口
    public void updateStatus(Integer status,List<Long> ids);
}
