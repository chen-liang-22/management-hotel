<template>
  <div class="page-container">
    <el-card>
      <template #header><span>在住宾客退房</span></template>
      <el-table :data="orders" stripe v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="roomId" label="房间" width="80">
          <template #default="{ row }">{{ getRoomNumber(row.roomId) }}</template>
        </el-table-column>
        <el-table-column prop="guestName" label="宾客" width="100" />
        <el-table-column prop="checkInDate" label="入住日期" min-width="115" />
        <el-table-column prop="checkOutDate" label="原退房日期" min-width="115" />
        <el-table-column prop="actualCheckOutDate" label="实际退房日期" min-width="120">
          <template #default="{ row }">{{ row.actualCheckOutDate || '—' }}</template>
        </el-table-column>
        <el-table-column label="房费" width="100">
          <template #default="{ row }">¥{{ formatMoney(row.checkoutRoomFee ?? row.roomFee) }}</template>
        </el-table-column>
        <el-table-column prop="extraCharges" label="额外消费" width="105">
          <template #default="{ row }">¥{{ formatMoney(row.extraCharges) }}</template>
        </el-table-column>
        <el-table-column label="总价" width="100">
          <template #default="{ row }">¥{{ formatMoney(getTotalAmount(row)) }}</template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="已付（订单金额）" width="135">
          <template #default="{ row }">¥{{ formatMoney(row.paidAmount) }}</template>
        </el-table-column>
        <el-table-column prop="deposit" label="押金" width="95">
          <template #default="{ row }">¥{{ formatMoney(row.deposit) }}</template>
        </el-table-column>
        <el-table-column prop="refundedAmount" label="已退" width="90">
          <template #default="{ row }">¥{{ formatMoney(row.refundedAmount) }}</template>
        </el-table-column>
        <el-table-column prop="supplementedAmount" label="已补" width="90">
          <template #default="{ row }">¥{{ formatMoney(row.supplementedAmount) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="105" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openCheckOut(row)">办理退房</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="办理退房" width="680px">
      <el-form label-width="110px">
        <el-form-item label="实际退房日期" required>
          <el-date-picker
            v-model="checkoutDate"
            type="date"
            value-format="YYYY-MM-DD"
            :disabled-date="isInvalidCheckOutDate"
            placeholder="请选择退房日期"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ getRoomNumber(currentOrder.roomId) }}</el-descriptions-item>
        <el-descriptions-item label="宾客姓名">{{ currentOrder.guestName }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ currentOrder.checkInDate }}</el-descriptions-item>
        <el-descriptions-item label="退房晚数">{{ checkoutNights }}晚</el-descriptions-item>
        <el-descriptions-item label="实际房费">¥{{ formatMoney(checkoutRoomFee) }}</el-descriptions-item>
        <el-descriptions-item label="额外消费">¥{{ formatMoney(currentOrder.extraCharges) }}</el-descriptions-item>
        <el-descriptions-item label="总价（房费＋消费）">
          <span class="total-amount">¥{{ formatMoney(checkoutTotal) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="已付（订单金额）">¥{{ formatMoney(currentOrder.paidAmount) }}</el-descriptions-item>
        <el-descriptions-item label="押金">¥{{ formatMoney(currentOrder.deposit) }}</el-descriptions-item>
        <el-descriptions-item label="已退（计算）">¥{{ formatMoney(refundAmount) }}</el-descriptions-item>
        <el-descriptions-item label="已补（计算）">¥{{ formatMoney(supplementAmount) }}</el-descriptions-item>
      </el-descriptions>
      <p class="settlement-hint">差额按总价－已付订单金额－押金计算；结算金额为系统台账记录，不代表实际收款或退款到账。</p>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!isValidCheckOutDate" @click="doCheckOut" :loading="submitting">确认退房</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCheckedInOrders, checkOut } from '@/api/order'
import { getAllRooms } from '@/api/room'

const loading = ref(false)
const submitting = ref(false)
const orders = ref([])
const rooms = ref([])
const dialogVisible = ref(false)
const currentOrder = ref({})
const checkoutDate = ref('')

const checkoutNights = computed(() => {
  const checkInDay = toDayNumber(currentOrder.value.checkInDate)
  const checkOutDay = toDayNumber(checkoutDate.value)
  return checkInDay === null || checkOutDay === null ? 0 : Math.max(checkOutDay - checkInDay, 0)
})
const checkoutRoomFee = computed(() => Number(currentOrder.value.roomPrice || 0) * checkoutNights.value)
const checkoutTotal = computed(() => checkoutRoomFee.value + Number(currentOrder.value.extraCharges || 0))
const settlementDifference = computed(() =>
  checkoutTotal.value - Number(currentOrder.value.paidAmount || 0) - Number(currentOrder.value.deposit || 0)
)
const refundAmount = computed(() => Math.max(-settlementDifference.value, 0))
const supplementAmount = computed(() => Math.max(settlementDifference.value, 0))
const isValidCheckOutDate = computed(() => {
  const checkInDay = toDayNumber(currentOrder.value.checkInDate)
  const checkOutDay = toDayNumber(checkoutDate.value)
  return checkInDay !== null && checkOutDay !== null && checkOutDay > checkInDay
})

onMounted(() => { loadOrders(); loadRooms() })

async function loadOrders() {
  loading.value = true
  try {
    const res = await getCheckedInOrders()
    orders.value = res.data
  } finally {
    loading.value = false
  }
}

async function loadRooms() {
  const res = await getAllRooms()
  rooms.value = res.data
}

function getRoomNumber(roomId) {
  return rooms.value.find(room => room.id === roomId)?.roomNumber || '-'
}

function formatMoney(value) {
  return Number(value || 0).toFixed(2)
}

function getTotalAmount(order) {
  if (order.checkoutTotal != null) return Number(order.checkoutTotal)
  const roomFee = order.checkoutRoomFee ?? order.roomFee ?? order.totalPrice ?? 0
  return Number(roomFee) + Number(order.extraCharges || 0)
}

function toDayNumber(value) {
  if (!value) return null
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value)
  if (!match) return null
  return Date.UTC(Number(match[1]), Number(match[2]) - 1, Number(match[3])) / 86400000
}

function isInvalidCheckOutDate(date) {
  const checkInDay = toDayNumber(currentOrder.value.checkInDate)
  const dateValue = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  const selectedDay = toDayNumber(dateValue)
  return checkInDay === null || selectedDay === null || selectedDay <= checkInDay
}

function todayLocalDate() {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function openCheckOut(order) {
  currentOrder.value = order
  checkoutDate.value = todayLocalDate()
  dialogVisible.value = true
}

async function doCheckOut() {
  if (!isValidCheckOutDate.value) {
    ElMessage.error('退房日期必须晚于入住日期')
    return
  }
  const message = `本次总价 ¥${formatMoney(checkoutTotal.value)}，已付订单金额 ¥${formatMoney(currentOrder.value.paidAmount)}，押金 ¥${formatMoney(currentOrder.value.deposit)}；${supplementAmount.value > 0 ? `需补 ¥${formatMoney(supplementAmount.value)}` : refundAmount.value > 0 ? `应退 ¥${formatMoney(refundAmount.value)}` : '金额已结平'}。确认办理退房？`
  await ElMessageBox.confirm(message, '退房结算确认')
  submitting.value = true
  try {
    await checkOut(currentOrder.value.id, { checkOutDate: checkoutDate.value })
    ElMessage.success('退房办理成功')
    dialogVisible.value = false
    await loadOrders()
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.total-amount {
  color: #409eff;
  font-size: 18px;
  font-weight: 700;
}

.settlement-hint {
  margin: 14px 0 0;
  color: #909399;
  font-size: 12px;
  line-height: 1.5;
}
</style>
