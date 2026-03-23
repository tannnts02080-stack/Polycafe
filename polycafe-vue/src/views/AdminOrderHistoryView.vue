<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-7xl mx-auto">

      <!-- Header -->
      <div class="flex flex-col lg:flex-row items-start justify-between gap-6 mb-8">
        <div>
          <h1 class="text-3xl font-black text-white flex items-center gap-3">
            <i class="fa-solid fa-clock-rotate-left text-[#ff8c00]"></i> Lịch Sử Đơn Hàng
          </h1>
          <p class="text-gray-500 text-sm mt-1 font-medium italic">Tra cứu chi tiết hóa đơn theo ngày, nhân viên trực quầy</p>
        </div>

        <!-- Bộ lọc -->
        <div class="flex flex-col sm:flex-row gap-3 w-full lg:w-auto">
          <!-- Date Picker -->
          <div class="relative">
            <input v-model="filterDate" type="date"
                   class="w-full sm:w-[170px] bg-[#1a1a1a] border border-gray-800 rounded-2xl py-3 px-4 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all hover:border-gray-700">
            <button v-if="filterDate" @click="filterDate = ''" class="absolute right-10 top-1/2 -translate-y-1/2 text-gray-500 hover:text-red-500 text-xs">
              <i class="fa-solid fa-xmark"></i>
            </button>
          </div>

          <!-- Staff Dropdown -->
          <div class="relative">
            <select v-model="filterStaff" class="w-full sm:w-[170px] bg-[#1a1a1a] border border-gray-800 rounded-2xl py-3 px-4 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all hover:border-gray-700 appearance-none">
              <option value="">Mọi Nhân Viên</option>
              <option v-for="s in staffList" :key="s.id" :value="s.id">{{ s.name }}</option>
            </select>
            <i class="fa-solid fa-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-gray-600 pointer-events-none text-[10px]"></i>
          </div>

          <!-- Search -->
          <div class="relative">
            <i class="fa-solid fa-magnifying-glass absolute left-4 top-1/2 -translate-y-1/2 text-gray-400"></i>
            <input v-model="searchQuery" type="text" placeholder="Tìm mã đơn, tên KH..."
                   class="w-full sm:w-[220px] bg-[#1a1a1a] border border-gray-800 rounded-2xl py-3 pl-10 pr-4 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all hover:border-gray-700">
          </div>
        </div>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="py-20 text-center">
        <i class="fa-solid fa-circle-notch fa-spin text-3xl text-[#ff8c00]"></i>
        <p class="text-gray-400 mt-4">Đang tải dữ liệu...</p>
      </div>

      <template v-else>
        <!-- Summary Cards -->
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
          <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-5 text-center">
            <div class="text-3xl font-black text-white mb-1">{{ stats.totalOrders }}</div>
            <div class="text-xs text-gray-500 font-bold uppercase">Tổng Đơn</div>
          </div>
          <div class="bg-[#1a1a1a] border border-green-500/20 rounded-2xl p-5 text-center">
            <div class="text-3xl font-black text-green-500 mb-1">{{ stats.doneOrders }}</div>
            <div class="text-xs text-gray-500 font-bold uppercase">Hoàn Tất</div>
          </div>
          <div class="bg-[#1a1a1a] border border-red-500/20 rounded-2xl p-5 text-center">
            <div class="text-3xl font-black text-red-500 mb-1">{{ stats.cancelledOrders }}</div>
            <div class="text-xs text-gray-500 font-bold uppercase">Đã Hủy</div>
          </div>
          <div class="bg-[#1a1a1a] border border-[#ff8c00]/20 rounded-2xl p-5 text-center">
            <div class="text-2xl font-black text-[#ff8c00] mb-1">{{ formatPrice(stats.totalRevenue) }}</div>
            <div class="text-xs text-gray-500 font-bold uppercase">Doanh Thu</div>
          </div>
        </div>

        <!-- Empty -->
        <div v-if="filteredOrders.length === 0" class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-12 text-center">
          <i class="fa-solid fa-box-open text-4xl text-gray-600 mb-4"></i>
          <h3 class="text-xl font-bold text-white mb-2">Không tìm thấy đơn hàng nào</h3>
          <p class="text-gray-500 text-sm">Thử thay đổi bộ lọc ngày hoặc nhân viên</p>
        </div>

        <!-- Table -->
        <div v-else class="bg-[#1a1a1a] border border-gray-800 rounded-3xl overflow-hidden">
          <div class="overflow-x-auto">
            <table class="w-full text-left border-collapse">
              <thead>
                <tr class="bg-black/40 border-b border-gray-800 text-xs uppercase tracking-wider text-gray-400">
                  <th class="p-4 font-bold">Mã Đơn</th>
                  <th class="p-4 font-bold">Thời Gian</th>
                  <th class="p-4 font-bold">Nguồn</th>
                  <th class="p-4 font-bold">Khách Hàng</th>
                  <th class="p-4 font-bold">NV Trực Quầy</th>
                  <th class="p-4 font-bold">Sản Phẩm</th>
                  <th class="p-4 font-bold text-right">Tổng Tiền</th>
                  <th class="p-4 font-bold text-center">Trạng Thái</th>
                </tr>
              </thead>
              <tbody class="text-sm divide-y divide-gray-800/50">
                <tr v-for="order in filteredOrders" :key="order.id" class="hover:bg-white/5 transition-colors">
                  <td class="p-4 text-[#ff8c00] font-mono font-bold">#{{ order.id }}</td>
                  <td class="p-4 text-white">{{ formatDate(order.orderDate) }}</td>
                  <td class="p-4">
                    <span v-if="order.orderSource === 'POS'" class="inline-flex items-center gap-1 px-2 py-0.5 rounded-lg bg-purple-500/10 text-purple-400 text-xs font-bold border border-purple-500/20">
                      <i class="fa-solid fa-store text-[9px]"></i> POS
                    </span>
                    <span v-else class="inline-flex items-center gap-1 px-2 py-0.5 rounded-lg bg-blue-500/10 text-blue-400 text-xs font-bold border border-blue-500/20">
                      <i class="fa-solid fa-globe text-[9px]"></i> Online
                    </span>
                  </td>
                  <td class="p-4 text-gray-300">
                    {{ order.user?.fullName || 'Khách vãng lai' }}
                  </td>
                  <td class="p-4">
                    <span v-if="order.staff" class="inline-flex items-center gap-1.5 text-yellow-400 font-bold">
                      <i class="fa-solid fa-user-tie text-[10px]"></i>
                      {{ order.staff?.fullName }}
                    </span>
                    <span v-else class="text-gray-600 italic text-xs">--</span>
                  </td>
                  <td class="p-4 text-gray-400 text-xs max-w-[250px]">
                    <div class="mb-1">
                      <span v-for="(d, i) in order.orderDetails" :key="d.id">
                        {{ d.quantity }}x {{ d.product?.name }}<span v-if="i < order.orderDetails.length - 1">, </span>
                      </span>
                    </div>
                    <div v-if="order.voucherCode" class="text-[9px] text-green-500 font-bold bg-green-500/10 px-1.5 py-0.5 inline-block rounded border border-green-500/20 mt-1">
                      <i class="fa-solid fa-ticket"></i> Dùng mã: {{ order.voucherCode }} (-{{ formatPrice(order.discountAmount) }})
                    </div>
                  </td>
                  <td class="p-4 text-right text-white font-black">{{ formatPrice(order.totalAmount) }}</td>
                  <td class="p-4 text-center">
                    <span :class="statusClass(order.status)" class="px-3 py-1 rounded-full text-xs font-bold">
                      {{ statusLabel(order.status) }}
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </template>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';

const orders = ref([]);
const loading = ref(true);
const filterDate = ref('');
const filterStaff = ref('');
const searchQuery = ref('');

// Lấy tất cả đơn hàng
const fetchOrders = async () => {
  loading.value = true;
  try {
    const res = await api.get('/orders/admin/all');
    if (res.data.success) orders.value = res.data.data;
  } catch (err) {
    console.error("Lỗi tải đơn hàng:", err);
  } finally {
    loading.value = false;
  }
};

// Danh sách nhân viên (tự động trích từ dữ liệu đơn hàng)
const staffList = computed(() => {
  const staffs = new Map();
  orders.value.forEach(o => {
    if (o.staff && o.staff.id) {
      staffs.set(o.staff.id, { id: o.staff.id, name: o.staff.fullName });
    }
  });
  return Array.from(staffs.values());
});

// Đơn hàng đã lọc
const filteredOrders = computed(() => {
  let list = orders.value;

  // Lọc theo từ khóa
  if (searchQuery.value.trim()) {
    const q = searchQuery.value.toLowerCase();
    list = list.filter(o =>
      o.id.toString().includes(q) ||
      (o.user?.fullName || '').toLowerCase().includes(q) ||
      (o.staff?.fullName || '').toLowerCase().includes(q)
    );
  }

  // Lọc theo ngày
  if (filterDate.value) {
    list = list.filter(o => {
      if (!o.orderDate) return false;
      return o.orderDate.split('T')[0] === filterDate.value;
    });
  }

  // Lọc theo nhân viên
  if (filterStaff.value) {
    list = list.filter(o => o.staff && o.staff.id === filterStaff.value);
  }

  return list;
});

// Thống kê dựa theo bộ lọc hiện tại
const stats = computed(() => {
  const list = filteredOrders.value;
  return {
    totalOrders: list.length,
    doneOrders: list.filter(o => o.status === 'DONE').length,
    cancelledOrders: list.filter(o => o.status === 'CANCELLED').length,
    totalRevenue: list.filter(o => o.status === 'DONE').reduce((s, o) => s + (o.totalAmount || 0), 0)
  };
});

const statusLabel = (s) => {
  const map = { 'PENDING': 'Chờ xử lý', 'COOKING': 'Đang pha', 'READY': 'Chờ lấy', 'DONE': 'Hoàn tất', 'CANCELLED': 'Đã hủy' };
  return map[s] || s;
};

const statusClass = (s) => {
  const map = {
    'PENDING': 'bg-gray-800 text-gray-400',
    'COOKING': 'bg-blue-600/20 text-blue-400',
    'READY': 'bg-yellow-500/20 text-yellow-400',
    'DONE': 'bg-green-600/20 text-green-400',
    'CANCELLED': 'bg-red-600/20 text-red-400'
  };
  return map[s] || 'bg-gray-800 text-gray-400';
};

const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0);
const formatDate = (d) => d ? new Date(d).toLocaleString('vi-VN') : '';

onMounted(fetchOrders);
</script>
