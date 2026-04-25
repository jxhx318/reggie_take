package com.example.reggie_take_out.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.reggie_take_out.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService extends IService<ShoppingCart> {

    //查看购物车内的商品
    public List<ShoppingCart> cartList();

    //一键清空购物车内的商品
    public void cartClean();

    //删除购物车内的商品
    public void cartSub(ShoppingCart shoppingCart);
}
