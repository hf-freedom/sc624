<template>
  <div class="submit-repair">
    <el-card>
      <template #header>
        <span>提交报修单</span>
      </template>
      
      <el-form ref="formRef" :model="form" label-width="100px" style="max-width: 600px">
        <el-form-item label="业主姓名" prop="ownerName">
          <el-input v-model="form.ownerName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="楼栋" prop="building">
          <el-select v-model="form.building" placeholder="请选择楼栋" style="width: 100%">
            <el-option v-for="b in buildings" :key="b" :label="b" :value="b" />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号" prop="room">
          <el-input v-model="form.room" placeholder="请输入房间号" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="报修类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择报修类型" style="width: 100%">
            <el-option label="水电" value="水电" />
            <el-option label="空调" value="空调" />
            <el-option label="管道" value="管道" />
            <el-option label="木工" value="木工" />
            <el-option label="门窗" value="门窗" />
            <el-option label="电梯" value="电梯" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述问题"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">
            提交报修
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="showSuccess" title="报修提交成功" width="550px">
      <div style="padding: 10px 0">
        <div style="text-align: center; margin-bottom: 20px">
          <el-icon size="64" color="#67C23A"><SuccessFilled /></el-icon>
          <p style="margin-top: 15px; font-size: 18px; font-weight: bold; color: #303133">
            报修单已提交成功
          </p>
        </div>

        <el-descriptions :column="1" border style="margin-bottom: 20px">
          <el-descriptions-item label="报修单号">
            <span style="font-family: monospace">{{ createdOrder?.id }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="报修类型">
            <el-tag size="small">{{ createdOrder?.type }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="紧急程度">
            <el-tag :type="getEmergencyType(createdOrder?.emergencyLevel)" size="small">
              {{ createdOrder?.emergencyLevel }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="报修地址">
            {{ createdOrder?.building }} {{ createdOrder?.room }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="createdOrder?.workerName" style="margin-bottom: 15px">
          <div style="display: flex; align-items: center; margin-bottom: 10px">
            <el-icon color="#409EFF" style="margin-right: 8px"><User /></el-icon>
            <span style="font-weight: bold; color: #303133">系统已自动匹配维修人员</span>
          </div>
          <el-card shadow="hover" style="background: #f0f9ff; border-color: #b3d8ff">
            <div style="display: flex; justify-content: space-between; align-items: center">
              <div>
                <div style="font-size: 16px; font-weight: bold; color: #409EFF; margin-bottom: 5px">
                  {{ createdOrder.workerName }}
                </div>
                <div style="color: #606266; font-size: 13px">
                  <el-icon size="13"><Phone /></el-icon> {{ matchedWorker?.phone || '待确认' }}
                </div>
                <div style="color: #606266; font-size: 13px; margin-top: 3px">
                  <el-tag v-for="skill in matchedWorker?.skills" :key="skill" size="mini" style="margin-right: 5px">
                    {{ skill }}
                  </el-tag>
                </div>
              </div>
              <el-tag type="success" size="small">已派工</el-tag>
            </div>
          </el-card>
          <p style="color: #909399; font-size: 12px; margin-top: 10px; text-align: center">
            <el-icon size="12"><InfoFilled /></el-icon> 
            匹配依据：{{ createdOrder.building }} + {{ createdOrder.type }}工种 + 空闲状态
          </p>
        </div>

        <div v-else style="margin-bottom: 15px">
          <div style="display: flex; align-items: center; margin-bottom: 10px">
            <el-icon color="#E6A23C" style="margin-right: 8px"><Clock /></el-icon>
            <span style="font-weight: bold; color: #303133">等待人工派工</span>
          </div>
          <el-alert
            title="暂无符合条件的空闲维修人员"
            type="warning"
            description="物业管理员将尽快为您安排合适的维修人员，请耐心等待。"
            :closable="false"
            show-icon
          />
        </div>

        <div style="color: #909399; font-size: 12px; text-align: center; margin-top: 15px">
          提交时间：{{ createdOrder?.submitTime }}
        </div>
      </div>
      <template #footer>
        <el-button @click="showSuccess = false">返回</el-button>
        <el-button type="primary" @click="goToOrders">查看报修单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { SuccessFilled, User, Phone, Clock, InfoFilled } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const showSuccess = ref(false)
const createdOrder = ref(null)
const workers = ref([])

const buildings = ['1号楼', '2号楼', '3号楼', '4号楼', '5号楼']

const form = ref({
  ownerName: '',
  building: '',
  room: '',
  phone: '',
  type: '',
  description: ''
})

const matchedWorker = computed(() => {
  if (!createdOrder.value?.workerId) return null
  return workers.value.find(w => w.id === createdOrder.value.workerId)
})

const getEmergencyType = (level) => {
  switch (level) {
    case '紧急': return 'danger'
    case '较急': return 'warning'
    default: return 'info'
  }
}

const loadWorkers = async () => {
  try {
    const res = await axios.get('/api/workers')
    workers.value = res.data
  } catch (error) {
    console.error('加载维修人员失败', error)
  }
}

const submitForm = async () => {
  if (!form.value.ownerName || !form.value.building || !form.value.room || 
      !form.value.phone || !form.value.type) {
    return
  }
  
  submitting.value = true
  try {
    const res = await axios.post('/api/orders', form.value)
    createdOrder.value = res.data
    showSuccess.value = true
  } catch (error) {
    console.error('提交失败', error)
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  form.value = {
    ownerName: '',
    building: '',
    room: '',
    phone: '',
    type: '',
    description: ''
  }
}

const goToOrders = () => {
  showSuccess.value = false
  resetForm()
  router.push('/orders')
}

onMounted(() => {
  loadWorkers()
})
</script>
