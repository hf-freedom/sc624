<template>
  <div class="statistics">
    <h2 style="margin-bottom: 20px">数据统计</h2>
    
    <el-row :gutter="20" style="margin-bottom: 30px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <el-icon size="32" color="#409EFF"><Document /></el-icon>
            <div class="stat-value">{{ stats.totalOrders || 0 }}</div>
            <div class="stat-label">总报修单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <el-icon size="32" color="#67C23A"><CircleCheck /></el-icon>
            <div class="stat-value">{{ stats.completedOrders || 0 }}</div>
            <div class="stat-label">已完成</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <el-icon size="32" color="#E6A23C"><Timer /></el-icon>
            <div class="stat-value">{{ stats.pendingOrders || 0 }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <el-icon size="32" color="#F56C6C"><Loading /></el-icon>
            <div class="stat-value">{{ stats.processingOrders || 0 }}</div>
            <div class="stat-label">处理中</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>响应时间</span>
          </template>
          <div style="text-align: center; padding: 30px 0">
            <div style="font-size: 48px; font-weight: bold; color: #409EFF">
              {{ stats.avgResponseTime || 0 }}
            </div>
            <div style="color: #909399; margin-top: 10px">平均响应时间 (分钟)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>维修时长</span>
          </template>
          <div style="text-align: center; padding: 30px 0">
            <div style="font-size: 48px; font-weight: bold; color: #67C23A">
              {{ stats.avgCompleteTime || 0 }}
            </div>
            <div style="color: #909399; margin-top: 10px">平均完成时长 (分钟)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>客户满意度</span>
          </template>
          <div style="text-align: center; padding: 30px 0">
            <div style="font-size: 48px; font-weight: bold; color: #E6A23C">
              {{ stats.avgRating || 0 }}
            </div>
            <div style="color: #909399; margin-top: 10px">平均评分 (满分5分)</div>
            <div style="margin-top: 15px">
              <el-rate :model-value="stats.avgRating || 0" disabled show-score text-color="#ff9900" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>维修人员绩效</span>
          </template>
          <el-table :data="workers" stripe>
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="totalOrders" label="接单总数" width="100" />
            <el-table-column prop="completedOrders" label="已完成" width="100" />
            <el-table-column label="完成率" width="120">
              <template #default="{ row }">
                <el-progress 
                  :percentage="row.totalOrders > 0 ? Math.round(row.completedOrders / row.totalOrders * 100) : 0" 
                  :stroke-width="10"
                />
              </template>
            </el-table-column>
            <el-table-column prop="status" label="当前状态">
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
              <span>配件申请记录</span>
              <el-tag type="warning" v-if="pendingPartsCount > 0" size="small">
                {{ pendingPartsCount }} 条待处理
              </el-tag>
            </div>
          </template>
          <el-table :data="partsApplications" stripe>
            <el-table-column prop="workerName" label="申请人" width="100" />
            <el-table-column label="申请配件" min-width="200" show-overflow-tooltip>
              <template #default="{ row }">
                <el-tag 
                  v-for="(qty, id) in row.parts" 
                  :key="id" 
                  :type="isPartInsufficient(row, id) ? 'danger' : ''"
                  size="small" 
                  style="margin-right: 5px"
                >
                  {{ getPartName(id) }} x{{ qty }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="库存状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.hasInsufficientParts" type="danger" size="small">库存不足</el-tag>
                <el-tag v-else type="success" size="small">库存充足</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="维修计时" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.repairPaused" type="warning" size="small">已暂停</el-tag>
                <el-tag v-else size="small">正常</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="审批状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '待审批' ? 'warning' : 'success'" size="small">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="applyTime" label="申请时间" width="160" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { Document, CircleCheck, Timer, Loading } from '@element-plus/icons-vue'

const stats = ref({})
const workers = ref([])
const partsApplications = ref([])
const partsMap = ref({})

const pendingPartsCount = computed(() => {
  return partsApplications.value.filter(a => a.status === '待审批').length
})

const getPartName = (id) => {
  return partsMap.value[id] || id
}

const isPartInsufficient = (row, partId) => {
  if (!row.insufficientPartsDetail || row.insufficientPartsDetail.length === 0) {
    return false
  }
  return row.insufficientPartsDetail.some(item => item.partId === partId)
}

const loadData = async () => {
  try {
    const [statsRes, workersRes, partsRes, appsRes] = await Promise.all([
      axios.get('/api/statistics'),
      axios.get('/api/workers'),
      axios.get('/api/parts'),
      axios.get('/api/parts-applications')
    ])
    stats.value = statsRes.data
    workers.value = workersRes.data
    partsApplications.value = appsRes.data
    
    partsRes.data.forEach(p => {
      partsMap.value[p.id] = p.name
    })
  } catch (error) {
    console.error('加载失败', error)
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
.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}
.stat-value {
  font-size: 36px;
  font-weight: bold;
  margin: 15px 0 10px 0;
  color: #303133;
}
.stat-label {
  font-size: 14px;
  color: #909399;
}
</style>
