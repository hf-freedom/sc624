<template>
  <div id="app">
    <el-container style="height: 100vh">
      <el-header style="background: #409EFF; color: white; font-size: 24px; line-height: 60px; padding: 0 20px">
        物业报修派工系统
      </el-header>
      <el-container>
        <el-aside width="200px" style="background: #f5f5f5">
          <el-menu
            :default-active="activeMenu"
            @select="handleSelect"
            style="border-right: none"
          >
            <el-menu-item index="/">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/submit">
              <el-icon><Edit /></el-icon>
              <span>提交报修</span>
            </el-menu-item>
            <el-menu-item index="/worker">
              <el-icon><User /></el-icon>
              <span>维修工作台</span>
            </el-menu-item>
            <el-menu-item index="/orders">
              <el-icon><List /></el-icon>
              <span>报修单列表</span>
            </el-menu-item>
            <el-menu-item index="/statistics">
              <el-icon><DataAnalysis /></el-icon>
              <span>统计分析</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main style="background: #fff; padding: 20px">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { HomeFilled, Edit, User, List, DataAnalysis } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)

const handleSelect = (index) => {
  router.push(index)
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}
</style>
