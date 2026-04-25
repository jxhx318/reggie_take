package com.example.reggie_take_out.common;

// 导入Lombok库的Data注解，用于自动生成getter、setter、toString等方法
import lombok.Data;
// 导入Java集合框架中的HashMap和Map
import java.util.HashMap;
import java.util.Map;

/**
 * 通用返回结果，服务端响应的数据最终都会封装成此对象
 * 通用的API响应结果封装类。
 * 使用泛型T，使得data字段可以承载任意类型的数据，提高代码的复用性。
 * 该类通常用于Controller层，将业务数据、状态码和提示信息统一返回给前端。
 * @param <T> 响应中主要数据的类型
 */
@Data // Lombok注解：自动生成所有字段的getter、setter、equals、hashCode、toString等方法
public class R<T> {

    /**
     * 状态码
     * 约定：1 表示操作成功，0 或其它数字表示操作失败
     */
    private Integer code;

    /**
     * 提示信息
     * 在操作失败或需要额外提示时，存放描述性信息（如错误详情）
     */
    private String msg;

    /**
     * 响应数据主体
     * 泛型T，用于承载查询结果、对象详情等主要的业务数据
     */
    private T data;

    /**
     * 动态扩展数据
     * 使用Map结构，当固定字段（data）不足以满足需求时，可在此动态添加键值对
     * 例如：分页信息、额外统计字段等
     */
    private Map<String, Object> map = new HashMap<>();

    /**
     * 成功响应的静态工厂方法
     * @param object 成功时需要返回的主要数据
     * @param <T> 数据的类型
     * @return 一个code为1，并携带了数据的R对象
     */
    public static <T> R<T> success(T object) {
        R<T> r = new R<>();
        r.data = object; // 设置返回数据
        r.code = 1;       // 设置成功状态码
        return r;
    }

    /**
     * 失败响应的静态工厂方法
     * @param msg 失败或错误的描述信息
     * @return 一个code为0，并携带了错误信息的R对象
     */
    public static R error(String msg) {
        R r = new R();
        r.msg = msg; // 设置错误信息
        r.code = 0;   // 设置失败状态码
        return r;
    }

    /**
     * 向动态数据（map）中添加键值对
     * 此方法支持链式调用，方便连续添加多个字段
     * @param key 键
     * @param value 值
     * @return 当前R对象本身
     */
    public R<T> add(String key, Object value) {
        this.map.put(key, value);
        return this; // 返回this，支持链式调用，例如：.add("total", 100).add("page", 1)
    }
}
