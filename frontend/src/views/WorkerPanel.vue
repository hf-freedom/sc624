<template>
  <div class="worker-panel">
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>选择维修人员</span>
          <el-button type="primary" size="small" @click="loadOrders">刷新</el-button>
        </div>
      </template>
      <el-select v-model="selectedWorker" placeholder="请选择维修人员" style="width: 200px" @change="loadOrders">
        <el-option v-for="worker in workers" :key="worker.id" :label="worker.name" :value="worker" />
      </el-select>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>可接单 / 待处理报修单</span>
              <el-badge :value="availableOrders.length" type="primary" class="item">
                <span style="font-size: 12px; color: #909399">可接单</span>
              </el-badge>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="order in pendingOrders"
              :key="order.id"
              :type="getEmergencyColor(order.emergencyLevel)"
              :timestamp="order.submitTime"
            >
              <el-card shadow="hover" style="margin-bottom: 10px" :body-style="{ padding: '15px' }">
                <div style="font-weight: bold; margin-bottom: 8px; display: flex; justify-content: space-between; align-items: center">
                  <div>
                    {{ order.ownerName }} - {{ order.building }}{{ order.room }}
                    <el-tag size="small" style="margin-left: 10px">{{ order.type }}</el-tag>
                    <el-tag :type="getEmergencyType(order.emergencyLevel)" size="small" style="margin-left: 5px">
                      {{ order.emergencyLevel }}
                    </el-tag>
                  </div>
                  <el-tag :type="getStatusType(order.status)" size="small">{{ order.status }}</el-tag>
                </div>
                
                <p style="color: #606266; margin-bottom: 10px; font-size: 13px">{{ order.description }}</p>
                
                <div v-if="order.status === '待派工'" style="margin-bottom: 8px">
                  <el-alert title="等待系统自动派工或人工分配" type="info" :closable="false" size="small" show-icon />
                </div>
                
                <div v-if="order.status === '已派工' && order.workerId" style="margin-bottom: 8px">
                  <div style="display: flex; align-items: center; font-size: 13px; color: #606266">
                    <el-icon size="14" color="#409EFF"><User /></el-icon>
                    <span style="margin-left: 5px">
                      已派工：<strong>{{ order.workerName }}</strong>
                    </span>
                    <el-tag v-if="order.workerId === selectedWorker?.id" type="success" size="mini" style="margin-left: 10px">
                      分配给我
                    </el-tag>
                  </div>
                </div>

                <div v-if="order.status === '已派工'">
                  <el-button 
                    type="primary" 
                    size="small" 
                    @click="acceptOrder(order.id)"
                    :disabled="order.workerId && order.workerId !== selectedWorker?.id"
                  >
                    <el-icon size="12"><Check /></el-icon>
                    {{ order.workerId === selectedWorker?.id ? '确认接单' : (order.workerId ? '已分配他人' : '抢单') }}
                  </el-button>
                  <span v-if="order.workerId && order.workerId !== selectedWorker?.id" style="color: #909399; font-size: 12px; margin-left: 10px">
                    该报修单已分配给其他维修人员
                  </span>
                </div>

                <div v-else-if="order.status === '处理中'">
                  <div style="margin-bottom: 10px; padding: 8px 12px; background: #f0f9ff; border-radius: 4px; border-left: 3px solid #409EFF">
                    <div style="display: flex; align-items: center; font-size: 13px; color: #409EFF; font-weight: bold">
                      <el-icon size="14"><Lock /></el-icon>
                      <span style="margin-left: 5px">处理人已锁定：{{ order.workerName }}</span>
                    </div>
                    <div v-if="order.arriveTime" style="font-size: 12px; color: #67C23A; margin-top: 5px">
                      <el-icon size="12"><Position /></el-icon>
                      已到场，到场时间：{{ order.arriveTime }}
                    </div>
                    <div v-else style="font-size: 12px; color: #E6A23C; margin-top: 5px">
                      <el-icon size="12"><Clock /></el-icon>
                      等待维修人员到场确认
                    </div>
                  </div>

                  <div v-if="order.repairPaused" style="margin-bottom: 10px">
                    <el-alert 
                      title="维修计时已暂停" 
                      type="warning" 
                      :closable="false" 
                      show-icon 
                      size="small"
                    >
                      <template #default>
                        <p style="font-size: 12px">
                          暂停原因：配件库存不足，等待采购
                        </p>
                        <p style="font-size: 12px; margin-top: 3px">
                          暂停时间：{{ order.repairPauseTime }}
                        </p>
                      </template>
                    </el-alert>
                  </div>

                  <div v-if="order.partsApplied && !order.repairPaused" style="margin-bottom: 10px">
                    <el-alert 
                      title="已申请配件" 
                      type="info" 
                      :closable="false" 
                      show-icon 
                      size="small"
                    >
                      <template #default>
                        <p style="font-size: 12px">
                          申请时间：{{ order.partsApplyTime }}
                        </p>
                      </template>
                    </el-alert>
                  </div>

                  <el-button type="success" size="small" @click="arriveOrder(order.id)" :disabled="!!order.arriveTime">
                    <el-icon size="12"><Position /></el-icon>
                    {{ order.arriveTime ? '已到场' : '确认到场' }}
                  </el-button>
                  <el-button 
                    type="warning" 
                    size="small" 
                    @click="openPartsDialog(order)" 
                    style="margin-left: 10px"
                    :disabled="order.partsApplied"
                  >
                    <el-icon size="12"><Tools /></el-icon>
                    {{ order.partsApplied ? '已申请配件' : '申请配件' }}
                  </el-button>
                  <el-button 
                    type="primary" 
                    size="small" 
                    @click="completeOrder(order.id)" 
                    style="margin-left: 10px"
                    :disabled="order.repairPaused"
                  >
                    <el-icon size="12"><Finished /></el-icon>
                    {{ order.repairPaused ? '维修暂停中' : '完成维修' }}
                  </el-button>
                </div>
              </el-card>
            </el-timeline-item>
            <el-timeline-item v-if="pendingOrders.length === 0">
              <p style="color: #909399; text-align: center; padding: 20px">暂无待处理报修单</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card style="margin-bottom: 20px">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>待业主确认</span>
              <el-tag type="warning" size="small" v-if="confirmingOrders.length > 0">
                {{ confirmingOrders.length }} 条待确认
              </el-tag>
            </div>
          </template>
          <el-table :data="confirmingOrders" stripe>
            <el-table-column prop="ownerName" label="业主" width="80" />
            <el-table-column label="地址" width="100">
              <template #default="{ row }">{{ row.building }}{{ row.room }}</template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="80" />
            <el-table-column prop="completeTime" label="完成时间" width="160" />
            <el-table-column label="距自动确认" width="120">
              <template #default="{ row }">
                <el-tag :type="getConfirmCountdownType(row.completeTime)" size="small">
                  {{ getConfirmCountdown(row.completeTime) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="confirmOrder(row)">
                  业主确认
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>已完成记录</span>
              <el-tag type="success" size="small" v-if="completedOrders.length > 0">
                {{ completedOrders.length }} 条已完成
              </el-tag>
            </div>
          </template>
          <el-table :data="completedOrders" stripe size="small">
            <el-table-column prop="ownerName" label="业主" width="80" />
            <el-table-column label="地址" width="100">
              <template #default="{ row }">{{ row.building }}{{ row.room }}</template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="80" />
            <el-table-column label="确认方式" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.autoConfirm" type="info" size="small">系统自动确认</el-tag>
                <el-tag v-else type="success" size="small">业主手动确认</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="评价结果" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">
                <div v-if="row.rating">
                  <el-rate :model-value="row.rating" disabled size="small" />
                  <span style="margin-left: 5px; font-size: 12px">{{ row.rating }}分</span>
                </div>
                <div v-if="row.comment" style="font-size: 12px; color: #909399; margin-top: 4px">
                  {{ row.comment }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="confirmTime" label="确认时间" width="160" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="partsDialogVisible" title="申请配件" width="600px">
      <el-form label-width="80px">
        <el-form-item label="选择配件">
          <div v-for="part in parts" :key="part.id" style="margin-bottom: 15px">
            <div style="display: flex; align-items: center; justify-content: space-between">
              <el-checkbox v-model="selectedParts[part.id]" @change="checkStock">
                {{ part.name }}
              </el-checkbox>
              <span style="font-size: 12px; color: #909399">
                可用: <strong :style="{ color: (part.stock - part.reserved) > 5 ? '#67C23A' : '#E6A23C' }">
                  {{ part.stock - part.reserved }} {{ part.unit || '个' }}
                </strong>
              </span>
            </div>
            <div v-if="selectedParts[part.id]" style="margin-top: 8px; padding-left: 25px">
              <el-input-number
                v-model="partQuantities[part.id]"
                :min="1"
                :max="part.stock + 10"
                size="small"
                @change="checkStock"
              />
              <span 
                v-if="getPartAvailable(part.id) < (partQuantities[part.id] || 0)"
                style="margin-left: 10px; font-size: 12px; color: #F56C6C"
              >
                <el-icon size="12"><Warning /></el-icon>
                库存不足，需申请采购
              </span>
            </div>
          </div>
        </el-form-item>
      </el-form>

      <div v-if="stockCheckResult.partsStatus.length > 0" style="margin-top: 15px">
        <el-divider content-position="left">库存校验结果</el-divider>
        <table style="width: 100%; font-size: 13px">
          <thead>
            <tr style="background: #f5f7fa">
              <th style="padding: 8px; text-align: left">配件名称</th>
              <th style="padding: 8px; text-align: center">申请数量</th>
              <th style="padding: 8px; text-align: center">可用库存</th>
              <th style="padding: 8px; text-align: center">状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in stockCheckResult.partsStatus" :key="item.partId">
              <td style="padding: 8px">{{ item.partName }}</td>
              <td style="padding: 8px; text-align: center">{{ item.required }}</td>
              <td style="padding: 8px; text-align: center">{{ item.available }}</td>
              <td style="padding: 8px; text-align: center">
                <el-tag :type="item.sufficient ? 'success' : 'danger'" size="small">
                  {{ item.sufficient ? '充足' : '不足' }}
                </el-tag>
              </td>
            </tr>
          </tbody>
        </table>

        <div v-if="!stockCheckResult.allSufficient" style="margin-top: 15px">
          <el-alert 
            title="配件库存不足，系统已自动暂停维修计时" 
            type="warning" 
            :closable="false"
            show-icon
          >
            <template #default>
              <p style="margin-top: 5px; font-size: 12px">
                • 该报修单的维修进度已暂停记录
              </p>
              <p style="margin-top: 3px; font-size: 12px">
                • 待配件采购到货并审批通过后，系统将自动恢复计时
              </p>
              <p style="margin-top: 3px; font-size: 12px">
                • 暂停时长不计入维修响应时间统计
              </p>
            </template>
          </el-alert>
        </div>

        <div v-else style="margin-top: 15px">
          <el-alert 
            title="配件库存充足，可直接领取使用" 
            type="success" 
            :closable="false"
            show-icon
          />
        </div>
      </div>

      <template #footer>
        <el-button @click="partsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="applyParts" :loading="applyingParts">
          {{ stockCheckResult.allSufficient ? '领取配件' : '提交采购申请' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="confirmDialogVisible" title="业主确认" width="500px">
      <el-form label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="confirmForm.rating" :max="5" />
        </el-form-item>
        <el-form-item label="评价">
          <el-input v-model="confirmForm.comment" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="confirmDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConfirm">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { 
  User, Lock, Position, Clock, Tools, 
  Check, Finished, Warning, CircleCheck
} from '@element-plus/icons-vue'

let refreshTimer = null
let countdownTimer = null
const currentTime = ref(new Date())

const workers = ref([])
const orders = ref([])
const parts = ref([])
const selectedWorker = ref(null)
const selectedParts = ref({})
const partQuantities = ref({})
const partsDialogVisible = ref(false)
const confirmDialogVisible = ref(false)
const currentOrder = ref(null)
const confirmForm = ref({ rating: 5, comment: '' })
const applyingParts = ref(false)
const stockCheckResult = ref({ allSufficient: true, partsStatus: [] })

const availableOrders = computed(() => {
  if (!selectedWorker.value) return []
  return orders.value.filter(o => 
    (o.status === '已派工' && o.workerId === selectedWorker.value.id) ||
    o.status === '待派工'
  )
})

const pendingOrders = computed(() => {
  if (!selectedWorker.value) return []
  return orders.value.filter(o => 
    (o.workerId === selectedWorker.value.id && 
     (o.status === '已派工' || o.status === '处理中')) ||
    (o.status === '待派工') ||
    (o.status === '已派工')
  ).sort((a, b) => {
    const levelOrder = { '紧急': 0, '较急': 1, '一般': 2 }
    return levelOrder[a.emergencyLevel] - levelOrder[b.emergencyLevel]
  })
})

const getStatusType = (status) => {
  switch (status) {
    case '待派工': return 'info'
    case '已派工': return 'warning'
    case '处理中': return 'primary'
    default: return ''
  }
}

const confirmingOrders = computed(() => {
  return orders.value.filter(o => o.status === '待确认').sort((a, b) => 
    new Date(a.completeTime) - new Date(b.completeTime)
  )
})

const completedOrders = computed(() => {
  return orders.value.filter(o => o.status === '已完成').sort((a, b) => 
    new Date(b.confirmTime) - new Date(a.confirmTime)
  )
})

const getConfirmCountdown = (completeTime) => {
  if (!completeTime) return '-'
  const complete = new Date(completeTime)
  const diff = 24 * 60 * 60 * 1000 - (currentTime.value - complete)
  
  if (diff <= 0) return '即将自动确认'
  
  const hours = Math.floor(diff / (60 * 60 * 1000))
  const minutes = Math.floor((diff % (60 * 60 * 1000)) / (60 * 1000))
  
  if (hours > 0) {
    return `约${hours}小时${minutes}分后`
  } else {
    return `${minutes}分钟后`
  }
}

const getConfirmCountdownType = (completeTime) => {
  if (!completeTime) return ''
  const complete = new Date(completeTime)
  const diff = currentTime.value - complete
  const hours = diff / (60 * 60 * 1000)
  
  if (hours >= 23) return 'danger'
  if (hours >= 18) return 'warning'
  return ''
}

const getEmergencyColor = (level) => {
  switch (level) {
    case '紧急': return 'danger'
    case '较急': return 'warning'
    default: return 'primary'
  }
}

const getEmergencyType = (level) => {
  switch (level) {
    case '紧急': return 'danger'
    case '较急': return 'warning'
    default: return 'info'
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

const acceptOrder = async (orderId) => {
  if (!selectedWorker.value) {
    ElMessage.warning('请先选择维修人员')
    return
  }
  try {
    await axios.post(`/api/orders/${orderId}/accept?workerId=${selectedWorker.value.id}`)
    ElMessage.success('接单成功')
    loadOrders()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '接单失败')
  }
}

const arriveOrder = async (orderId) => {
  try {
    await axios.post(`/api/orders/${orderId}/arrive`)
    ElMessage.success('已确认到场')
    loadOrders()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const completeOrder = async (orderId) => {
  try {
    await axios.post(`/api/orders/${orderId}/complete`)
    ElMessage.success('维修已完成')
    loadOrders()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const getPartAvailable = (partId) => {
  const part = parts.value.find(p => p.id === partId)
  return part ? part.stock - part.reserved : 0
}

const checkStock = async () => {
  const selectedPartsData = {}
  Object.keys(selectedParts.value).forEach(key => {
    if (selectedParts.value[key]) {
      selectedPartsData[key] = partQuantities.value[key] || 1
    }
  })
  
  if (Object.keys(selectedPartsData).length === 0) {
    stockCheckResult.value = { allSufficient: true, partsStatus: [] }
    return
  }

  try {
    const res = await axios.post('/api/parts/check', {
      orderId: currentOrder.value.id,
      parts: selectedPartsData
    })
    stockCheckResult.value = res.data
  } catch (error) {
    console.error('库存校验失败', error)
  }
}

const openPartsDialog = (order) => {
  currentOrder.value = order
  selectedParts.value = {}
  partQuantities.value = {}
  stockCheckResult.value = { allSufficient: true, partsStatus: [] }
  partsDialogVisible.value = true
}

const applyParts = async () => {
  const partsData = {}
  Object.keys(selectedParts.value).forEach(key => {
    if (selectedParts.value[key]) {
      partsData[key] = partQuantities.value[key] || 1
    }
  })
  
  if (Object.keys(partsData).length === 0) {
    ElMessage.warning('请选择配件')
    return
  }

  applyingParts.value = true
  try {
    const res = await axios.post('/api/parts/apply', {
      orderId: currentOrder.value.id,
      parts: partsData
    })
    
    const result = res.data
    if (result.hasInsufficientParts) {
      ElMessage.warning({
        message: '配件库存不足，维修计时已自动暂停',
        duration: 5000
      })
    } else {
      ElMessage.success('配件库存充足，已登记领取')
    }
    
    partsDialogVisible.value = false
    loadOrders()
  } catch (error) {
    ElMessage.error('申请失败')
  } finally {
    applyingParts.value = false
  }
}

const confirmOrder = (order) => {
  currentOrder.value = order
  confirmForm.value = { rating: 5, comment: '' }
  confirmDialogVisible.value = true
}

const submitConfirm = async () => {
  try {
    await axios.post(`/api/orders/${currentOrder.value.id}/confirm`, confirmForm.value)
    ElMessage.success('确认完成')
    confirmDialogVisible.value = false
    loadOrders()
  } catch (error) {
    ElMessage.error('确认失败')
  }
}

onMounted(async () => {
  try {
    const [workersRes, partsRes] = await Promise.all([
      axios.get('/api/workers'),
      axios.get('/api/parts')
    ])
    workers.value = workersRes.data
    parts.value = partsRes.data
    if (workers.value.length > 0) {
      selectedWorker.value = workers.value[0]
    }
    loadOrders()
  } catch (error) {
    console.error('加载失败', error)
  }

  countdownTimer = setInterval(() => {
    currentTime.value = new Date()
  }, 60000)

  refreshTimer = setInterval(() => {
    loadOrders()
  }, 300000)
})

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>
