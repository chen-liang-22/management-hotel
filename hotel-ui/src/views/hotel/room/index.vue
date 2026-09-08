<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="房型管理" name="type"><RoomType /></el-tab-pane>
      <el-tab-pane label="房间管理" name="room"><Room /></el-tab-pane>
      <el-tab-pane label="房态管理" name="status"><RoomStatus /></el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import RoomType from './RoomType.vue'
import Room from './Room.vue'
import RoomStatus from './RoomStatus.vue'

const activeTab = ref('type')
</script>

<style scoped>
:deep(.page-container) { padding: 0; }
:deep(.table-card) { box-shadow: none; }
</style>
