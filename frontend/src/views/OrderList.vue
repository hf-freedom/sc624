<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>报修单列表</span>
          <el-button type="primary" size="small" @click="loadOrders">刷新</el-button>
        </div>
      </template>
      
      <el-table :data="orders" stripe border>
        <el-table-column prop="id" label="单号" width="180" show-overflow-tooltip />
        <el-table-column prop="ownerName" label="业主" width="80" />
        <el-table-column label="地址" width="120">
          <template #default="{ row }">{{ row.building }}{{ row.room }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="110" />
        <el-table-column prop="type" label="类型" width="80" />
        <el-table-column prop="emergencyLevel" label="紧急程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getEmergencyType(row.emergencyLevel)" size="small">
              {{ row.emergencyLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.status }}
            </el-tag>
            <el-tag v-if="row.autoConfirm" type="info" size="small" style="margin-left: 5px">
              自动确认
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="workerName" label="维修人员" width="90" />
        <el-table-column prop="submitTime" label="提交时间" width="160" />
        <el-table-column prop="completeTime" label="完成时间" width="160" />
        <el-table-column label="评分与评价" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div v-if="row.rating">
              <el-rate :model-value="row.rating" disabled size="small" />
              <span style="margin-left: 8px; font-size: 12px">{{ row.rating }}分</span>
              <el-tag v-if="row.autoConfirm" type="info" size="small" style="margin-left: 8px">
                系统默认评价
              </el-tag>
            </div>
            <div v-if="row.comment" style="font-size: 12px; color: #909399; margin-top: 4px">
              {{ row.comment }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="确认时间" width="160">
          <template #default="{ row }">
            <span v-if="row.confirmTime">{{ row.confirmTime }}</span>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column label="升级状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.upgradeManager" type="danger" size="small">
              已升级
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const orders = ref([])

const getEmergencyType = (level) => {
  switch (level) {
    case '紧急': return 'danger'
    case '较急': return 'warning'
    default: return 'info'
  }
}

const getStatusType = (status) => {
  switch (status) {
    case '已完成': return 'success'
    case '处理中': return 'warning'
    case '待确认': return 'info'
    default: return ''
  }
}

const loadOrders = async () => {
  try {
    const res = await axios.get('/api/orders')
    orders.value = res.data
  } catch (error) {
    console.error('加载失败', error)
  }
}

onMounted(() => {
  loadOrders()
})
</script>
