<template>
  <div class="home">
    <h2 style="margin-bottom: 20px">欢迎使用物业报修派工系统</h2>
    
    <el-row :gutter="20" style="margin-bottom: 30px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #409EFF">{{ stats.totalOrders || 0 }}</div>
            <div class="stat-label">总报修单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #67C23A">{{ stats.completedOrders || 0 }}</div>
            <div class="stat-label">已完成</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #E6A23C">{{ stats.pendingOrders || 0 }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #F56C6C">{{ stats.processingOrders || 0 }}</div>
            <div class="stat-label">处理中</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>维修人员列表</span>
            </div>
          </template>
          <el-table :data="workers" stripe>
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="phone" label="电话" width="120" />
            <el-table-column prop="skills" label="技能">
              <template #default="{ row }">
                <el-tag v-for="skill in row.skills" :key="skill" size="small" style="margin-right: 5px">
                  {{ skill }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '空闲' ? 'success' : 'warning'" size="small">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>配件库存</span>
            </div>
          </template>
          <el-table :data="parts" stripe>
            <el-table-column prop="name" label="名称" width="150" />
            <el-table-column prop="stock" label="库存" width="80" />
            <el-table-column prop="reserved" label="已预留" width="80" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column label="可用库存">
              <template #default="{ row }">
                <el-tag :type="row.stock - row.reserved > 10 ? 'success' : 'warning'" size="small">
                  {{ row.stock - row.reserved }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const stats = ref({})
const workers = ref([])
const parts = ref([])

const loadData = async () => {
  try {
    const [statsRes, workersRes, partsRes] = await Promise.all([
      axios.get('/api/statistics'),
      axios.get('/api/workers'),
      axios.get('/api/parts')
    ])
    stats.value = statsRes.data
    workers.value = workersRes.data
    parts.value = partsRes.data
  } catch (error) {
    console.error('加载数据失败', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.stat-card {
  text-align: center;
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 10px;
}
.stat-label {
  font-size: 14px;
  color: #909399;
}
</style>
