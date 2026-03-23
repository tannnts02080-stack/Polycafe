<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-6xl mx-auto">
      
      <!-- Header -->
      <div class="flex flex-col md:flex-row md:items-center justify-between gap-6 mb-10">
        <div>
          <h1 class="text-3xl font-black text-white flex items-center gap-3">
            <i class="fa-solid fa-ticket text-[#ff8c00]"></i> Quản Lý Voucher
          </h1>
          <p class="text-gray-500 mt-1">
            {{ isAdmin ? 'Tạo mã giảm giá và chiến dịch khuyến mãi' : 'Kiểm tra trạng thái và thời hạn mã giảm giá' }}
          </p>
        </div>
        <button v-if="isAdmin" @click="openModal()" 
                class="bg-[#ff8c00] hover:bg-[#e67e22] text-white font-bold py-3 px-6 rounded-2xl flex items-center gap-2 transition-all shadow-[0_5px_15px_rgba(255,140,0,0.3)]">
          <i class="fa-solid fa-plus"></i> Tạo Mã Mới
        </button>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="py-20 text-center">
        <i class="fa-solid fa-circle-notch fa-spin text-3xl text-[#ff8c00]"></i>
      </div>

      <!-- Danh sách Voucher -->
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div v-for="v in vouchers" :key="v.id" 
             class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-6 relative overflow-hidden group hover:border-[#ff8c00]/40 transition-all">
          
          <!-- Trang trí nền -->
          <div class="absolute -top-10 -right-10 w-32 h-32 bg-[#ff8c00]/5 rounded-full group-hover:bg-[#ff8c00]/10 transition-colors"></div>

          <div class="relative z-10">
            <div class="flex items-center justify-between mb-4">
              <span class="bg-[#ff8c00]/20 text-[#ff8c00] px-4 py-1.5 rounded-full text-xs font-black tracking-widest uppercase">
                {{ v.code }}
              </span>
              <div class="flex gap-2" v-if="isAdmin">
                <button @click="openModal(v)" class="text-gray-500 hover:text-white transition-colors">
                  <i class="fa-solid fa-pen-to-square"></i>
                </button>
                <button @click="deleteVoucher(v.id)" class="text-gray-500 hover:text-red-500 transition-colors">
                  <i class="fa-solid fa-trash-can text-sm"></i>
                </button>
              </div>
            </div>

            <h3 class="text-2xl font-black text-white mb-1">-{{ formatPrice(v.discountAmount) }}</h3>
            <p class="text-gray-500 text-xs mb-4">Đơn tối thiểu: {{ formatPrice(v.minOrderAmount) }}</p>

            <!-- Thời gian count down -->
            <div class="bg-black/20 rounded-2xl p-3 border border-white/5 mb-6">
              <div class="flex items-center gap-2 mb-2">
                <i class="fa-regular fa-clock text-[#ff8c00] text-xs"></i>
                <span class="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Thời hạn còn lại</span>
              </div>
              <p :class="getCountdownColor(v.endDate)" class="text-sm font-bold">
                {{ getCountdown(v.endDate) }}
              </p>
            </div>

            <div class="space-y-2 mb-6 px-1">
              <div class="flex justify-between text-[11px]">
                <span class="text-gray-500">Đã dùng:</span>
                <span class="text-gray-300 font-bold">{{ v.usedCount }} / {{ v.usageLimit === -1 ? '∞' : v.usageLimit }}</span>
              </div>
              <div class="flex justify-between text-[11px]">
                <span class="text-gray-500">Ngày hết hạn:</span>
                <span class="text-gray-300 font-medium">{{ formatDate(v.endDate) }}</span>
              </div>
            </div>

            <div class="flex items-center justify-between pt-4 border-t border-gray-800">
               <span :class="v.isActive ? 'text-green-500' : 'text-red-500'" class="text-[10px] font-bold uppercase flex items-center gap-1">
                 <i class="fa-solid" :class="v.isActive ? 'fa-check-circle' : 'fa-times-circle'"></i>
                 {{ v.isActive ? 'Đang hoạt động' : 'Tạm khóa' }}
               </span>
               <button v-if="isAdmin" @click="toggleVoucher(v)" 
                       class="text-[10px] font-bold text-gray-400 hover:text-white underline uppercase">
                 {{ v.isActive ? 'Khóa mã' : 'Mở lại' }}
               </button>
            </div>
          </div>
        </div>
      </div>

    </div>

    <!-- Modal Thêm/Sửa (Chỉ Admin) -->
    <div v-if="showModal && isAdmin" class="fixed inset-0 bg-black/80 backdrop-blur-md z-[60] flex items-center justify-center p-4">
      <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl w-full max-w-md p-8 shadow-2xl relative">
        <h2 class="text-2xl font-black text-white mb-6 uppercase tracking-tight">
          {{ form.id ? 'Sửa Voucher' : 'Tạo Voucher Mới' }}
        </h2>

        <div class="space-y-4">
          <div>
            <label class="text-[10px] font-bold text-gray-500 uppercase tracking-widest block mb-2 px-1">Mã Voucher</label>
            <input v-model="form.code" type="text" placeholder="VÍ DỤ: TRUNGTHU20"
                   class="w-full bg-black/30 border border-gray-700 rounded-xl px-4 py-3 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="text-[10px] font-bold text-gray-500 uppercase tracking-widest block mb-2 px-1">Giảm Giá (VNĐ)</label>
              <input v-model="form.discountAmount" type="number"
                     class="w-full bg-black/30 border border-gray-700 rounded-xl px-4 py-3 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
            </div>
            <div>
              <label class="text-[10px] font-bold text-gray-500 uppercase tracking-widest block mb-2 px-1">Đơn Tối Thiểu</label>
              <input v-model="form.minOrderAmount" type="number"
                     class="w-full bg-black/30 border border-gray-700 rounded-xl px-4 py-3 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
            </div>
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="text-[10px] font-bold text-gray-500 uppercase tracking-widest block mb-2 px-1">Sử Dụng Tối Đa</label>
              <input v-model="form.usageLimit" type="number" placeholder="-1 = Vô hạn"
                     class="w-full bg-black/30 border border-gray-700 rounded-xl px-4 py-3 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
            </div>
            <div>
              <label class="text-[10px] font-bold text-gray-500 uppercase tracking-widest block mb-2 px-1">Ngày Hết Hạn</label>
              <input v-model="form.endDate" type="date"
                     class="w-full bg-black/30 border border-gray-700 rounded-xl px-4 py-3 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
            </div>
          </div>
        </div>

        <div class="flex gap-4 mt-8">
          <button @click="showModal = false" class="flex-1 py-3 text-gray-400 font-bold hover:text-white transition-colors uppercase text-sm">Hủy</button>
          <button @click="saveVoucher" class="flex-[2] py-3 bg-[#ff8c00] hover:bg-[#e67e22] text-white font-black rounded-xl shadow-lg transition-all uppercase text-sm">Lưu Thay Đổi</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';
import { useAuthStore } from '../stores/auth';

const authStore = useAuthStore();
const isAdmin = computed(() => authStore.user?.role === 'ADMIN');

const vouchers = ref([]);
const loading = ref(true);
const showModal = ref(false);

const form = ref({
  id: null,
  code: '',
  discountAmount: 0,
  minOrderAmount: 0,
  usageLimit: -1,
  startDate: new Date().toISOString().split('T')[0],
  endDate: '',
  isActive: true
});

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

const openModal = (v = null) => {
  if (v) {
    form.value = { 
      ...v, 
      startDate: v.startDate.split('T')[0],
      endDate: v.endDate ? v.endDate.split('T')[0] : ''
    };
  } else {
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 7);
    form.value = {
      id: null,
      code: '',
      discountAmount: 0,
      minOrderAmount: 0,
      usageLimit: -1,
      startDate: new Date().toISOString().split('T')[0],
      endDate: tomorrow.toISOString().split('T')[0],
      isActive: true
    };
  }
  showModal.value = true;
};

const saveVoucher = async () => {
  try {
    const payload = { ...form.value };
    payload.startDate = form.value.startDate + "T00:00:00";
    payload.endDate = form.value.endDate + "T23:59:59";

    let res;
    if (form.value.id) {
      res = await api.put(`/vouchers/admin/${form.value.id}`, payload);
    } else {
      res = await api.post('/vouchers/admin', payload);
    }

    if (res.data.success) {
      alert("Lưu voucher thành công!");
      showModal.value = false;
      fetchVouchers();
    }
  } catch (err) {
    alert("Lỗi khi lưu voucher!");
  }
};

const toggleVoucher = async (v) => {
  if (!confirm(`Bạn muốn ${v.isActive ? 'Khóa' : 'Mở'} mã này?`)) return;
  try {
    const res = await api.patch(`/vouchers/admin/${v.id}/toggle`);
    if (res.data.success) {
      v.isActive = !v.isActive;
    }
  } catch (err) {
    alert("Lỗi cập nhật trạng thái!");
  }
};

const deleteVoucher = async (id) => {
  if (!confirm("Đại ca có chắc muốn xóa vĩnh viễn mã này không?")) return;
  try {
    const res = await api.delete(`/vouchers/admin/${id}`);
    if (res.data.success) {
      vouchers.value = vouchers.value.filter(v => v.id !== id);
    }
  } catch (err) {
    alert("Lỗi khi xóa voucher!");
  }
};

const getCountdown = (endDate) => {
  if (!endDate) return "Không giới hạn";
  const end = new Date(endDate);
  const now = new Date();
  const diff = end - now;

  if (diff <= 0) return "Đã hết hạn";

  const days = Math.floor(diff / (1000 * 60 * 60 * 24));
  const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
  
  if (days > 0) return `Còn ${days} ngày ${hours} giờ`;
  return `Chỉ còn ${hours} giờ!`;
};

const getCountdownColor = (endDate) => {
  if (!endDate) return "text-gray-400";
  const diff = new Date(endDate) - new Date();
  if (diff <= 0) return "text-red-500";
  if (diff < (1000 * 60 * 60 * 24 * 3)) return "text-yellow-500 animate-pulse"; // Dưới 3 ngày
  return "text-green-500";
};

const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0);
const formatDate = (d) => d ? new Date(d).toLocaleDateString('vi-VN') : 'N/A';

onMounted(fetchVouchers);
</script>
