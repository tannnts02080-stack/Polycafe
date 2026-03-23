<template>
  <div class="p-6">
    <div class="flex items-center justify-between mb-8">
      <div>
        <h2 class="text-3xl font-black text-white uppercase tracking-wider">Quản lý ca làm việc</h2>
        <p class="text-gray-400 mt-2">Theo dõi các ca làm việc của nhân viên trong ngày</p>
      </div>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="flex items-center justify-center h-64">
      <div class="flex flex-col items-center gap-4">
        <i class="fa-solid fa-circle-notch fa-spin text-4xl text-[#ff8c00]"></i>
        <p class="text-gray-400 font-medium">Đang tải dữ liệu ca làm việc...</p>
      </div>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="bg-red-500/10 border border-red-500/20 rounded-2xl p-6 text-center">
      <i class="fa-solid fa-circle-exclamation text-red-500 text-3xl mb-3"></i>
      <p class="text-red-400">{{ error }}</p>
      <button @click="fetchShifts" class="mt-4 px-6 py-2 bg-red-500/20 text-red-500 rounded-xl hover:bg-red-500/30 transition-colors">
        Thử lại
      </button>
    </div>

    <!-- Empty State -->
    <div v-else-if="shifts.length === 0" class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-12 text-center">
      <div class="w-24 h-24 bg-gray-800/50 rounded-full flex items-center justify-center mx-auto mb-6">
        <i class="fa-solid fa-clipboard-list text-4xl text-gray-600"></i>
      </div>
      <h3 class="text-xl font-bold text-white mb-2">Chưa có ca làm việc nào</h3>
      <p class="text-gray-500">Các ca làm việc sẽ xuất hiện ở đây khi nhân viên bắt đầu mở ca.</p>
    </div>

    <!-- Data Table -->
    <div v-else class="bg-[#1a1a1a] border border-gray-800 rounded-3xl overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="bg-black/40 border-b border-gray-800 text-xs uppercase tracking-wider text-gray-400">
              <th class="p-4 font-bold">Mã Ca</th>
              <th class="p-4 font-bold">Nhân Viên</th>
              <th class="p-4 font-bold">Thời Gian</th>
              <th class="p-4 font-bold text-right">Tiền Đầu Ca</th>
              <th class="p-4 font-bold text-right">Doanh Thu</th>
              <th class="p-4 font-bold text-right">Thực Thua</th>
              <th class="p-4 font-bold text-right">Chênh Lệch</th>
              <th class="p-4 font-bold text-right">Giờ Làm</th>
              <th class="p-4 font-bold text-right">Lương Ca</th>
              <th class="p-4 font-bold text-center">Trạng Thái</th>
              <th class="p-4 font-bold text-center">Thao Tác</th>
            </tr>
          </thead>
          <tbody class="text-sm divide-y divide-gray-800/50">
            <tr v-for="shift in shifts" :key="shift.id" class="hover:bg-white/5 transition-colors">
              <td class="p-4 text-gray-400 font-mono">#{{ shift.id }}</td>
              <td class="p-4 text-white font-medium">
                <div class="flex items-center gap-3">
                  <div class="w-8 h-8 rounded-full bg-gray-800 flex items-center justify-center text-xs font-bold text-gray-400">
                    {{ shift.user?.fullName?.charAt(0) || 'U' }}
                  </div>
                  {{ shift.user?.fullName || 'Unknown' }}
                </div>
              </td>
              <td class="p-4">
                <div class="text-white">{{ formatDateTime(shift.startTime) }}</div>
                <div class="text-xs text-gray-500 mt-1">{{ shift.endTime ? formatDateTime(shift.endTime) : 'Đang diễn ra' }}</div>
              </td>
              <td class="p-4 text-right text-gray-300 font-medium">{{ formatPrice(shift.initialBalance) }}</td>
              <td class="p-4 text-right text-[#ff8c00] font-bold">{{ formatPrice(shift.totalRevenue || 0) }}</td>
              <td class="p-4 text-right">
                <span v-if="shift.finalBalance" class="text-green-500 font-bold">{{ formatPrice(shift.finalBalance) }}</span>
                <span v-else class="text-gray-600 italic">--</span>
              </td>
              <td class="p-4 text-right">
                <span v-if="shift.finalBalance !== null" 
                      :class="{'text-red-500 font-bold': calcDiff(shift) < 0, 'text-green-500 font-bold': calcDiff(shift) > 0, 'text-gray-400': calcDiff(shift) === 0}">
                  {{ calcDiff(shift) > 0 ? '+' : '' }}{{ formatPrice(calcDiff(shift)) }}
                </span>
                <span v-else class="text-gray-600 italic">--</span>
              </td>
              <td class="p-4 text-right">
                <span v-if="shift.hoursWorked !== null" class="text-blue-400 font-bold">{{ shift.hoursWorked }}h</span>
                <span v-else class="text-gray-600 italic">--</span>
              </td>
              <td class="p-4 text-right">
                <span v-if="shift.calculatedSalary !== null" class="text-[#ff8c00] font-black">{{ formatPrice(shift.calculatedSalary) }}</span>
                <span v-else class="text-gray-600 italic">--</span>
              </td>
              <td class="p-4 text-center">
                <span v-if="shift.status === 'OPENING'" 
                      class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-green-500/10 text-green-500 text-xs font-bold border border-green-500/20">
                  <span class="w-1.5 h-1.5 rounded-full bg-green-500 animate-pulse"></span>
                  ĐANG MỞ CA
                </span>
                <span v-else 
                      class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-gray-500/10 text-gray-400 text-xs font-bold border border-gray-500/20">
                  <i class="fa-solid fa-lock text-[10px]"></i>
                  ĐÃ ĐÓNG
                </span>
              </td>
              <td class="p-4 text-center">
                <button @click="updatePenalty(shift)" 
                        class="text-xs bg-red-500/10 text-red-500 hover:bg-red-500 hover:text-white px-3 py-1.5 rounded-lg font-bold transition-all w-28 mx-auto flex items-center justify-center gap-1"
                        :title="shift.penaltyReason || 'Chưa có phạt'">
                  <i class="fa-solid fa-gavel text-[10px]"></i>
                  Phạt {{ shift.penaltyAmount ? '(' + formatPrice(shift.penaltyAmount) + ')' : '' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '../services/api';

const shifts = ref([]);
const loading = ref(true);
const error = ref('');

const fetchShifts = async () => {
  loading.value = true;
  error.value = '';
  try {
    const res = await api.get('/shifts/all');
    if (res.data.success) {
      shifts.value = res.data.data;
    } else {
      error.value = res.data.message || 'Lỗi tải danh sách ca làm việc';
    }
  } catch (err) {
    console.error('Lỗi fetch shifts:', err);
    error.value = 'Không thể kết nối máy chủ để lấy dữ liệu ca làm việc';
  } finally {
    loading.value = false;
  }
};

const updatePenalty = async (shift) => {
  const penaltyAmountStr = prompt(`Nhập số tiền phạt cho ca #${shift.id} của nhân viên ${shift.user?.fullName}:`, shift.penaltyAmount || '');
  if (penaltyAmountStr === null) return; // Bị hủy
  
  const penaltyAmount = parseFloat(penaltyAmountStr) || 0;
  
  let penaltyReason = shift.penaltyReason || '';
  if (penaltyAmount > 0) {
    penaltyReason = prompt(`Lý do phạt cho khoản tiền ${formatPrice(penaltyAmount)}:`, shift.penaltyReason || '');
    if (penaltyReason === null) return; // Bị hủy
  }

  try {
    const res = await api.patch(`/shifts/admin/${shift.id}/penalty`, {
      penaltyAmount: penaltyAmount > 0 ? penaltyAmount : null,
      penaltyReason: penaltyAmount > 0 ? penaltyReason : null
    });
    
    if (res.data.success) {
       // Cập nhật ui
       shift.penaltyAmount = res.data.data.penaltyAmount;
       shift.penaltyReason = res.data.data.penaltyReason;
       shift.calculatedSalary = res.data.data.calculatedSalary;
       alert("Đã áp dụng tiền phạt thành công!");
    }
  } catch(err) {
    alert("Lỗi khi áp dụng tiền phạt!");
  }
};

const formatPrice = (price) => {
  if (price === undefined || price === null || isNaN(price)) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
};

// Hàm tính tiền chênh lệch
const calcDiff = (shift) => {
  if (shift.finalBalance === undefined || shift.finalBalance === null) return 0;
  
  const expected = (shift.initialBalance || 0) + (shift.totalRevenue || 0);
  return shift.finalBalance - expected;
};

const formatDateTime = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleString('vi-VN', {
    hour: '2-digit', minute: '2-digit',
    day: '2-digit', month: '2-digit', year: 'numeric'
  });
};

onMounted(() => {
  fetchShifts();
});
</script>
