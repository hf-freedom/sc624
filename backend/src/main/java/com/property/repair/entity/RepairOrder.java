package com.property.repair.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class RepairOrder {
    private String id;
    private String ownerId;
    private String ownerName;
    private String building;
    private String room;
    private String phone;
    private String type;
    private String description;
    private String emergencyLevel;
    private String status;
    private String workerId;
    private String workerName;
    private LocalDateTime submitTime;
    private LocalDateTime assignTime;
    private LocalDateTime arriveTime;
    private LocalDateTime completeTime;
    private LocalDateTime confirmTime;
    private List<String> parts = new ArrayList<>();
    private Integer rating;
    private String comment;
    private Boolean partsApplied = false;
    private LocalDateTime partsApplyTime;
    private Boolean partsInsufficient = false;
    private Boolean repairPaused = false;
    private LocalDateTime repairPauseTime;
    private LocalDateTime repairResumeTime;
    private String upgradeManager;
    private LocalDateTime upgradeTime;
    private Boolean autoConfirm = false;
}

