<template>
  <main class="min-h-screen bg-[#111111] py-12 px-4">
    <div class="max-w-3xl mx-auto">

      <!-- Header -->
      <div class="flex items-center justify-between mb-8">
        <div>
          <h1 class="text-2xl font-black text-white">🛒 Giỏ Hàng</h1>
          <p class="text-gray-500 text-sm mt-1">{{ cartStore.totalItems }} sản phẩm</p>
        </div>
        <router-link to="/menu" class="text-[#ff8c00] text-sm hover:text-white transition-colors flex items-center gap-2">
          <i class="fa-solid fa-arrow-left"></i> Tiếp tục mua hàng
        </router-link>
      </div>

      <!-- Giỏ trống -->
      <div v-if="cartStore.items.length === 0" class="text-center py-24">
        <i class="fa-solid fa-cart-shopping text-5xl text-gray-700 mb-5"></i>
        <p class="text-gray-400 text-lg font-medium mb-6">Giỏ hàng của bạn đang trống</p>
        <router-link to="/menu"
                     class="inline-flex items-center gap-2 bg-[#ff8c00] text-white font-bold px-8 py-3 rounded-xl hover:bg-[#e67e22] transition-all shadow-[0_0_15px_rgba(255,140,0,0.3)]">
          <i class="fa-solid fa-mug-hot"></i> Xem Thực Đơn
        </router-link>
      </div>

      <div v-else class="space-y-4">
        <!-- Danh sách item -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl divide-y divide-gray-800">
          <div v-for="item in cartStore.items" :key="item.id"
               class="p-4 flex items-center gap-4">

            <!-- Ảnh -->
            <div class="w-16 h-16 rounded-xl overflow-hidden bg-gray-800 flex-shrink-0">
              <img v-if="item.imageUrl" :src="item.imageUrl" class="w-full h-full object-cover" :alt="item.name">
              <div v-else class="w-full h-full flex items-center justify-center">
                <i class="fa-solid fa-mug-hot text-gray-600"></i>
              </div>
            </div>

            <!-- Info -->
            <div class="flex-1 min-w-0">
              <p class="text-white font-semibold truncate">{{ item.name }}</p>
              <p class="text-[#ff8c00] font-bold text-sm">{{ formatPrice(item.price) }}</p>
            </div>

            <!-- Điều chỉnh số lượng -->
            <div class="flex items-center gap-2 flex-shrink-0">
              <button @click="cartStore.updateQty(item.id, item.quantity - 1)"
                      class="w-8 h-8 rounded-lg bg-gray-800 hover:bg-gray-700 text-white flex items-center justify-center transition-all active:scale-95">
                <i class="fa-solid fa-minus text-xs"></i>
              </button>
              <span class="text-white font-bold w-6 text-center text-sm">{{ item.quantity }}</span>
              <button @click="cartStore.updateQty(item.id, item.quantity + 1)"
                      :disabled="item.quantity >= item.stockQuantity"
                      class="w-8 h-8 rounded-lg bg-gray-800 hover:bg-gray-700 disabled:opacity-40 text-white flex items-center justify-center transition-all active:scale-95">
                <i class="fa-solid fa-plus text-xs"></i>
              </button>
            </div>

            <!-- Tổng của item -->
            <div class="w-20 text-right flex-shrink-0">
              <p class="text-white font-bold text-sm">{{ formatPrice(item.price * item.quantity) }}</p>
            </div>

            <!-- Xóa -->
            <button @click="cartStore.removeItem(item.id)"
                    class="w-8 h-8 rounded-lg text-gray-600 hover:text-red-400 hover:bg-red-500/10 flex items-center justify-center transition-all flex-shrink-0">
              <i class="fa-solid fa-trash text-xs"></i>
            </button>
          </div>
        </div>

        <!-- Tổng cộng + Checkout -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-5">
          <div class="flex justify-between items-center mb-2 text-sm text-gray-400">
            <span>Tạm tính ({{ cartStore.totalItems }} món)</span>
            <span>{{ formatPrice(cartStore.totalPrice) }}</span>
          </div>
          <div class="flex justify-between items-center mb-5 border-t border-gray-800 pt-4">
            <span class="text-white font-bold text-lg">Tổng cộng</span>
            <span class="text-[#ff8c00] font-black text-2xl">{{ formatPrice(cartStore.totalPrice) }}</span>
          </div>

          <router-link to="/checkout"
                       class="w-full py-3 bg-[#ff8c00] hover:bg-[#e67e22] text-white font-black rounded-xl flex items-center justify-center gap-2 transition-all shadow-[0_0_15px_rgba(255,140,0,0.3)] hover:shadow-[0_0_25px_rgba(255,140,0,0.5)]">
            <i class="fa-solid fa-bag-shopping"></i> Đặt hàng ngay
          </router-link>

          <button @click="cartStore.clearCart()"
                  class="w-full mt-3 py-2.5 border border-gray-700 text-gray-400 rounded-xl text-sm hover:border-red-500/50 hover:text-red-400 transition-all">
            <i class="fa-solid fa-trash mr-1"></i> Xóa toàn bộ giỏ
          </button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { useCartStore } from '../stores/cart';
const cartStore = useCartStore();
const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p);
</script>
