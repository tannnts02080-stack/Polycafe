<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-5xl mx-auto">
      <div class="flex items-center justify-between mb-8">
        <div>
          <h1 class="text-3xl font-black text-white flex items-center gap-3">
            <i class="fa-solid fa-ticket text-[#ff8c00]"></i> Kiểm Tra Voucher
          </h1>
          <p class="text-gray-500 text-sm mt-1">Xem danh sách mã giảm giá hiện có (chỉ đọc)</p>
        </div>
        <router-link to="/staff/pos" class="text-gray-400 hover:text-white bg-gray-800 px-4 py-2 rounded-xl text-sm font-bold transition-all">
          <i class="fa-solid fa-arrow-left mr-2"></i>Quay về POS
        </router-link>
      </div>

      <!-- Search -->
      <div class="relative mb-6">
        <i class="fa-solid fa-magnifying-glass absolute left-4 top-1/2 -translate-y-1/2 text-gray-400"></i>
        <input v-model="search" type="text" placeholder="Tìm mã voucher..."
               class="w-full bg-[#1a1a1a] border border-gray-800 rounded-2xl py-3.5 pl-11 pr-4 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all hover:border-gray-700">
      </div>

      <!-- Loading -->
      <div v-if="loading" class="py-20 text-center">
        <i class="fa-solid fa-circle-notch fa-spin text-3xl text-[#ff8c00]"></i>
      </div>

      <!-- Empty -->
      <div v-else-if="filtered.length === 0" class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-12 text-center">
        <i class="fa-solid fa-ticket text-4xl text-gray-600 mb-4"></i>
        <h3 class="text-xl font-bold text-white mb-2">Không tìm thấy voucher</h3>
      </div>

      <!-- Voucher Cards -->
      <div v-else class="grid gap-4">
        <div v-for="v in filtered" :key="v.id"
             class="bg-[#1a1a1a] border rounded-2xl p-5 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4"
             :class="v.isActive ? 'border-gray-800' : 'border-red-500/20 opacity-60'">
          <div class="flex items-center gap-4">
            <div class="w-14 h-14 rounded-2xl flex items-center justify-center font-black text-xl flex-shrink-0"
                 :class="v.isActive ? 'bg-[#ff8c00]/10 text-[#ff8c00]' : 'bg-gray-800 text-gray-500'">
              <i class="fa-solid fa-tag"></i>
            </div>
            <div>
              <div class="flex items-center gap-2 mb-1">
                <span class="text-white font-black text-lg tracking-wider">{{ v.code }}</span>
                <span v-if="!v.isActive" class="text-[10px] font-bold bg-red-500/20 text-red-400 px-2 py-0.5 rounded-full">TẮT</span>
                <span v-else-if="isExpired(v)" class="text-[10px] font-bold bg-yellow-500/20 text-yellow-400 px-2 py-0.5 rounded-full">HẾT HẠN</span>
                <span v-else class="text-[10px] font-bold bg-green-500/20 text-green-400 px-2 py-0.5 rounded-full">ĐANG HOẠT ĐỘNG</span>
              </div>
              <div class="text-xs text-gray-500 flex flex-wrap gap-x-4 gap-y-1">
                <span><i class="fa-solid fa-calendar mr-1"></i>{{ formatDate(v.startDate) }} → {{ formatDate(v.endDate) }}</span>
                <span><i class="fa-solid fa-cart-shopping mr-1"></i>Đơn tối thiểu: {{ formatPrice(v.minOrderAmount) }}</span>
                <span><i class="fa-solid fa-users mr-1"></i>Đã dùng: {{ v.usedCount }} / {{ v.usageLimit === -1 ? '∞' : v.usageLimit }}</span>
              </div>
            </div>
          </div>
          <div class="text-right flex-shrink-0">
            <div class="text-2xl font-black" :class="v.isActive ? 'text-[#ff8c00]' : 'text-gray-500'">
              -{{ formatPrice(v.discountAmount) }}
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

const vouchers = ref([]);
const loading = ref(true);
const search = ref('');

const fetchVouchers = async () => {
  loading.value = true;
  try {
    const res = await api.get('/vouchers/admin/all');
    if (res.data.success) vouchers.value = res.data.data;
  } catch (err) {
    console.error("Lỗi tải voucher:", err);
  } finally {
    loading.value = false;
  }
};

const filtered = computed(() => {
  if (!search.value.trim()) return vouchers.value;
  const q = search.value.toLowerCase();
  return vouchers.value.filter(v => v.code.toLowerCase().includes(q));
});

const isExpired = (v) => new Date(v.endDate) < new Date();

const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0);
const formatDate = (d) => d ? new Date(d).toLocaleDateString('vi-VN') : '';

onMounted(fetchVouchers);
</script>
