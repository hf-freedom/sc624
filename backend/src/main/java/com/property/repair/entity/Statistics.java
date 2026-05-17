package com.property.repair.entity;

import lombok.Data;

@Data
public class Statistics {
    private Integer totalOrders;
    private Integer completedOrders;
    private Integer pendingOrders;
    private Integer processingOrders;
    private Double avgResponseTime;
    private Double avgCompleteTime;
    private Double avgRating;
}
