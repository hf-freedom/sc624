package com.property.repair.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class RepairOrderRequest {
    @NotBlank(message = "业主姓名不能为空")
    private String ownerName;
    @NotBlank(message = "楼栋不能为空")
    private String building;
    @NotBlank(message = "房间号不能为空")
    private String room;
    @NotBlank(message = "联系电话不能为空")
    private String phone;
    @NotBlank(message = "报修类型不能为空")
    private String type;
    private String description;
}
