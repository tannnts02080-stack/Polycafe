<template>
  <div v-if="show" class="fixed inset-0 bg-black/80 backdrop-blur-md z-50 flex items-center justify-center p-4">
    <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl w-full max-w-2xl max-h-[90vh] overflow-hidden shadow-2xl flex flex-col md:flex-row relative">
      
      <!-- Nút đóng -->
      <button @click="$emit('close')" class="absolute top-4 right-4 z-10 w-10 h-10 rounded-full bg-black/50 text-white flex items-center justify-center hover:bg-[#ff8c00] transition-all">
        <i class="fa-solid fa-xmark"></i>
      </button>

      <!-- Ảnh sản phẩm (Bên trái trên Desktop) -->
      <div class="w-full md:w-1/2 aspect-square md:aspect-auto bg-gray-900">
        <img :src="product.imageUrl" class="w-full h-full object-cover" :alt="product.name">
      </div>

      <!-- Nội dung & Đánh giá (Bên phải) -->
      <div class="w-full md:w-1/2 p-6 overflow-y-auto flex flex-col">
        <div class="mb-6">
          <p class="text-[#ff8c00] text-[10px] font-bold uppercase tracking-widest mb-2">{{ product.category?.name }}</p>
          <h2 class="text-2xl font-black text-white mb-2">{{ product.name }}</h2>
          <p class="text-gray-400 text-sm leading-relaxed">{{ product.description }}</p>
        </div>

        <!-- Section Đánh giá -->
        <div class="flex-1">
          <div class="flex items-center justify-between mb-4 border-b border-gray-800 pb-2">
            <h3 class="text-sm font-bold text-white uppercase tracking-tight">Đánh giá từ khách hàng</h3>
            <div class="flex items-center gap-1 text-yellow-500 font-bold text-sm">
              <i class="fa-solid fa-star"></i>
              <span>{{ averageRating }}</span>
              <span class="text-gray-600 font-normal">({{ reviews.length }})</span>
            </div>
          </div>

          <!-- Loading Reviews -->
          <div v-if="loading" class="py-10 text-center">
            <i class="fa-solid fa-circle-notch fa-spin text-[#ff8c00] text-2xl"></i>
          </div>

          <!-- List Reviews -->
          <div v-else-if="reviews.length > 0" class="space-y-4">
            <div v-for="rev in reviews" :key="rev.id" class="p-3 bg-white/5 rounded-2xl border border-white/5">
              <div class="flex items-center justify-between mb-2">
                <div class="flex items-center gap-2">
                  <div class="w-6 h-6 rounded-full bg-gray-700 flex items-center justify-center text-[10px] font-bold text-white uppercase">
                    {{ rev.user?.fullName?.[0] || '?' }}
                  </div>
                  <span class="text-xs font-bold text-gray-300">{{ rev.user?.fullName || 'Khách hàng' }}</span>
                </div>
                <div class="flex text-[8px] text-yellow-500 gap-0.5">
                  <i v-for="s in 5" :key="s" :class="s <= rev.rating ? 'fa-solid fa-star' : 'fa-regular fa-star'"></i>
                </div>
              </div>
              <p class="text-gray-400 text-xs italic leading-relaxed">"{{ rev.comment }}"</p>
              <p class="text-[9px] text-gray-600 mt-2 text-right">{{ formatDate(rev.createdAt) }}</p>
            </div>
          </div>

          <!-- Trống -->
          <div v-else class="py-10 text-center bg-gray-900/50 rounded-2xl border border-gray-800/50">
            <i class="fa-solid fa-comment-slash text-gray-800 text-3xl mb-3"></i>
            <p class="text-gray-600 text-xs">Chưa có đánh giá nào cho món này.</p>
          </div>
        </div>

        <!-- Nút thêm vào giỏ -->
        <div class="mt-6 pt-4 border-t border-gray-800">
          <button @click="$emit('add-to-cart', product)"
                  :disabled="product.stockQuantity === 0"
                  class="w-full py-3 bg-[#ff8c00] hover:bg-[#e67e22] text-white font-bold rounded-xl transition-all shadow-[0_5px_15px_rgba(255,140,0,0.3)]">
            THÊM VÀO GIỎ - {{ formatPrice(product.price) }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue';
import api from '../services/api';

const props = defineProps({
  show: Boolean,
  product: Object
});

const emit = defineEmits(['close', 'add-to-cart']);

const reviews = ref([]);
const loading = ref(false);

const averageRating = computed(() => {
  if (reviews.value.length === 0) return '0.0';
  const sum = reviews.value.reduce((acc, r) => acc + r.rating, 0);
  return (sum / reviews.value.length).toFixed(1);
});

const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0);
const formatDate = (d) => new Date(d).toLocaleDateString('vi-VN');

const fetchReviews = async () => {
  if (!props.product?.id) return;
  loading.value = true;
  try {
    const res = await api.get(`/reviews/product/${props.product.id}`);
    if (res.data.success) reviews.value = res.data.data;
  } catch (err) {
    console.error("Lỗi tải đánh giá:", err);
  } finally {
    loading.value = false;
  }
};

watch(() => props.show, (newVal) => {
  if (newVal) fetchReviews();
});
</script>
