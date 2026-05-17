package com.property.repair.entity;

import lombok.Data;

@Data
public class Part {
    private String id;
    private String name;
    private Integer stock;
    private Integer reserved;
    private String unit;
}
