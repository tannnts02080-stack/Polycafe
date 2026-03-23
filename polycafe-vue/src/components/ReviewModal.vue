<template>
  <div v-if="show" class="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
    <div class="bg-[#1a1a1a] border border-gray-700 rounded-2xl p-6 w-full max-w-md shadow-2xl relative overflow-hidden">
      <div class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-yellow-500 to-[#ff8c00]"></div>
      
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-xl font-bold text-white flex items-center gap-2">
          <i class="fa-solid fa-star text-yellow-500"></i>
          Đánh giá sản phẩm
        </h2>
        <button @click="$emit('close')" class="text-gray-500 hover:text-white transition-colors">
          <i class="fa-solid fa-xmark text-xl"></i>
        </button>
      </div>

      <div class="mb-6 flex items-center gap-4 p-3 bg-white/5 rounded-xl border border-white/5">
        <img :src="product.imageUrl" class="w-16 h-16 rounded-lg object-cover bg-gray-800" :alt="product.name">
        <div>
          <h3 class="text-white font-bold">{{ product.name }}</h3>
          <p class="text-gray-500 text-xs truncate max-w-[200px]">{{ product.description }}</p>
        </div>
      </div>

      <div class="space-y-6">
        <!-- Chấm sao -->
        <div>
          <label class="block text-xs text-gray-400 mb-3 uppercase tracking-widest text-center">Bạn chấm mấy sao?</label>
          <div class="flex justify-center gap-3">
            <button v-for="star in 5" :key="star" 
                    @click="rating = star"
                    class="text-3xl transition-all duration-200 hover:scale-125"
                    :class="star <= rating ? 'text-yellow-500' : 'text-gray-700'">
              <i :class="star <= rating ? 'fa-solid fa-star' : 'fa-regular fa-star'"></i>
            </button>
          </div>
        </div>

        <!-- Nhận xét -->
        <div>
          <label class="block text-xs text-gray-400 mb-2 uppercase tracking-widest">Nhận xét của bạn</label>
          <textarea v-model="comment" rows="4" 
                    placeholder="Món này thế nào? Chia sẻ cảm nhận của bạn nhé..."
                    class="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-3 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] resize-none"></textarea>
        </div>

        <button @click="submit" :disabled="loading || rating === 0"
                class="w-full py-4 bg-[#ff8c00] hover:bg-[#e67e22] text-white font-black rounded-xl transition-all disabled:opacity-50 disabled:cursor-not-allowed shadow-[0_5px_15px_rgba(255,140,0,0.3)]">
          <i v-if="loading" class="fa-solid fa-circle-notch fa-spin mr-2"></i>
          GỬI ĐÁNH GIÁ 🚀
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import api from '../services/api';

const props = defineProps({
  show: Boolean,
  product: Object
});

const emit = defineEmits(['close', 'success']);

const rating = ref(0);
const comment = ref('');
const loading = ref(false);

const submit = async () => {
  if (rating.value === 0) return;
  
  loading.value = true;
  try {
    const res = await api.post('/reviews', {
      productId: props.product.id,
      rating: rating.value,
      comment: comment.value
    });
    
    if (res.data.success) {
      emit('success', 'Cảm ơn bạn đã đánh giá! ❤️');
      rating.value = 0;
      comment.value = '';
      emit('close');
    }
  } catch (err) {
    console.error("Lỗi gửi đánh giá:", err);
  } finally {
    loading.value = false;
  }
};
</script>
