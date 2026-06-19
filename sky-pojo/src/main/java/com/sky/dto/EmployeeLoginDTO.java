package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
//来自Swagger，作用是在接口文档中描述模型类
@ApiModel(description = "员工登录时传递的数据模型")
//继承Serializable接口，作用是使类对象可以序列化，即对象可以保存到文件中，进行网络传输等等
//DTO指的是DataTransferObject，即数据传输对象，用于封装前端页面提交的数据
public class EmployeeLoginDTO implements Serializable {

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("密码")
    private String password;

}
