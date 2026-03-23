<template>
  <main class="min-h-screen bg-[#111111] py-12 px-4">
    <div class="max-w-3xl mx-auto">

      <!-- Header -->
      <div class="flex items-center gap-3 mb-8">
        <router-link to="/profile" class="text-gray-500 hover:text-[#ff8c00] transition-colors">
          <i class="fa-solid fa-arrow-left"></i>
        </router-link>
        <div>
          <h1 class="text-2xl font-bold text-white">Lịch Sử Đơn Hàng</h1>
          <p class="text-gray-500 text-sm">Tất cả đơn hàng của bạn</p>
        </div>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="text-center py-20 text-gray-500">
        <i class="fa-solid fa-circle-notch fa-spin text-3xl text-[#ff8c00]"></i>
        <p class="mt-3">Đang tải đơn hàng...</p>
      </div>

      <!-- Trống -->
      <div v-else-if="orders.length === 0" class="text-center py-20 text-gray-500">
        <i class="fa-solid fa-bag-shopping text-5xl text-gray-700 mb-4"></i>
        <p class="text-lg font-medium text-gray-400">Bạn chưa có đơn hàng nào</p>
        <router-link to="/" class="mt-4 inline-block text-[#ff8c00] hover:text-white font-medium transition-colors">
          Xem Menu ngay <i class="fa-solid fa-arrow-right ml-1"></i>
        </router-link>
      </div>

      <!-- Danh sách đơn hàng -->
      <div v-else class="space-y-4">
        <div v-for="order in orders" :key="order.id"
             class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-5 hover:border-[#ff8c00]/30 transition-colors">

          <!-- Header của đơn -->
          <div class="flex items-start justify-between mb-4">
            <div>
              <p class="text-white font-bold text-lg">#{{ order.id }}</p>
              <p class="text-gray-500 text-xs mt-0.5">
                {{ formatDate(order.orderDate) }}
              </p>
            </div>
            <span :class="statusClass(order.status)"
                  class="text-xs font-bold px-3 py-1.5 rounded-full">
              {{ statusLabel(order.status) }}
            </span>
          </div>

          <!-- Chi tiết món -->
          <div class="space-y-3 mb-4 border-t border-gray-800 pt-4">
            <div v-for="detail in order.orderDetails" :key="detail.id"
                 class="flex flex-col gap-2">
              <div class="flex justify-between items-center text-sm">
                <span class="text-gray-300">
                  <span class="text-[#ff8c00] font-medium">x{{ detail.quantity }}</span>
                  {{ detail.product?.name || 'Sản phẩm' }}
                </span>
                <span class="text-gray-400">{{ formatPrice(detail.priceAtTimeOfPurchase * detail.quantity) }}</span>
              </div>
              <!-- Nút đánh giá cho từng món -->
              <div class="flex justify-end">
                <button @click="openReview(detail.product)"
                        class="text-[10px] font-bold text-[#ff8c00] bg-[#ff8c00]/10 px-3 py-1 rounded-lg hover:bg-[#ff8c00] hover:text-white transition-all">
                  <i class="fa-solid fa-star mr-1"></i> Đánh giá
                </button>
              </div>
            </div>
          </div>

          <!-- Tổng tiền -->
          <div class="flex justify-between items-center border-t border-gray-800 pt-3">
            <span class="text-gray-400 text-sm">Ghi chú: {{ order.note || 'Không có' }}</span>
            <span class="text-[#ff8c00] font-bold text-lg">{{ formatPrice(order.totalAmount) }}</span>
          </div>

          <!-- Nút Hủy Đơn (Chỉ hiện khi PENDING) -->
          <div v-if="order.status === 'PENDING'" class="mt-4 border-t border-gray-800 pt-4">
            <button @click="handleCancelOrder(order.id)"
                    class="w-full py-2.5 border border-red-500/30 text-red-500 hover:bg-red-500 hover:text-white rounded-xl text-xs font-bold transition-all flex items-center justify-center gap-2">
              <i class="fa-solid fa-rectangle-xmark"></i> Hủy đơn hàng này
            </button>
            <p class="text-[10px] text-gray-600 text-center mt-2 italic">
              * Bạn chỉ có thể hủy đơn khi quán chưa bắt đầu pha chế.
            </p>
          </div>
        </div>
      </div>
    </div>

    <!-- Review Modal -->
    <ReviewModal :show="showReviewModal" 
                 :product="selectedProduct" 
                 @close="showReviewModal = false"
                 @success="handleReviewSuccess" />

    <!-- Toast Thông báo -->
    <transition name="toast">
      <div v-if="toastMsg" class="fixed bottom-6 left-1/2 -translate-x-1/2 bg-[#1a1a1a] border border-[#ff8c00]/40 text-white px-6 py-3 rounded-2xl shadow-2xl flex items-center gap-3 z-50 animate-fadeIn">
        <i class="fa-solid fa-check-circle text-[#ff8c00]"></i>
        <span class="text-sm font-medium">{{ toastMsg }}</span>
      </div>
    </transition>
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useAuthStore } from '../stores/auth';
import api from '../services/api';
import ReviewModal from '../components/ReviewModal.vue';

const authStore = useAuthStore();
const orders = ref([]);
const loading = ref(true);
const showReviewModal = ref(false);
const selectedProduct = ref({});
const toastMsg = ref('');

const loadOrders = async () => {
  loading.value = true;
  try {
    const res = await api.get('/user/orders');
    if (res.data.success) orders.value = res.data.data;
  } catch (e) {
    console.error('Lỗi tải đơn hàng:', e);
  } finally {
    loading.value = false;
  }
};

onMounted(loadOrders);

const formatPrice = (price) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  return new Date(dateStr).toLocaleString('vi-VN');
};

const statusLabel = (status) => ({
  PENDING: '⏳ Chờ xác nhận', COOKING: '🔥 Đang pha chế',
  READY: '✅ Sẵn sàng', DONE: '🎉 Hoàn thành', CANCELLED: '❌ Đã hủy'
}[status] || status);

const statusClass = (status) => ({
  PENDING: 'bg-yellow-500/20 text-yellow-400',
  COOKING: 'bg-orange-500/20 text-orange-400',
  READY: 'bg-green-500/20 text-green-400',
  DONE: 'bg-blue-500/20 text-blue-400',
  CANCELLED: 'bg-red-500/20 text-red-400'
}[status] || 'bg-gray-500/20 text-gray-400');

const openReview = (product) => {
  selectedProduct.value = product;
  showReviewModal.value = true;
};

const handleCancelOrder = async (orderId) => {
  if (!confirm('Bạn có chắc chắn muốn hủy đơn hàng này không?')) return;
  
  try {
    const res = await api.patch(`/orders/cancel/${orderId}`);
    if (res.data.success) {
      handleReviewSuccess('Đã hủy đơn hàng thành công!');
      loadOrders(); // Tải lại danh sách
    }
  } catch (e) {
    alert(e.response?.data?.message || 'Không thể hủy đơn hàng này.');
  }
};

const handleReviewSuccess = (msg) => {
  toastMsg.value = msg;
  setTimeout(() => toastMsg.value = '', 3000);
};
</script>

<style scoped>
.toast-enter-active, .toast-leave-active { transition: all 0.3s ease; }
.toast-enter-from, .toast-leave-to { opacity: 0; transform: translate(-50%, 20px); }
</style>
