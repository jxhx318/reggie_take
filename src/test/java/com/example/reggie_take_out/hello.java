package com.example.reggie_take_out;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.reggie_take_out.common.R;
import com.example.reggie_take_out.entity.Employee;
import com.example.reggie_take_out.service.EmployeeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/employee")
public class hello {

    @Resource
    private EmployeeService employeeService;

    @GetMapping("/hello")
    public String helloGet(){
        return "hello";
    }

    @GetMapping("/page")
    public IPage<Employee> findAll(){
        Page<Employee> page = new Page<>(0,10);
        return employeeService.getBaseMapper().selectPage(page,null);
    }

}
