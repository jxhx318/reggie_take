package com.example.reggie_take_out.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.reggie_take_out.common.R;
import com.example.reggie_take_out.dto.DishDto;
import com.example.reggie_take_out.dto.SetmealDto;
import com.example.reggie_take_out.entity.Category;
import com.example.reggie_take_out.entity.Setmeal;
import com.example.reggie_take_out.service.CategoryService;
import com.example.reggie_take_out.service.SetmealDishService;
import com.example.reggie_take_out.service.SetmealService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 套餐管理
 */
@RestController
@Slf4j
@RequestMapping("/setmeal")
public class SetmealController {

    @Resource
    private SetmealService setmealService;

    @Resource
    private SetmealDishService setmealDishService;

    @Resource
    private CategoryService categoryService;

    /**
     * 套餐信息分页查询
     * @param page
     * @param pageSize
     * @param name
     * @return
     */
    @GetMapping("/page")
    public R<Page> page(int page,int pageSize,String name){
        //构造分页构造器对象
        Page<Setmeal> pageInfo = new Page<>();
        Page<SetmealDto> setmealDtoPage = new Page<>();

        //条件构造器
        LambdaQueryWrapper<Setmeal> queryWrapper = new LambdaQueryWrapper<>();
        //添加过滤条件,当name不为空时才查询
        queryWrapper.like(StringUtils.isNotEmpty(name),Setmeal::getName,name);
        //添加排序条件
        queryWrapper.orderByDesc(Setmeal::getStatus).orderByDesc(Setmeal::getCreateTime).orderByDesc(Setmeal::getUpdateTime).orderByDesc(Setmeal::getName);

        //执行分页查询
        setmealService.page(pageInfo,queryWrapper);

        //对象拷贝,源数据地址：pageInfo，目标数据地址：setmealDtoPage；不需要拷贝的数据："records"
        BeanUtils.copyProperties(pageInfo,setmealDtoPage,"records");
        //将Dish实体类的数据取出
        List<Setmeal> records = pageInfo.getRecords();

        //将records的数据赋值给list
        List<SetmealDto> list = records.stream().map((item) -> {
            SetmealDto setmealDto = new SetmealDto();

            //对象拷贝,源数据地址：item，目标数据地址：setmealDto；
            BeanUtils.copyProperties(item,setmealDto);

            //获取菜品分类id
            Long categoryId = item.getCategoryId();
            //根据菜品分类id查询category表的id，
            Category category = categoryService.getById(categoryId);

            if (category !=null){
                //根据id查询category表对应的name
                String categoryName = category.getName();
                //将查出的name赋值给dishDTO的categoryName
                setmealDto.setCategoryName(categoryName);
            }
            return setmealDto;
        }).collect(Collectors.toList());

        //将list的数据赋值给dishDtoPage
        setmealDtoPage.setRecords(list);

        return R.success(setmealDtoPage);
    }

    /**
     * 调用setmealService自定义的saveWithSetmealDish方法，新增套餐
     * @param setmealDto
     * @return
     */
    @PostMapping
    public R<String> save(@RequestBody SetmealDto setmealDto){
        setmealService.saveWithSetmealDish(setmealDto);
        return R.success("新增套餐成功");
    }

    /**
     * 根据id查询套餐信息和包含的菜品信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public R<SetmealDto> getById(@PathVariable Long id){
        SetmealDto setmealDto = (SetmealDto) setmealService.getByIdWithDish(id);
        return R.success(setmealDto);
    }

    /**
     * 调用SetmealService的自定义updateWithDish方法，修改套餐
     * @param setmealDto
     * @return
     */
    @PutMapping
    public R<String> update(@RequestBody SetmealDto setmealDto){
        log.info(setmealDto.toString());
        setmealService.updateWithDish(setmealDto);
        return R.success("修改套餐成功");
    }

    /**
     * 调用SetmealService的方法，删除套餐
     * @param ids
     * @return
     */
    @DeleteMapping
    public R<String> deleteSetmeal(@RequestParam List<Long> ids){
        setmealService.removeIds(ids);
        return R.success("套餐删除成功");
    }

    /**
     * 调用setmealService的方法，根据传过来的status参数，批量起售、停售菜品
     * @param status
     * @param ids
     * @return
     */
    @PostMapping("/status/{status}")
    public R<String> updateStatus(@PathVariable Integer status,@RequestParam List<Long> ids){
        setmealService.updateStatus(status, ids);
        return R.success("状态修改成功");
    }

    @GetMapping("/list")
    public R<List<Setmeal>> setmealList(Setmeal setmeal){
        LambdaQueryWrapper<Setmeal> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(setmeal.getCategoryId() !=null,Setmeal::getCategoryId,setmeal.getCategoryId());
        queryWrapper.eq(setmeal.getStatus() !=null,Setmeal::getStatus,setmeal.getStatus());
        queryWrapper.orderByDesc(Setmeal::getUpdateTime);

        List<Setmeal> list = setmealService.list(queryWrapper);
        return R.success(list);
    }
}
