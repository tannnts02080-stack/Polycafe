<template>
  <main class="min-h-screen bg-[#0f0f0f] p-6 lg:p-10">
    <!-- Header -->
    <div class="flex flex-col md:flex-row md:items-center justify-between gap-6 mb-10">
      <div>
        <h1 class="text-3xl font-black text-white flex items-center gap-3">
          <i class="fa-solid fa-fire-burner text-orange-500"></i>
          HỆ THỐNG NHÀ BẾP (KDS)
        </h1>
        <p class="text-gray-500 text-sm mt-1 uppercase font-bold tracking-widest">Kitchen Display System — Real-time Order Tracking</p>
      </div>
      <div class="flex items-center gap-4">
        <div class="bg-black/40 border border-gray-800 rounded-2xl px-6 py-3 flex items-center gap-6">
           <div class="text-center">
              <p class="text-[10px] text-gray-500 font-black uppercase">Đang chờ</p>
              <p class="text-xl font-black text-orange-500">{{ pendingOrders.length }}</p>
           </div>
           <div class="w-px h-8 bg-gray-800"></div>
           <div class="text-center">
              <p class="text-[10px] text-gray-500 font-black uppercase">Đang pha</p>
              <p class="text-xl font-black text-blue-500">{{ cookingOrders.length }}</p>
           </div>
           <div class="w-px h-8 bg-gray-800"></div>
           <div class="text-center">
              <p class="text-[10px] text-gray-500 font-black uppercase">Chờ lấy</p>
              <p class="text-xl font-black text-green-500">{{ readyOrders.length }}</p>
           </div>
        </div>
        <button @click="loadOrders" class="w-12 h-12 rounded-2xl bg-gray-800 text-white hover:bg-gray-700 transition-all flex items-center justify-center">
           <i class="fa-solid fa-arrows-rotate" :class="{ 'fa-spin': loading }"></i>
        </button>
      </div>
    </div>

    <!-- Kitchen Grid -->
    <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-4 gap-8">
      <div v-for="order in activeOrders" :key="order.id"
           class="bg-[#1a1a1a] border-l-4 rounded-3xl overflow-hidden shadow-2xl flex flex-col transition-all hover:scale-[1.02]"
           :class="getStatusColor(order.status)">
        
        <!-- Ticket Header -->
        <div class="p-5 border-b border-white/5 flex items-center justify-between">
          <div>
            <span class="text-[10px] font-black uppercase tracking-tighter opacity-50 block">Đơn hàng #{{ order.id }}</span>
            <h3 class="text-lg font-black text-white">{{ order.user?.fullName || 'Khách vãng lai' }}</h3>
          </div>
          <div class="text-right">
            <span class="text-xs font-mono text-gray-400 block">{{ formatTime(order.orderDate) }}</span>
            <span class="text-[10px] font-black uppercase" :class="order.orderSource === 'POS' ? 'text-green-500' : 'text-blue-500'">
              {{ order.orderSource }}
            </span>
          </div>
        </div>

        <!-- Order Items -->
        <div class="flex-1 p-5 space-y-4">
          <div v-for="detail in order.orderDetails" :key="detail.id" class="flex items-start justify-between gap-4">
            <div class="flex gap-3">
              <span class="w-6 h-6 rounded-lg bg-white/10 text-white flex items-center justify-center text-xs font-black">{{ detail.quantity }}</span>
              <div>
                <p class="text-sm font-bold text-gray-200 uppercase leading-tight">{{ detail.product?.name }}</p>
                <p v-if="order.note" class="text-[10px] text-orange-400 mt-1 italic">"{{ order.note }}"</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Action Area -->
        <div class="p-5 bg-black/20 mt-auto border-t border-white/5">
          <button v-if="order.status === 'PENDING'" 
                  @click="updateStatus(order, 'COOKING')"
                  class="w-full bg-blue-600 hover:bg-blue-700 text-white py-4 rounded-2xl font-black uppercase tracking-widest text-xs transition-all flex items-center justify-center gap-2">
            <i class="fa-solid fa-mug-hot"></i> Bắt đầu pha chế
          </button>
          
          <button v-if="order.status === 'COOKING'" 
                  @click="updateStatus(order, 'READY')"
                  class="w-full bg-yellow-500 hover:bg-yellow-600 text-black py-4 rounded-2xl font-black uppercase tracking-widest text-xs transition-all flex items-center justify-center gap-2">
            <i class="fa-solid fa-bell"></i> Báo khách lấy món
          </button>

          <button v-if="order.status === 'READY'" 
                  @click="updateStatus(order, 'DONE')"
                  class="w-full bg-green-600 hover:bg-green-700 text-white py-4 rounded-2xl font-black uppercase tracking-widest text-xs transition-all flex items-center justify-center gap-2">
            <i class="fa-solid fa-check-double"></i> Hoàn tất đơn
          </button>
        </div>
      </div>

      <!-- No Orders State -->
      <div v-if="activeOrders.length === 0" class="col-span-full py-40 flex flex-col items-center justify-center text-center opacity-20">
         <i class="fa-solid fa-check-double text-9xl mb-6"></i>
         <h2 class="text-3xl font-black uppercase tracking-widest">Mọi thứ đã sẵn sàng!</h2>
         <p class="text-lg">Không còn đơn hàng nào đang chờ xử lý.</p>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed, onUnmounted } from 'vue';
import api from '../services/api';

const orders = ref([]);
const loading = ref(false);
let refreshInterval = null;

const loadOrders = async () => {
    try {
        loading.value = true;
        const res = await api.get('/orders/admin/all');
        if (res.data.success) {
            // Hiển thị cả 3 trạng thái: Chờ xử lý, Đang pha, Chờ lấy
            orders.value = res.data.data.filter(o => ['PENDING', 'COOKING', 'READY'].includes(o.status));
        }
    } catch (err) {
        console.error("Lỗi KDS:", err);
    } finally {
        loading.value = false;
    }
};

const updateStatus = async (order, newStatus) => {
    try {
        const res = await api.patch(`/orders/admin/${order.id}/status`, { status: newStatus });
        if (res.data.success) {
            order.status = newStatus;
            // Khi DONE thì xóa khỏi màn hình KDS
            if (!['PENDING', 'COOKING', 'READY'].includes(newStatus)) {
                orders.value = orders.value.filter(o => o.id !== order.id);
            }
        }
    } catch (err) {
        alert("Lỗi cập nhật: " + (err.response?.data?.message || err.message));
    }
};

const pendingOrders = computed(() => orders.value.filter(o => o.status === 'PENDING'));
const cookingOrders = computed(() => orders.value.filter(o => o.status === 'COOKING'));
const readyOrders = computed(() => orders.value.filter(o => o.status === 'READY'));
const activeOrders = computed(() => orders.value);

const getStatusColor = (status) => {
    switch(status) {
        case 'PENDING': return 'border-orange-500 shadow-orange-500/5';
        case 'COOKING': return 'border-blue-500 shadow-blue-500/5';
        case 'READY': return 'border-green-500 shadow-green-500/5';
        default: return 'border-gray-800';
    }
};

const formatTime = (date) => {
    if (!date) return '';
    return new Date(date).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
};

onMounted(() => {
    loadOrders();
    // Tự động làm mới mỗi 15 giây
    refreshInterval = setInterval(loadOrders, 15000);
});

onUnmounted(() => {
    if (refreshInterval) clearInterval(refreshInterval);
});
</script>

<style scoped>
@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.05); }
  100% { transform: scale(1); }
}
</style>
