<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="入住办理" name="checkin"><CheckIn /></el-tab-pane>
      <el-tab-pane label="退房结算" name="checkout"><CheckOut /></el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import CheckIn from './CheckIn.vue'
import CheckOut from './CheckOut.vue'

const activeTab = ref('checkin')
</script>

<style scoped>
:deep(.page-container) { padding: 0; }
:deep(.table-card) { box-shadow: none; }
</style>
