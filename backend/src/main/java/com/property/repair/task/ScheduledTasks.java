package com.property.repair.task;

import com.property.repair.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {

    @Autowired
    private RepairService repairService;

    @Scheduled(fixedRate = 60000)
    public void processTimeoutOrders() {
        repairService.autoCloseTimeoutOrders();
        repairService.upgradeTimeoutOrders();
    }
}
