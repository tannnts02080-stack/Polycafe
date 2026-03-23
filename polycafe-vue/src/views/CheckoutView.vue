<template>
  <main class="min-h-screen bg-[#111111] py-12 px-4">
    <div class="max-w-2xl mx-auto">

      <!-- Header -->
      <div class="flex items-center gap-3 mb-8">
        <router-link to="/cart" class="text-gray-500 hover:text-[#ff8c00] transition-colors">
          <i class="fa-solid fa-arrow-left"></i>
        </router-link>
        <div>
          <h1 class="text-2xl font-black text-white">Xác Nhận Đơn Hàng</h1>
          <p class="text-gray-500 text-sm">Kiểm tra và hoàn tất đơn hàng</p>
        </div>
      </div>

      <!-- Chưa đăng nhập -->
      <div v-if="!authStore.isAuthenticated" class="text-center py-16 bg-[#1a1a1a] border border-gray-800 rounded-2xl">
        <i class="fa-solid fa-lock text-4xl text-[#ff8c00] mb-4"></i>
        <p class="text-white font-bold text-lg mb-2">Cần đăng nhập để đặt hàng</p>
        <router-link to="/login" class="inline-block mt-4 bg-[#ff8c00] text-white font-bold px-8 py-3 rounded-xl hover:bg-[#e67e22] transition-all">
          Đăng nhập ngay
        </router-link>
      </div>

      <div v-else>
        <!-- Review danh sách món -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl mb-4 divide-y divide-gray-800">
          <div class="p-4 border-b border-gray-800">
            <h2 class="text-white font-bold flex items-center gap-2">
              <i class="fa-solid fa-list-ul text-[#ff8c00]"></i> Danh sách món
            </h2>
          </div>
          <div v-for="item in cartStore.items" :key="item.id" class="flex items-center gap-4 p-4">
            <div class="w-12 h-12 rounded-xl overflow-hidden bg-gray-800 flex-shrink-0">
              <img v-if="item.imageUrl" :src="item.imageUrl" class="w-full h-full object-cover">
              <div v-else class="w-full h-full flex items-center justify-center">
                <i class="fa-solid fa-mug-hot text-gray-600 text-sm"></i>
              </div>
            </div>
            <div class="flex-1">
              <p class="text-white text-sm font-medium">{{ item.name }}</p>
              <p class="text-gray-500 text-xs">x{{ item.quantity }} × {{ formatPrice(item.price) }}</p>
            </div>
            <p class="text-[#ff8c00] font-bold text-sm">{{ formatPrice(item.price * item.quantity) }}</p>
          </div>
        </div>

        <!-- Ghi chú & thông tin -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-5 mb-4 space-y-4">
          <h2 class="text-white font-bold flex items-center gap-2 border-b border-gray-800 pb-3">
            <i class="fa-solid fa-pen text-[#ff8c00]"></i> Ghi chú
          </h2>
          <textarea v-model="note" rows="3" placeholder="Ít đá, ít đường, ..." maxlength="200"
                    class="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] resize-none placeholder-gray-600"></textarea>
        </div>

        <!-- Voucher -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-5 mb-4">
          <h2 class="text-white font-bold flex items-center gap-2 mb-4">
            <i class="fa-solid fa-ticket text-[#ff8c00]"></i> Mã giảm giá
          </h2>
          <div class="flex gap-2">
            <input v-model="voucherCode" type="text" placeholder="Nhập mã (Ví dụ: POLYCAFE)" 
                   class="flex-1 bg-gray-900 border border-gray-700 rounded-xl px-4 py-2 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] placeholder-gray-600">
            <button @click="applyVoucher" 
                    class="bg-[#ff8c00]/10 text-[#ff8c00] border border-[#ff8c00]/30 px-4 py-2 rounded-xl font-bold text-sm hover:bg-[#ff8c00] hover:text-white transition-all whitespace-nowrap">
              Áp dụng
            </button>
          </div>
          <p v-if="voucherMsg" :class="voucherMsg.type === 'success' ? 'text-green-400' : 'text-red-400'" class="text-[10px] mt-2 ml-1">
            {{ voucherMsg.text }}
          </p>
        </div>

        <!-- Tổng tiền -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-5 mb-4">
          <div class="flex justify-between text-sm text-gray-400 mb-2">
            <span>Tạm tính</span>
            <span>{{ formatPrice(cartStore.totalPrice) }}</span>
          </div>
          <div v-if="discount > 0" class="flex justify-between text-sm text-green-400 mb-2">
            <span>Giảm giá ({{ selectedVoucher?.code }})</span>
            <span>-{{ formatPrice(discount) }}</span>
          </div>
          <div class="flex justify-between font-bold text-lg border-t border-gray-800 pt-3">
            <span class="text-white">Tổng cộng</span>
            <span class="text-[#ff8c00] text-2xl font-black">{{ formatPrice(finalTotal) }}</span>
          </div>
        </div>

        <!-- Thông báo lỗi -->
        <div v-if="error" class="mb-4 bg-red-500/10 border border-red-500/30 text-red-400 p-3 rounded-xl text-sm flex items-center gap-2">
          <i class="fa-solid fa-circle-exclamation"></i> {{ error }}
        </div>

        <!-- Nút đặt hàng -->
        <button @click="handleOrder" :disabled="loading || cartStore.items.length === 0"
                class="w-full py-4 bg-[#ff8c00] hover:bg-[#e67e22] disabled:opacity-50 text-white font-black rounded-xl transition-all flex items-center justify-center gap-2 shadow-[0_0_20px_rgba(255,140,0,0.3)] hover:shadow-[0_0_30px_rgba(255,140,0,0.5)] text-lg">
          <i v-if="loading" class="fa-solid fa-circle-notch fa-spin"></i>
          <i v-else class="fa-solid fa-check-double"></i>
          {{ loading ? 'Đang đặt hàng...' : 'Xác nhận đặt hàng' }}
        </button>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import { useCartStore } from '../stores/cart';
import api from '../services/api';

const router = useRouter();
const authStore = useAuthStore();
const cartStore = useCartStore();
const note = ref('');
const voucherCode = ref('');
const voucherMsg = ref(null);
const selectedVoucher = ref(null);
const discount = ref(0);
const loading = ref(false);
const error = ref('');

const finalTotal = computed(() => Math.max(0, cartStore.totalPrice - discount.value));

const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p);

const applyVoucher = async () => {
  if (!voucherCode.value) return;
  try {
    const res = await api.get(`/vouchers/check/${voucherCode.value}`, {
      params: { orderAmount: cartStore.totalPrice }
    });
    if (res.data.success) {
      selectedVoucher.value = res.data.data;
      discount.value = res.data.data.discountAmount;
      voucherMsg.value = { type: 'success', text: `Đã áp dụng mã giảm giá ${formatPrice(discount.value)}!` };
    } else {
      voucherMsg.value = { type: 'error', text: res.data.message };
      discount.value = 0;
      selectedVoucher.value = null;
    }
  } catch (err) {
    voucherMsg.value = { type: 'error', text: 'Lỗi khi kiểm tra mã giảm giá.' };
  }
};

const handleOrder = async () => {
  if (!authStore.isAuthenticated) return;
  error.value = '';
  loading.value = true;
  try {
    const payload = {
      note: note.value.trim(),
      totalAmount: finalTotal.value,
      voucherCode: selectedVoucher.value?.code || null,
      orderDetails: cartStore.items.map(i => ({
        productId: i.id,
        quantity: i.quantity,
        priceAtTimeOfPurchase: i.price
      }))
    };
    const res = await api.post('/orders', payload);
    if (res.data.success) {
      cartStore.clearCart();
      router.push('/orders');
    }
  } catch (e) {
    error.value = e.response?.data?.message || 'Lỗi đặt hàng. Vui lòng thử lại!';
  } finally {
    loading.value = false;
  }
};
</script>
