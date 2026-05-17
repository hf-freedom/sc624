package com.property.repair.entity;

import lombok.Data;

import java.util.List;

@Data
public class Worker {
    private String id;
    private String name;
    private String phone;
    private List<String> skills;
    private List<String> buildings;
    private String status;
    private Integer totalOrders;
    private Integer completedOrders;
}
