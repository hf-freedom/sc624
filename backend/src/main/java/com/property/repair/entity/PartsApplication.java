package com.property.repair.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class PartsApplication {
    private String id;
    private String orderId;
    private String workerId;
    private String workerName;
    private Map<String, Integer> parts;
    private String status;
    private LocalDateTime applyTime;
    private LocalDateTime approveTime;
    private Boolean hasInsufficientParts;
    private List<Map<String, Object>> insufficientPartsDetail;
    private Boolean repairPaused;
}

