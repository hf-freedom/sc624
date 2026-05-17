package com.property.repair.service;

import com.property.repair.dto.*;
import com.property.repair.entity.*;
import com.property.repair.store.DataStore;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RepairService {

    private String determineEmergencyLevel(String type) {
        switch (type) {
            case "水电":
            case "电梯":
                return "紧急";
            case "空调":
            case "管道":
                return "较急";
            default:
                return "一般";
        }
    }

    private String getSkillFromType(String type) {
        switch (type) {
            case "水电":
                return "水电";
            case "空调":
                return "空调";
            case "管道":
                return "管道";
            case "木工":
            case "门窗":
                return "木工";
            default:
                return "水电";
        }
    }

    private Worker findMatchingWorker(String building, String type) {
        String requiredSkill = getSkillFromType(type);
        List<Worker> availableWorkers = DataStore.workers.values().stream()
                .filter(w -> "空闲".equals(w.getStatus()))
                .filter(w -> w.getSkills().contains(requiredSkill))
                .filter(w -> w.getBuildings().contains(building))
                .collect(Collectors.toList());

        if (!availableWorkers.isEmpty()) {
            return availableWorkers.get(0);
        }

        availableWorkers = DataStore.workers.values().stream()
                .filter(w -> "空闲".equals(w.getStatus()))
                .filter(w -> w.getSkills().contains(requiredSkill))
                .collect(Collectors.toList());

        if (!availableWorkers.isEmpty()) {
            return availableWorkers.get(0);
        }

        return null;
    }

    public RepairOrder createRepairOrder(RepairOrderRequest request) {
        RepairOrder order = new RepairOrder();
        order.setId(DataStore.generateId("R"));
        order.setOwnerId("O" + System.currentTimeMillis());
        order.setOwnerName(request.getOwnerName());
        order.setBuilding(request.getBuilding());
        order.setRoom(request.getRoom());
        order.setPhone(request.getPhone());
        order.setType(request.getType());
        order.setDescription(request.getDescription());
        order.setEmergencyLevel(determineEmergencyLevel(request.getType()));
        order.setStatus("待派工");
        order.setSubmitTime(LocalDateTime.now());

        Worker worker = findMatchingWorker(request.getBuilding(), request.getType());
        if (worker != null) {
            order.setWorkerId(worker.getId());
            order.setWorkerName(worker.getName());
            order.setStatus("已派工");
            order.setAssignTime(LocalDateTime.now());
            worker.setStatus("忙碌");
            worker.setTotalOrders(worker.getTotalOrders() + 1);
        }

        DataStore.repairOrders.put(order.getId(), order);
        return order;
    }

    public RepairOrder acceptOrder(String orderId, String workerId) {
        RepairOrder order = DataStore.repairOrders.get(orderId);
        if (order == null) {
            throw new RuntimeException("报修单不存在");
        }
        if (!"已派工".equals(order.getStatus())) {
            throw new RuntimeException("当前状态不能接单");
        }
        if (order.getWorkerId() != null && !order.getWorkerId().equals(workerId)) {
            throw new RuntimeException("该报修单已分配给其他维修人员");
        }

        order.setStatus("处理中");
        DataStore.repairOrders.put(orderId, order);
        return order;
    }

    public RepairOrder arriveAtSite(String orderId) {
        RepairOrder order = DataStore.repairOrders.get(orderId);
        if (order == null) {
            throw new RuntimeException("报修单不存在");
        }
        if (!"处理中".equals(order.getStatus())) {
            throw new RuntimeException("当前状态不能记录到场");
        }

        order.setArriveTime(LocalDateTime.now());
        DataStore.repairOrders.put(orderId, order);
        return order;
    }

    public Map<String, Object> checkPartsStock(PartsCheckRequest request) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> partsStatus = new ArrayList<>();
        boolean allSufficient = true;

        for (Map.Entry<String, Integer> entry : request.getParts().entrySet()) {
            String partId = entry.getKey();
            Integer requiredQty = entry.getValue();

            Part part = DataStore.parts.get(partId);
            Map<String, Object> status = new HashMap<>();
            status.put("partId", partId);
            status.put("partName", part != null ? part.getName() : "未知配件");

            if (part == null) {
                status.put("sufficient", false);
                status.put("available", 0);
                status.put("required", requiredQty);
                allSufficient = false;
            } else {
                int available = part.getStock() - part.getReserved();
                boolean sufficient = available >= requiredQty;
                status.put("sufficient", sufficient);
                status.put("available", available);
                status.put("required", requiredQty);
                if (!sufficient) {
                    allSufficient = false;
                }
            }
            partsStatus.add(status);
        }

        result.put("allSufficient", allSufficient);
        result.put("partsStatus", partsStatus);
        return result;
    }

    public PartsApplication applyParts(PartsApplyRequest request) {
        RepairOrder order = DataStore.repairOrders.get(request.getOrderId());
        if (order == null) {
            throw new RuntimeException("报修单不存在");
        }

        Map<String, Object> stockResult = checkPartsStock(request);
        boolean allSufficient = (boolean) stockResult.get("allSufficient");
        List<Map<String, Object>> partsStatus = (List<Map<String, Object>>) stockResult.get("partsStatus");
        List<Map<String, Object>> insufficientParts = partsStatus.stream()
                .filter(p -> !(boolean) p.get("sufficient"))
                .collect(Collectors.toList());

        PartsApplication app = new PartsApplication();
        app.setId(DataStore.generateId("PA"));
        app.setOrderId(request.getOrderId());
        app.setWorkerId(order.getWorkerId());
        app.setWorkerName(order.getWorkerName());
        app.setParts(request.getParts());
        app.setStatus("待审批");
        app.setApplyTime(LocalDateTime.now());
        app.setHasInsufficientParts(!allSufficient);
        app.setInsufficientPartsDetail(insufficientParts);
        app.setRepairPaused(!allSufficient);

        DataStore.partsApplications.put(app.getId(), app);
        order.setPartsApplied(true);
        order.setPartsApplyTime(LocalDateTime.now());
        order.setPartsInsufficient(!allSufficient);
        
        if (!allSufficient) {
            order.setRepairPaused(true);
            order.setRepairPauseTime(LocalDateTime.now());
        }
        
        DataStore.repairOrders.put(order.getId(), order);

        return app;
    }

    public RepairOrder completeRepair(String orderId) {
        RepairOrder order = DataStore.repairOrders.get(orderId);
        if (order == null) {
            throw new RuntimeException("报修单不存在");
        }

        order.setStatus("待确认");
        order.setCompleteTime(LocalDateTime.now());
        DataStore.repairOrders.put(orderId, order);

        Worker worker = DataStore.workers.get(order.getWorkerId());
        if (worker != null) {
            worker.setStatus("空闲");
            worker.setCompletedOrders(worker.getCompletedOrders() + 1);
        }

        return order;
    }

    public RepairOrder confirmRepair(String orderId, Integer rating, String comment) {
        RepairOrder order = DataStore.repairOrders.get(orderId);
        if (order == null) {
            throw new RuntimeException("报修单不存在");
        }
        if (!"待确认".equals(order.getStatus())) {
            throw new RuntimeException("当前状态不能确认");
        }

        order.setStatus("已完成");
        order.setConfirmTime(LocalDateTime.now());
        order.setRating(rating);
        order.setComment(comment);
        DataStore.repairOrders.put(orderId, order);

        return order;
    }

    public List<RepairOrder> getAllOrders() {
        return new ArrayList<>(DataStore.repairOrders.values());
    }

    public List<Worker> getAllWorkers() {
        return new ArrayList<>(DataStore.workers.values());
    }

    public List<Part> getAllParts() {
        return new ArrayList<>(DataStore.parts.values());
    }

    public List<PartsApplication> getAllPartsApplications() {
        return new ArrayList<>(DataStore.partsApplications.values());
    }

    public RepairOrder getOrderById(String id) {
        return DataStore.repairOrders.get(id);
    }

    public Statistics getStatistics() {
        Statistics stats = new Statistics();
        Collection<RepairOrder> orders = DataStore.repairOrders.values();

        stats.setTotalOrders(orders.size());
        stats.setCompletedOrders((int) orders.stream().filter(o -> "已完成".equals(o.getStatus())).count());
        stats.setPendingOrders((int) orders.stream().filter(o -> "待派工".equals(o.getStatus()) || "已派工".equals(o.getStatus())).count());
        stats.setProcessingOrders((int) orders.stream().filter(o -> "处理中".equals(o.getStatus())).count());

        List<RepairOrder> completedOrders = orders.stream()
                .filter(o -> "已完成".equals(o.getStatus()) && o.getAssignTime() != null)
                .collect(Collectors.toList());

        if (!completedOrders.isEmpty()) {
            double avgResponseTime = completedOrders.stream()
                    .mapToLong(o -> Duration.between(o.getSubmitTime(), o.getAssignTime()).toMinutes())
                    .average().orElse(0);
            stats.setAvgResponseTime(Math.round(avgResponseTime * 100.0) / 100.0);

            double avgCompleteTime = completedOrders.stream()
                    .filter(o -> o.getArriveTime() != null)
                    .mapToLong(o -> Duration.between(o.getArriveTime(), o.getCompleteTime()).toMinutes())
                    .average().orElse(0);
            stats.setAvgCompleteTime(Math.round(avgCompleteTime * 100.0) / 100.0);

            double avgRating = completedOrders.stream()
                    .filter(o -> o.getRating() != null)
                    .mapToInt(RepairOrder::getRating)
                    .average().orElse(0);
            stats.setAvgRating(Math.round(avgRating * 100.0) / 100.0);
        } else {
            stats.setAvgResponseTime(0.0);
            stats.setAvgCompleteTime(0.0);
            stats.setAvgRating(0.0);
        }

        return stats;
    }

    public void autoCloseTimeoutOrders() {
        LocalDateTime now = LocalDateTime.now();
        DataStore.repairOrders.values().stream()
                .filter(o -> "待确认".equals(o.getStatus()))
                .filter(o -> o.getCompleteTime() != null)
                .filter(o -> Duration.between(o.getCompleteTime(), now).toHours() >= 24)
                .forEach(o -> {
                    o.setStatus("已完成");
                    o.setConfirmTime(now);
                    o.setRating(5);
                    o.setComment("系统自动确认，默认好评");
                    o.setAutoConfirm(true);
                    DataStore.repairOrders.put(o.getId(), o);
                });
    }

    public void upgradeTimeoutOrders() {
        LocalDateTime now = LocalDateTime.now();
        DataStore.repairOrders.values().stream()
                .filter(o -> "待派工".equals(o.getStatus()) || "已派工".equals(o.getStatus()))
                .filter(o -> Duration.between(o.getSubmitTime(), now).toHours() >= 2)
                .filter(o -> o.getUpgradeManager() == null)
                .forEach(o -> {
                    o.setUpgradeManager("物业经理");
                    o.setUpgradeTime(now);
                    DataStore.repairOrders.put(o.getId(), o);
                });
    }
}
