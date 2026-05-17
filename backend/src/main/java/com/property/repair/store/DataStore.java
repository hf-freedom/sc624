package com.property.repair.store;

import com.property.repair.entity.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataStore {
    public static final Map<String, RepairOrder> repairOrders = new ConcurrentHashMap<>();
    public static final Map<String, Worker> workers = new ConcurrentHashMap<>();
    public static final Map<String, Part> parts = new ConcurrentHashMap<>();
    public static final Map<String, PartsApplication> partsApplications = new ConcurrentHashMap<>();
    public static final Map<String, Statistics> statistics = new ConcurrentHashMap<>();

    static {
        initWorkers();
        initParts();
    }

    private static void initWorkers() {
        Worker w1 = new Worker();
        w1.setId("W001");
        w1.setName("张师傅");
        w1.setPhone("13800138001");
        w1.setSkills(Arrays.asList("水电", "空调"));
        w1.setBuildings(Arrays.asList("1号楼", "2号楼"));
        w1.setStatus("空闲");
        w1.setTotalOrders(0);
        w1.setCompletedOrders(0);
        workers.put(w1.getId(), w1);

        Worker w2 = new Worker();
        w2.setId("W002");
        w2.setName("李师傅");
        w2.setPhone("13800138002");
        w2.setSkills(Arrays.asList("水电", "木工"));
        w2.setBuildings(Arrays.asList("3号楼", "4号楼"));
        w2.setStatus("空闲");
        w2.setTotalOrders(0);
        w2.setCompletedOrders(0);
        workers.put(w2.getId(), w2);

        Worker w3 = new Worker();
        w3.setId("W003");
        w3.setName("王师傅");
        w3.setPhone("13800138003");
        w3.setSkills(Arrays.asList("空调", "管道"));
        w3.setBuildings(Arrays.asList("1号楼", "3号楼", "5号楼"));
        w3.setStatus("忙碌");
        w3.setTotalOrders(5);
        w3.setCompletedOrders(5);
        workers.put(w3.getId(), w3);

        Worker w4 = new Worker();
        w4.setId("W004");
        w4.setName("赵师傅");
        w4.setPhone("13800138004");
        w4.setSkills(Arrays.asList("木工", "门窗"));
        w4.setBuildings(Arrays.asList("2号楼", "4号楼", "5号楼"));
        w4.setStatus("空闲");
        w4.setTotalOrders(0);
        w4.setCompletedOrders(0);
        workers.put(w4.getId(), w4);
    }

    private static void initParts() {
        Part p1 = new Part();
        p1.setId("P001");
        p1.setName("水龙头");
        p1.setStock(50);
        p1.setReserved(0);
        p1.setUnit("个");
        parts.put(p1.getId(), p1);

        Part p2 = new Part();
        p2.setId("P002");
        p2.setName("灯泡");
        p2.setStock(100);
        p2.setReserved(0);
        p2.setUnit("个");
        parts.put(p2.getId(), p2);

        Part p3 = new Part();
        p3.setId("P003");
        p3.setName("空调滤网");
        p3.setStock(20);
        p3.setReserved(0);
        p3.setUnit("个");
        parts.put(p3.getId(), p3);

        Part p4 = new Part();
        p4.setId("P004");
        p4.setName("水管接头");
        p4.setStock(30);
        p4.setReserved(0);
        p4.setUnit("个");
        parts.put(p4.getId(), p4);

        Part p5 = new Part();
        p5.setId("P005");
        p5.setName("门锁");
        p5.setStock(10);
        p5.setReserved(0);
        p5.setUnit("套");
        parts.put(p5.getId(), p5);
    }

    public static String generateId(String prefix) {
        return prefix + System.currentTimeMillis();
    }
}
