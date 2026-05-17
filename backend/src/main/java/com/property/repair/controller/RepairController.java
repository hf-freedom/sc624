package com.property.repair.controller;

import com.property.repair.dto.*;
import com.property.repair.entity.*;
import com.property.repair.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class RepairController {

    @Autowired
    private RepairService repairService;

    @PostMapping("/orders")
    public RepairOrder createOrder(@Valid @RequestBody RepairOrderRequest request) {
        return repairService.createRepairOrder(request);
    }

    @PostMapping("/orders/{id}/accept")
    public RepairOrder acceptOrder(@PathVariable String id, @RequestParam String workerId) {
        return repairService.acceptOrder(id, workerId);
    }

    @PostMapping("/orders/{id}/arrive")
    public RepairOrder arriveAtSite(@PathVariable String id) {
        return repairService.arriveAtSite(id);
    }

    @PostMapping("/parts/check")
    public Map<String, Object> checkParts(@RequestBody PartsCheckRequest request) {
        return repairService.checkPartsStock(request);
    }

    @PostMapping("/parts/apply")
    public PartsApplication applyParts(@RequestBody PartsApplyRequest request) {
        return repairService.applyParts(request);
    }

    @PostMapping("/orders/{id}/complete")
    public RepairOrder completeRepair(@PathVariable String id) {
        return repairService.completeRepair(id);
    }

    @PostMapping("/orders/{id}/confirm")
    public RepairOrder confirmRepair(@PathVariable String id, @RequestBody ConfirmRequest request) {
        return repairService.confirmRepair(id, request.getRating(), request.getComment());
    }

    @GetMapping("/orders")
    public List<RepairOrder> getAllOrders() {
        return repairService.getAllOrders();
    }

    @GetMapping("/orders/{id}")
    public RepairOrder getOrderById(@PathVariable String id) {
        return repairService.getOrderById(id);
    }

    @GetMapping("/workers")
    public List<Worker> getAllWorkers() {
        return repairService.getAllWorkers();
    }

    @GetMapping("/parts")
    public List<Part> getAllParts() {
        return repairService.getAllParts();
    }

    @GetMapping("/parts-applications")
    public List<PartsApplication> getAllPartsApplications() {
        return repairService.getAllPartsApplications();
    }

    @GetMapping("/statistics")
    public Statistics getStatistics() {
        return repairService.getStatistics();
    }
}
