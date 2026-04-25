package com.example.reggie_take_out.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.reggie_take_out.common.CustomException;
import com.example.reggie_take_out.dto.SetmealDto;
import com.example.reggie_take_out.entity.Setmeal;
import com.example.reggie_take_out.entity.SetmealDish;
import com.example.reggie_take_out.mapper.SetmealMapper;
import com.example.reggie_take_out.service.SetmealDishService;
import com.example.reggie_take_out.service.SetmealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SetmealServiceImpl extends ServiceImpl<SetmealMapper, Setmeal> implements SetmealService {

    @Resource
    private SetmealDishService setmealDishService;

    @Resource
    private SetmealService setmealService;

    /**
     * 新增套餐，同时插入套餐对应的菜品数据，需要操作两张表：setmeal、setmeal_dish
     * @param setmealDto
     */
    @Override
    @Transactional
    public void saveWithSetmealDish(SetmealDto setmealDto) {
        //保存套餐的基本信息到套餐表setmeal
        this.save(setmealDto);
        Long setmealId = setmealDto.getId(); //套餐id

        //套餐菜品
        List<SetmealDish> setmealDishes = setmealDto.getSetmealDishes();
        setmealDishes = setmealDishes.stream().map((item) -> {
            item.setSetmealId(setmealId);
            return item;
        }).collect(Collectors.toList());

        setmealDishService.saveBatch(setmealDishes);
    }

    /**
     * 根据id查询套餐包含的菜品
     * @param id
     * @return
     */
    @Override
    public SetmealDto getByIdWithDish(Long id) {
        //从setmeal表查询套餐的基本信息
        Setmeal setmeal = this.getById(id);
        SetmealDto setmealDto = new SetmealDto();
        //对象拷贝,源数据地址：setmeal，目标数据地址：setmealDto；
        BeanUtils.copyProperties(setmeal,setmealDto);

        //从setmeal_dish表中查询菜品对应的套餐
        LambdaQueryWrapper<SetmealDish> queryWrapper = new LambdaQueryWrapper<>();
        //查询套餐包含的菜品
        queryWrapper.eq(SetmealDish::getSetmealId,setmeal.getId());
        //将多个菜品id封装列表
        List<SetmealDish> setmealDishes = setmealDishService.list(queryWrapper);
        //将封装好的菜品id列表赋值给setmealDto
        setmealDto.setSetmealDishes(setmealDishes);

        return setmealDto;
    }

    /**
     * 更新套餐信息以及包含的菜品信息后保存
     * @param setmealDto
     */
    @Override
    public void updateWithDish(SetmealDto setmealDto) {
        //更新setmeal表基本信息
        this.updateById(setmealDto);
        //清理当前套餐包含的菜品数据：setmeal_dish表的delete操作
        LambdaQueryWrapper<SetmealDish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SetmealDish::getSetmealId,setmealDto.getId());
        setmealDishService.remove(queryWrapper);
        //添加当前提交过来的菜品数据：setmeal_dish表insert操作
        List<SetmealDish> setmealDishes = setmealDto.getSetmealDishes();
        setmealDishes = setmealDishes.stream().map((item) -> {
            item.setSetmealId(setmealDto.getId());
            return item;
        }).collect(Collectors.toList());

        setmealDishService.saveBatch(setmealDishes);
    }

    @Override
    @Transactional
    public void removeIds(List<Long> ids) {
        //1.查询是否是启售状态
        LambdaQueryWrapper<Setmeal> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Setmeal::getId,ids);
        queryWrapper.eq(Setmeal::getStatus,1);
        int countStatus = setmealService.count(queryWrapper);
        if (countStatus == 1){
            throw new CustomException("当前套餐正在启售状态，不能删除");
        }

        //2.先删除套餐包含的菜品
        LambdaQueryWrapper<SetmealDish> setmealDishLambdaQueryWrapper = new LambdaQueryWrapper<>();
        setmealDishLambdaQueryWrapper.in(SetmealDish::getSetmealId,ids);
        setmealDishService.remove(setmealDishLambdaQueryWrapper);

        //3.删除setmeal表中的普通属性
        for (Long id : ids){
            setmealService.removeById(id);
        }
    }

    /**
     * 根据前端传过来的status参数，批量起售、停售菜品
     * @param status
     * @param ids
     */
    @Override
    public void updateStatus(Integer status, List<Long> ids) {
        LambdaQueryWrapper<Setmeal> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Setmeal::getId,ids);
        queryWrapper.eq(Setmeal::getStatus,status);
        int countStatus = this.count(queryWrapper);

        //先判断状态，避免重复操作
        if (countStatus == ids.size()){
            if (status == 1){
                throw new CustomException("当前套餐正在起售状态,无需重复操作");
            }else {
                throw new CustomException("当前套餐正在停售状态,无需重复操作");
            }
        }

        // 开始执行更新
        Setmeal setmeal = new Setmeal();
        setmeal.setStatus(status);
        LambdaQueryWrapper<Setmeal> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.in(Setmeal::getId,ids);
        this.update(setmeal,updateWrapper);
    }
}
