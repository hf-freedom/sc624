package com.property.repair.dto;

import lombok.Data;

import java.util.Map;

@Data
public class PartsApplyRequest {
    private String orderId;
    private Map<String, Integer> parts;
}
