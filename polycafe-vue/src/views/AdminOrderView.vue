<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-6xl mx-auto">
      
      <!-- Header -->
      <!-- Header Row (OCD Balanced & Right-Aligned Actions) -->
      <div class="flex flex-col lg:flex-row items-start justify-between gap-6 mb-8">
        <!-- Tiêu đề bên trái -->
        <div class="flex-shrink-0 pt-2">
          <h1 class="text-3xl font-black text-white flex items-center gap-3">
            <i class="fa-solid fa-clipboard-list text-[#ff8c00]"></i> Quản Lý Đơn Hàng
          </h1>
          <p class="text-gray-500 text-sm mt-1 font-medium italic">PolyCafe Operation Dashboard</p>
        </div>

        <!-- Toàn bộ cụm thao tác (Căn Phải 100%) -->
        <div class="w-full lg:w-auto flex flex-col items-start lg:items-end gap-4">
          
          <!-- Hàng 1: Search Bar & Date/Staff Filters (Trên - Phải) -->
          <div class="flex flex-col sm:flex-row w-full lg:w-auto gap-3">
            <div class="relative w-full lg:w-[350px]">
              <i class="fa-solid fa-magnifying-glass absolute left-4 top-1/2 -translate-y-1/2 text-gray-400"></i>
              <input v-model="searchQuery" 
                     type="text" 
                     placeholder="Tìm tên KH, Mã đơn..."
                     class="w-full bg-[#1a1a1a] border border-gray-800 rounded-2xl py-3.5 pl-11 pr-4 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all hover:border-gray-700">
            </div>
            
            <div class="flex gap-2 w-full sm:w-auto">
              <!-- Lọc Ngày -->
              <div class="relative w-full sm:w-[150px]">
                <input v-model="filterDate" 
                       type="date" 
                       class="w-full bg-[#1a1a1a] border border-gray-800 rounded-2xl py-3.5 px-3 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all hover:border-gray-700 custom-date-input">
                <button v-if="filterDate" @click="filterDate = ''" class="absolute right-9 top-1/2 -translate-y-1/2 text-gray-500 hover:text-red-500 text-xs">
                  <i class="fa-solid fa-xmark"></i>
                </button>
              </div>

              <!-- Lọc Nhân Viên -->
              <div class="relative w-full sm:w-[150px]">
                <select v-model="filterStaff" class="w-full bg-[#1a1a1a] border border-gray-800 rounded-2xl py-3.5 px-3 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all hover:border-gray-700 appearance-none">
                  <option value="">Mọi NV trực</option>
                  <option v-for="staff in staffList" :key="staff.id" :value="staff.id">{{ staff.name }}</option>
                </select>
                <i class="fa-solid fa-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-gray-600 pointer-events-none text-[10px]"></i>
              </div>
            </div>
          </div>

          <!-- Hàng 2: Filters & Actions (Dưới - Phải) -->
          <div class="flex flex-wrap items-center justify-end gap-3">
            
            <!-- Nhóm Status Filters -->
            <div class="flex flex-wrap items-center gap-1.5 p-1 bg-black/20 rounded-2xl border border-white/5">
              <button v-for="s in statusFiltersWithCounts" :key="s.value"
                      @click="currentFilter = s.value"
                      :class="currentFilter === s.value ? 'bg-[#ff8c00] text-white shadow-lg shadow-[#ff8c00]/20' : 'text-gray-500 hover:text-white hover:bg-white/5'"
                      class="px-4 py-2 rounded-xl text-xs font-bold transition-all flex items-center gap-2">
                {{ s.label }}
                <span v-if="s.count > 0" 
                      :class="currentFilter === s.value ? 'bg-white text-[#ff8c00]' : 'bg-gray-800 text-gray-400'"
                      class="px-2 py-0.5 rounded-full text-[10px] min-w-[20px] text-center">
                  {{ s.count }}
                </span>
              </button>
            </div>

            <!-- Nút Action biệt lập -->
            <button @click="hideOldCancelled = !hideOldCancelled"
                    :class="hideOldCancelled ? 'text-red-500 bg-red-500/10 border-red-500/20' : 'text-gray-500 bg-[#1a1a1a] border-gray-800'"
                    class="h-[42px] px-4 rounded-xl text-xs font-bold border transition-all flex items-center gap-2 hover:scale-105 active:scale-95">
              <i class="fa-solid" :class="hideOldCancelled ? 'fa-eye-slash' : 'fa-eye'"></i>
              {{ hideOldCancelled ? 'Ẩn > 24h' : 'Hiện hết' }}
            </button>
          </div>

        </div>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="py-20 text-center">
        <i class="fa-solid fa-circle-notch fa-spin text-3xl text-[#ff8c00]"></i>
      </div>

      <!-- Không có đơn -->
      <div v-else-if="filteredOrders.length === 0" class="bg-[#1a1a1a] border border-gray-800 rounded-3xl py-20 text-center">
        <i class="fa-solid fa-box-open text-5xl text-gray-800 mb-4"></i>
        <p class="text-gray-500">Không tìm thấy đơn hàng nào.</p>
      </div>

      <!-- Danh sách đơn hàng -->
      <div v-else class="grid gap-4">
        <div v-for="order in filteredOrders" :key="order.id" 
             class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-5 hover:border-[#ff8c00]/30 transition-all group">
          <div class="flex flex-col lg:flex-row gap-6">
            
            <!-- Cột trái: Thông tin đơn -->
            <div class="flex-1">
              <div class="flex items-center gap-3 mb-3">
                <span class="bg-gray-800 text-gray-300 px-3 py-1 rounded-lg text-xs font-bold">#{{ order.id }}</span>
                <span :class="statusClass(order.status)" class="px-3 py-1 rounded-lg text-xs font-bold uppercase">
                  {{ statusLabel(order.status) }}
                </span>
                <div class="flex flex-col text-[10px] text-gray-600 ml-auto text-right">
                   <span>Đặt lúc: {{ formatDate(order.orderDate) }}</span>
                   <span v-if="order.status !== 'PENDING'" class="text-[#ff8c00]/60">
                     {{ statusLabel(order.status) }} lúc: {{ formatDate(order.updatedAt) }}
                   </span>
                </div>
              </div>
              
              <div class="flex items-center gap-4 mb-4 bg-black/20 p-3 rounded-2xl border border-white/5">
                <div class="w-10 h-10 rounded-full bg-[#ff8c00]/10 text-[#ff8c00] flex items-center justify-center font-bold flex-shrink-0">
                  <i v-if="!order.user" class="fa-solid fa-user-ghost"></i>
                  <span v-else>{{ order.user.fullName?.[0] || 'U' }}</span>
                </div>
                <div class="flex-1">
                  <div class="flex items-center gap-2">
                    <p class="text-white font-bold text-sm">{{ order.user?.fullName || 'Khách vãng lai' }}</p>
                    <span class="text-[9px] text-gray-400 bg-gray-800 px-2.5 py-0.5 rounded-md font-bold uppercase tracking-widest">{{ order.orderSource }}</span>
                  </div>
                  <p class="text-gray-500 text-xs mt-0.5">{{ order.user?.email || 'Chưa đăng ký' }}</p>
                </div>

                <!-- Block Staff Phụ Trách -->
                <div v-if="order.staff" class="pl-4 border-l border-gray-800 flex flex-col items-end text-right">
                  <p class="text-[9px] text-gray-600 uppercase font-black tracking-widest mb-1"><i class="fa-solid fa-headset mr-1"></i> Nhân Viên Trực</p>
                  <p class="text-[#ff8c00] font-bold text-sm">{{ order.staff.fullName }}</p>
                </div>
              </div>

              <!-- Chi tiết món -->
              <div class="space-y-2 bg-black/20 rounded-xl p-3 border border-white/5">
                <div v-for="item in order.orderDetails" :key="item.id" class="flex justify-between text-xs">
                  <span class="text-gray-400">x{{ item.quantity }} {{ item.product?.name }}</span>
                  <span class="text-gray-300">{{ formatPrice(item.priceAtTimeOfPurchase) }}</span>
                </div>
                <div v-if="order.voucherCode" class="pt-2 mt-2 border-t border-gray-800 flex justify-between text-[10px]">
                  <span class="text-green-500">Mã giảm giá: {{ order.voucherCode }}</span>
                  <span class="text-green-500">-{{ formatPrice(order.discountAmount) }}</span>
                </div>
                <div class="pt-2 mt-2 border-t border-gray-800 flex justify-between font-bold text-sm">
                  <span class="text-white">Tổng cộng</span>
                  <span class="text-[#ff8c00]">{{ formatPrice(order.totalAmount) }}</span>
                </div>
              </div>
              
              <p v-if="order.note" class="mt-3 text-xs text-gray-500 italic">
                <i class="fa-solid fa-pen-to-square"></i> Ghi chú: {{ order.note }}
              </p>
            </div>

            <!-- Cột phải: Hành động (Căn giữa vùng trống) -->
            <div class="lg:w-56 flex flex-col justify-center gap-3 lg:border-l lg:border-white/5 lg:pl-6">
              <p class="text-[10px] text-gray-600 font-black uppercase tracking-wider text-center lg:text-left mb-1">Cập nhật trạng thái</p>
              
              <template v-if="order.status === 'PENDING'">
                <button @click="updateStatus(order.id, 'COOKING')" 
                        class="w-full py-2.5 bg-blue-600 hover:bg-blue-500 text-white rounded-xl text-xs font-bold transition-all">
                  <i class="fa-solid fa-fire-burner mr-2"></i> Pha chế
                </button>
              </template>

              <template v-if="order.status === 'COOKING'">
                <button @click="updateStatus(order.id, 'READY')" 
                        class="w-full py-2.5 bg-yellow-500 hover:bg-yellow-400 text-black rounded-xl text-xs font-bold transition-all">
                  <i class="fa-solid fa-bell mr-2"></i> Chờ lấy
                </button>
              </template>

              <template v-if="order.status === 'READY'">
                <button @click="updateStatus(order.id, 'DONE')" 
                        class="w-full py-2.5 bg-green-600 hover:bg-green-500 text-white rounded-xl text-xs font-bold transition-all">
                  <i class="fa-solid fa-check mr-2"></i> Hoàn tất
                </button>
              </template>

              <button v-if="['PENDING', 'COOKING'].includes(order.status)"
                      @click="updateStatus(order.id, 'CANCELLED')" 
                      class="w-full py-2.5 border border-red-500/30 text-red-500 hover:bg-red-500 hover:text-white rounded-xl text-xs font-bold transition-all">
                Hủy đơn
              </button>
            </div>

          </div>
        </div>
      </div>

    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';

const orders = ref([]);
const loading = ref(true);
const currentFilter = ref('ALL');
const searchQuery = ref('');
const filterDate = ref('');
const filterStaff = ref('');
const hideOldCancelled = ref(true);

const staffList = computed(() => {
  const staffs = new Map();
  orders.value.forEach(o => {
    if (o.staff && o.staff.id) {
      staffs.set(o.staff.id, { id: o.staff.id, name: o.staff.fullName });
    }
  });
  return Array.from(staffs.values());
});

const statusFilters = [
  { label: 'Tất cả', value: 'ALL' },
  { label: 'Chờ xử lý', value: 'PENDING' },
  { label: 'Đang pha', value: 'COOKING' },
  { label: 'Chờ lấy', value: 'READY' },
  { label: 'Xong', value: 'DONE' },
  { label: 'Đã hủy', value: 'CANCELLED' },
];

const baseFilteredOrders = computed(() => {
  let list = orders.value;
  
  // 1. Tìm kiếm (Search)
  if (searchQuery.value.trim()) {
    const q = searchQuery.value.toLowerCase();
    list = list.filter(o => 
      o.id.toString().includes(q) ||
      (o.user?.fullName || '').toLowerCase().includes(q) ||
      (o.user?.email || '').toLowerCase().includes(q)
    );
  }

  // 2. Lọc theo khoảng ngày (Date Picker)
  if (filterDate.value) {
    const selectedDateStr = filterDate.value; // YYYY-MM-DD
    list = list.filter(o => {
      if (!o.orderDate) return false;
      const orderDateStr = o.orderDate.split('T')[0];
      return orderDateStr === selectedDateStr;
    });
  }

  // 3. Lọc theo Nhân Viên Trực Quầy
  if (filterStaff.value) {
    list = list.filter(o => o.staff && o.staff.id === filterStaff.value);
  }

  // 4. Logic ẩn đơn hủy cũ (trên 24h)
  if (hideOldCancelled.value) {
    const now = new Date();
    list = list.filter(o => {
      if (o.status !== 'CANCELLED') return true;
      const cancelledDate = new Date(o.updatedAt || o.orderDate);
      const diffHours = (now - cancelledDate) / (1000 * 60 * 60);
      return diffHours < 24;
    });
  }
  
  return list;
});

const statusFiltersWithCounts = computed(() => {
  return statusFilters.map(sf => ({
    ...sf,
    count: sf.value === 'ALL' 
      ? baseFilteredOrders.value.length 
      : baseFilteredOrders.value.filter(o => o.status === sf.value).length
  }));
});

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

const updateStatus = async (orderId, status) => {
  try {
    const res = await api.patch(`/orders/admin/${orderId}/status`, { status });
    if (res.data.success) {
      // Cập nhật local state
      const idx = orders.value.findIndex(o => o.id === orderId);
      if (idx !== -1) {
        orders.value[idx].status = status;
        orders.value[idx].updatedAt = new Date().toISOString();
      }
    }
  } catch (err) {
    alert("Lỗi cập nhật trạng thái!");
  }
};

const filteredOrders = computed(() => {
  let list = baseFilteredOrders.value;
  
  // Lọc theo trạng thái tab
  if (currentFilter.value !== 'ALL') {
    list = list.filter(o => o.status === currentFilter.value);
  }
  
  return list;
});

const statusLabel = (s) => {
  const map = {
    'PENDING': 'Chờ xử lý',
    'COOKING': 'Đang pha chế',
    'READY': 'Chờ lấy',
    'DONE': 'Hoàn tất',
    'CANCELLED': 'Đã hủy'
  };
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
const formatDate = (d) => new Date(d).toLocaleString('vi-VN');

onMounted(fetchOrders);
</script>
