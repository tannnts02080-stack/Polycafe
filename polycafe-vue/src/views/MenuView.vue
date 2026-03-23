<template>
  <main class="min-h-screen bg-[#111111]">

    <!-- Hero Banner -->
    <section class="relative py-20 px-4 text-center overflow-hidden border-b border-gray-800">
      <div class="absolute inset-0 bg-[radial-gradient(ellipse_at_top,rgba(255,140,0,0.08),transparent_60%)]"></div>
      <div class="relative z-10">
        <p class="text-[#ff8c00] tracking-[0.25em] text-sm uppercase mb-3 font-medium">☕ POLY CAFE</p>
        <h1 class="text-5xl md:text-6xl font-black text-white mb-4">Thực Đơn</h1>
        <p class="text-gray-400 max-w-xl mx-auto">Khám phá hàng chục món đồ uống được pha chế tỉ mỉ từ nguyên liệu hảo hạng.</p>
      </div>
    </section>

    <div class="max-w-7xl mx-auto px-4 py-10">

      <!-- Search + Filter Bar -->
      <div class="flex flex-col md:flex-row gap-4 mb-8">
        <!-- Search box -->
        <div class="relative flex-1">
          <i class="fa-solid fa-magnifying-glass absolute left-4 top-1/2 -translate-y-1/2 text-gray-500"></i>
          <input v-model="searchQuery" @input="debouncedSearch"
                 type="text" placeholder="Tìm kiếm đồ uống..."
                 class="w-full bg-[#1a1a1a] border border-gray-700 rounded-xl pl-11 pr-4 py-3 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] focus:border-transparent placeholder-gray-500">
        </div>

        <!-- Nút Sort -->
        <select v-model="sortBy"
                class="bg-[#1a1a1a] border border-gray-700 rounded-xl px-4 py-3 text-gray-300 text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] min-w-[160px]">
          <option value="">Sắp xếp theo...</option>
          <option value="price-asc">Giá: Thấp → Cao</option>
          <option value="price-desc">Giá: Cao → Thấp</option>
          <option value="name">Tên A → Z</option>
        </select>
      </div>

      <!-- Category Tabs -->
      <div class="flex gap-2 flex-wrap mb-8">
        <button @click="selectedCategory = null"
                :class="selectedCategory === null ? 'bg-[#ff8c00] text-white shadow-[0_0_15px_rgba(255,140,0,0.3)]' : 'bg-[#1a1a1a] text-gray-400 border border-gray-700 hover:border-[#ff8c00]/50 hover:text-white'"
                class="px-5 py-2 rounded-full text-sm font-medium transition-all duration-200">
          Tất cả
        </button>
        <button v-for="cat in categories" :key="cat.id"
                @click="selectedCategory = cat.id"
                :class="selectedCategory === cat.id ? 'bg-[#ff8c00] text-white shadow-[0_0_15px_rgba(255,140,0,0.3)]' : 'bg-[#1a1a1a] text-gray-400 border border-gray-700 hover:border-[#ff8c00]/50 hover:text-white'"
                class="px-5 py-2 rounded-full text-sm font-medium transition-all duration-200">
          {{ cat.name }}
        </button>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-5">
        <div v-for="n in 8" :key="n" class="bg-[#1a1a1a] border border-gray-800 rounded-2xl overflow-hidden animate-pulse">
          <div class="aspect-square bg-gray-800"></div>
          <div class="p-4 space-y-2">
            <div class="h-4 bg-gray-800 rounded w-3/4"></div>
            <div class="h-3 bg-gray-800 rounded w-1/2"></div>
          </div>
        </div>
      </div>

      <!-- Trống -->
      <div v-else-if="filteredProducts.length === 0" class="text-center py-20">
        <i class="fa-solid fa-mug-hot text-5xl text-gray-700 mb-4"></i>
        <p class="text-gray-500 text-lg">Không tìm thấy sản phẩm phù hợp</p>
      </div>

      <!-- Product Grid -->
      <div v-else class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-5">
        <div v-for="product in filteredProducts" :key="product.id"
             @click="openDetail(product)"
             class="group bg-[#1a1a1a] border border-gray-800 rounded-2xl overflow-hidden hover:border-[#ff8c00]/40 hover:-translate-y-1 transition-all duration-300 cursor-pointer">

          <!-- Ảnh sản phẩm -->
          <div class="aspect-square bg-gray-900 relative overflow-hidden">
            <img v-if="product.imageUrl" :src="product.imageUrl"
                 class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                 :alt="product.name">
            <div v-else class="w-full h-full flex items-center justify-center text-[#ff8c00]">
              <i class="fa-solid fa-mug-hot text-4xl opacity-30"></i>
            </div>
            <!-- Badge stock -->
            <div v-if="product.stockQuantity <= 5 && product.stockQuantity > 0"
                 class="absolute top-2 left-2 bg-yellow-500/90 text-black text-[10px] font-bold px-2 py-0.5 rounded-full">
              Còn {{ product.stockQuantity }}
            </div>
            <div v-if="product.stockQuantity === 0"
                 class="absolute inset-0 bg-black/60 flex items-center justify-center">
              <span class="text-white font-bold text-sm">Hết hàng</span>
            </div>

            <!-- Nút Yêu thích -->
            <button @click.stop="toggleFavorite(product)"
                    class="absolute top-2 right-2 w-8 h-8 rounded-full flex items-center justify-center transition-all bg-black/20 backdrop-blur-md border border-white/10 hover:scale-110"
                    :class="isFavorite(product.id) ? 'text-red-500' : 'text-white/70 hover:text-white'">
              <i :class="isFavorite(product.id) ? 'fa-solid fa-heart' : 'fa-regular fa-heart'"></i>
            </button>
          </div>

          <!-- Info -->
          <div class="p-4">
            <div class="flex items-center justify-between mb-1">
              <p class="text-gray-500 text-[11px] uppercase tracking-wide">{{ product.category?.name }}</p>
              <div class="flex items-center gap-1 text-[10px] text-yellow-500">
                <i class="fa-solid fa-star"></i>
                <span class="text-gray-400">4.8</span>
              </div>
            </div>
            <h3 class="text-white font-bold mb-1 text-sm leading-tight line-clamp-2">{{ product.name }}</h3>
            <p class="text-gray-500 text-xs mb-3 line-clamp-1">{{ product.description }}</p>

            <div class="flex items-center justify-between">
              <span class="text-[#ff8c00] font-black text-base">{{ formatPrice(product.price) }}</span>
              <button @click.stop="addToCart(product)"
                      :disabled="product.stockQuantity === 0 || isAdding"
                      class="w-9 h-9 bg-[#ff8c00] hover:bg-[#e67e22] disabled:bg-gray-700 disabled:cursor-not-allowed text-white rounded-xl flex items-center justify-center transition-all active:scale-95 shadow-[0_0_10px_rgba(255,140,0,0.2)] hover:shadow-[0_0_15px_rgba(255,140,0,0.4)]">
                <i v-if="!isAdding" class="fa-solid fa-plus text-sm"></i>
                <i v-else class="fa-solid fa-circle-notch fa-spin text-xs"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Toast thêm vào giỏ -->
    <transition name="toast">
      <div v-if="toastMsg" class="fixed bottom-6 left-1/2 -translate-x-1/2 bg-[#1a1a1a] border border-[#ff8c00]/40 text-white px-6 py-3 rounded-2xl shadow-2xl flex items-center gap-3 z-50">
        <i class="fa-solid fa-check-circle text-[#ff8c00]"></i>
        <span class="text-sm font-medium">{{ toastMsg }}</span>
      </div>
    </transition>

    <!-- Product Detail Modal -->
    <ProductDetailModal :show="showDetailModal"
                        :product="selectedProduct"
                        @close="showDetailModal = false"
                        @add-to-cart="handleAddToCartFromModal" />
  </main>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '../services/api';
import { useCartStore } from '../stores/cart';
import { useAuthStore } from '../stores/auth';
import ProductDetailModal from '../components/ProductDetailModal.vue';

const cartStore = useCartStore();
const authStore = useAuthStore();
const products = ref([]);
const categories = ref([]);
const favorites = ref([]);
const loading = ref(true);
const searchQuery = ref('');
const selectedCategory = ref(null);
const sortBy = ref('');
const toastMsg = ref('');
const isAdding = ref(false);
let toastTimer = null;

const showDetailModal = ref(false);
const selectedProduct = ref({});

const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p);

onMounted(async () => {
  try {
    const [pRes, cRes] = await Promise.all([
      api.get('/products'),
      api.get('/categories')
    ]);
    if (pRes.data.success) products.value = pRes.data.data;
    if (cRes.data.success) categories.value = cRes.data.data;

    // Tải danh sách yêu thích nếu đã login
    if (authStore.isAuthenticated) {
      const fRes = await api.get('/favorites/my');
      if (fRes.data.success) {
        favorites.value = fRes.data.data.map(f => f.product.id);
      }
    }
  } catch (err) {
    console.error("Lỗi tải menu:", err);
  } finally {
    loading.value = false;
  }
});

const isFavorite = (id) => favorites.value.includes(id);

const toggleFavorite = async (product) => {
  if (!authStore.isAuthenticated) {
    showToast("Vui lòng đăng nhập để yêu thích món này! ❤️");
    return;
  }

  try {
    const res = await api.post(`/favorites/toggle/${product.id}`);
    if (res.data.success) {
      if (res.data.data === 'ADDED') {
        favorites.value.push(product.id);
        showToast(`Đã thêm "${product.name}" vào yêu thích!`);
      } else {
        favorites.value = favorites.value.filter(id => id !== product.id);
        showToast(`Đã bỏ yêu thích "${product.name}"`);
      }
    }
  } catch (err) {
    showToast("Lỗi khi cập nhật yêu thích!");
  }
};

const showToast = (msg) => {
  clearTimeout(toastTimer);
  toastMsg.value = msg;
  toastTimer = setTimeout(() => toastMsg.value = '', 2000);
};

// Filter + sort theo local state
const filteredProducts = computed(() => {
  let list = [...products.value];

  if (selectedCategory.value)
    list = list.filter(p => p.category?.id === selectedCategory.value);

  if (searchQuery.value.trim())
    list = list.filter(p => p.name.toLowerCase().includes(searchQuery.value.toLowerCase()));

  if (sortBy.value === 'price-asc') list.sort((a, b) => a.price - b.price);
  else if (sortBy.value === 'price-desc') list.sort((a, b) => b.price - a.price);
  else if (sortBy.value === 'name') list.sort((a, b) => a.name.localeCompare(b.name));

  return list;
});

let debounceTimer = null;
const debouncedSearch = () => {
  clearTimeout(debounceTimer);
  debounceTimer = setTimeout(() => {}, 300);
};

const addToCart = (product) => {
  if (isAdding.value) return;
  isAdding.value = true;

  cartStore.addItem(product);
  showToast(`Đã thêm "${product.name}" vào giỏ! 🛒`);

  // Reset flag sau 500ms để tránh click quá nhanh
  setTimeout(() => isAdding.value = false, 500);
};

const openDetail = (product) => {
  selectedProduct.value = product;
  showDetailModal.value = true;
};

const handleAddToCartFromModal = (product) => {
  addToCart(product);
  showDetailModal.value = false;
};
</script>

<style scoped>
.toast-enter-active, .toast-leave-active { transition: all 0.3s ease; }
.toast-enter-from, .toast-leave-to { opacity: 0; transform: translate(-50%, 20px); }
.line-clamp-1 { display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden; }
.line-clamp-2 { display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
</style>
