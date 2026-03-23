<template>
  <main class="min-h-screen bg-[#111111] py-12 px-4">
    <div class="max-w-2xl mx-auto">

      <!-- Avatar Hero Section -->
      <div class="bg-gradient-to-br from-[#1a1a1a] to-[#111] border border-gray-800 rounded-2xl p-8 mb-6 text-center relative overflow-hidden">
        <!-- Glow background -->
        <div class="absolute inset-0 pointer-events-none">
          <div class="absolute top-0 left-1/2 -translate-x-1/2 w-64 h-32 bg-[#ff8c00] opacity-5 blur-[80px] rounded-full"></div>
        </div>

        <!-- Avatar — click để chọn file -->
        <div class="relative inline-block mb-4" @click="triggerFileInput" style="cursor:pointer">
          <div class="w-28 h-28 rounded-full overflow-hidden border-4 border-[#ff8c00]/30 shadow-[0_0_30px_rgba(255,140,0,0.2)] mx-auto bg-gray-800 flex items-center justify-center">
            <img v-if="previewUrl || form.avatarUrl" :src="previewUrl || form.avatarUrl"
                 class="w-full h-full object-cover" :alt="form.fullName">
            <span v-else class="text-4xl font-black text-[#ff8c00]">{{ initials }}</span>
          </div>
          <!-- Badge Camera -->
          <div class="absolute bottom-0 right-0 w-8 h-8 bg-[#ff8c00] rounded-full flex items-center justify-center text-white shadow-lg hover:bg-[#e67e22] transition-all">
            <i v-if="uploading" class="fa-solid fa-circle-notch fa-spin text-xs"></i>
            <i v-else class="fa-solid fa-camera text-xs"></i>
          </div>
        </div>

        <!-- Input file ẩn -->
        <input ref="fileInput" type="file" accept="image/*" class="hidden" @change="handleFileChange">

        <!-- Thanh tiến trình nếu đang upload -->
        <p v-if="uploading" class="text-[#ff8c00] text-xs animate-pulse mb-2">⏳ Đang tải ảnh lên...</p>
        <p v-else class="text-gray-600 text-xs mb-2">Bấm vào ảnh để thay đổi (JPG, PNG, tối đa 5MB)</p>

        <h1 class="text-2xl font-bold text-white">{{ form.fullName || 'Người dùng' }}</h1>
        <p class="text-gray-500 text-sm mt-1">{{ authStore.user?.email }}</p>
        <span class="mt-2 inline-block text-xs font-bold px-3 py-1 rounded-full bg-[#ff8c00]/20 text-[#ff8c00]">
          {{ authStore.user?.role || 'USER' }}
        </span>
      </div>

      <!-- Tab Switcher -->
      <div class="flex gap-1 bg-[#1a1a1a] p-1 rounded-2xl border border-gray-800 mb-6">
        <button @click="activeTab = 'info'" 
                :class="activeTab === 'info' ? 'bg-[#ff8c00] text-white' : 'text-gray-500 hover:text-gray-300'"
                class="flex-1 py-3 rounded-xl text-sm font-bold transition-all">
          <i class="fa-solid fa-user-gear mr-2"></i> Hồ sơ
        </button>
        <button @click="activeTab = 'favorites'" 
                :class="activeTab === 'favorites' ? 'bg-[#ff8c00] text-white' : 'text-gray-500 hover:text-gray-300'"
                class="flex-1 py-3 rounded-xl text-sm font-bold transition-all">
          <i class="fa-solid fa-heart mr-2"></i> Yêu thích
        </button>
        <button @click="activeTab = 'reviews'" 
                :class="activeTab === 'reviews' ? 'bg-[#ff8c00] text-white' : 'text-gray-500 hover:text-gray-300'"
                class="flex-1 py-3 rounded-xl text-sm font-bold transition-all">
          <i class="fa-solid fa-star mr-2"></i> Đánh giá
        </button>
      </div>

      <!-- Thông báo -->
      <div v-if="error" class="mb-4 bg-red-500/10 border border-red-500/30 text-red-400 p-3 rounded-xl text-sm flex items-center gap-2">
        <i class="fa-solid fa-circle-exclamation"></i> {{ error }}
      </div>
      <div v-if="successMsg" class="mb-4 bg-green-500/10 border border-green-500/30 text-green-400 p-3 rounded-xl text-sm flex items-center gap-2">
        <i class="fa-solid fa-check-circle"></i> {{ successMsg }}
      </div>

      <!-- Section: Thông tin cá nhân -->
      <div v-if="activeTab === 'info'" class="space-y-6 animate-fadeIn">
        <!-- Form thông tin cá nhân -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-6 space-y-5">
          <h2 class="text-base font-semibold text-white border-b border-gray-800 pb-3 flex items-center gap-2">
            <i class="fa-solid fa-user text-[#ff8c00]"></i> Thông tin cá nhân
          </h2>

          <!-- Họ tên -->
          <div>
            <label class="block text-xs text-gray-400 mb-1 uppercase tracking-wide">Họ và Tên</label>
            <input v-model="form.fullName" type="text"
                   class="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all"
                   placeholder="Nhập tên đầy đủ">
          </div>

          <!-- Email (readonly) -->
          <div>
            <label class="block text-xs text-gray-400 mb-1 uppercase tracking-wide">
              Email <span class="text-gray-700 normal-case">(không thể thay đổi)</span>
            </label>
            <div class="relative">
              <input :value="authStore.user?.email" type="email" readonly
                     class="w-full bg-gray-800/50 border border-gray-700/50 rounded-xl px-4 py-2.5 text-gray-500 text-sm cursor-not-allowed pr-10">
              <i class="fa-solid fa-lock absolute right-3 top-1/2 -translate-y-1/2 text-gray-600 text-xs"></i>
            </div>
          </div>

          <!-- Số điện thoại -->
          <div>
            <label class="block text-xs text-gray-400 mb-1 uppercase tracking-wide">Số điện thoại</label>
            <input v-model="form.phone" type="tel"
                   class="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all"
                   placeholder="0901 234 567">
          </div>

          <!-- Địa chỉ -->
          <div>
            <label class="block text-xs text-gray-400 mb-1 uppercase tracking-wide">Địa chỉ nhận hàng</label>
            <textarea v-model="form.address" rows="2"
                      class="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] resize-none transition-all"
                      placeholder="Số nhà, đường, phường, quận..."></textarea>
          </div>

          <!-- Tài Khoản Ngân Hàng Lương -->
          <h3 class="text-sm font-semibold text-white mt-6 mb-2 border-b border-gray-800 pb-2 flex items-center gap-2">
            <i class="fa-solid fa-building-columns text-[#ff8c00]"></i> Tài khoản nhận lương
          </h3>
          <div>
            <label class="block text-xs text-gray-400 mb-1 uppercase tracking-wide">Tên ngân hàng</label>
            <input v-model="form.bankName" type="text"
                   class="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all"
                   placeholder="VD: MB Bank, Vietcombank...">
          </div>
          <div>
            <label class="block text-xs text-gray-400 mb-1 uppercase tracking-wide">Số tài khoản</label>
            <input v-model="form.accountNumber" type="text"
                   class="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all"
                   placeholder="VD: 1234567890">
          </div>
          <div>
            <label class="block text-xs text-gray-400 mb-1 uppercase tracking-wide">Tên chủ tài khoản</label>
            <input v-model="form.accountName" type="text"
                   class="w-full bg-gray-900 border border-gray-700 rounded-xl px-4 py-2.5 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00] transition-all uppercase"
                   placeholder="VD: NGUYEN VAN A">
          </div>

          <!-- Nút lưu -->
          <button @click="handleSave" :disabled="loading"
                  class="w-full py-3 bg-[#ff8c00] hover:bg-[#e67e22] text-white font-bold rounded-xl transition-all disabled:opacity-50 flex items-center justify-center gap-2 shadow-[0_0_15px_rgba(255,140,0,0.2)] hover:shadow-[0_0_25px_rgba(255,140,0,0.4)]">
            <i v-if="loading" class="fa-solid fa-circle-notch fa-spin"></i>
            <i v-else class="fa-solid fa-floppy-disk"></i>
            {{ loading ? 'Đang lưu...' : 'Lưu thay đổi' }}
          </button>
        </div>
      </div>

      <!-- Section: Món yêu thích -->
      <div v-if="activeTab === 'favorites'" class="space-y-4 animate-fadeIn">
        <div v-if="favorites.length === 0" class="text-center py-20 bg-[#1a1a1a] rounded-2xl border border-gray-800">
          <i class="fa-solid fa-heart-crack text-5xl text-gray-800 mb-4"></i>
          <p class="text-gray-500">Bạn chưa thích món nào cả!</p>
          <router-link to="/menu" class="text-[#ff8c00] text-sm font-bold mt-2 inline-block">Khám phá menu ngay ☕</router-link>
        </div>
        <div v-else v-for="fav in favorites" :key="fav.id" 
             class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-4 flex items-center gap-4 group">
          <img :src="fav.product.imageUrl" class="w-16 h-16 rounded-xl object-cover bg-gray-800" :alt="fav.product.name">
          <div class="flex-1">
            <h3 class="text-white font-bold text-sm">{{ fav.product.name }}</h3>
            <p class="text-[#ff8c00] font-black text-xs">{{ new Intl.NumberFormat('vi-VN').format(fav.product.price) }}đ</p>
          </div>
          <button @click="removeFavorite(fav.product.id)" 
                  class="w-10 h-10 rounded-xl bg-red-500/10 text-red-500 hover:bg-red-500 hover:text-white transition-all">
            <i class="fa-solid fa-heart"></i>
          </button>
        </div>
      </div>

      <!-- Section: Đánh giá -->
      <div v-if="activeTab === 'reviews'" class="space-y-4 animate-fadeIn">
        <div v-if="reviews.length === 0" class="text-center py-20 bg-[#1a1a1a] rounded-2xl border border-gray-800">
          <i class="fa-solid fa-message text-5xl text-gray-800 mb-4"></i>
          <p class="text-gray-500">Bạn chưa có đánh giá nào.</p>
        </div>
        <div v-else v-for="rev in reviews" :key="rev.id" 
             class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-5">
          <div class="flex items-center gap-3 mb-3">
            <img :src="rev.product.imageUrl" class="w-10 h-10 rounded-lg object-cover bg-gray-800">
            <div>
              <h4 class="text-white font-bold text-xs">{{ rev.product.name }}</h4>
              <div class="flex text-[10px] text-yellow-500 gap-0.5">
                <i v-for="s in rev.rating" :key="s" class="fa-solid fa-star"></i>
                <i v-for="s in (5 - rev.rating)" :key="s" class="fa-regular fa-star"></i>
              </div>
            </div>
          </div>
          <p class="text-gray-400 text-sm italic">"{{ rev.comment }}"</p>
          <p class="text-[10px] text-gray-600 mt-2">{{ new Date(rev.createdAt).toLocaleDateString('vi-VN') }}</p>
        </div>
      </div>

      <!-- Menu phụ -->
      <div class="grid grid-cols-2 gap-3 mt-6">
        <router-link to="/orders"
                     class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-4 flex items-center gap-3 hover:border-[#ff8c00]/40 transition-all group">
          <div class="w-10 h-10 rounded-full bg-[#ff8c00]/10 flex items-center justify-center group-hover:bg-[#ff8c00]/20 transition-all">
            <i class="fa-solid fa-receipt text-[#ff8c00]"></i>
          </div>
          <div>
            <p class="text-white font-medium text-sm">Đơn hàng</p>
            <p class="text-gray-600 text-xs">Lịch sử mua hàng</p>
          </div>
        </router-link>

        <router-link to="/forgot-password"
                     class="bg-[#1a1a1a] border border-gray-800 rounded-2xl p-4 flex items-center gap-3 hover:border-[#ff8c00]/40 transition-all group">
          <div class="w-10 h-10 rounded-full bg-[#ff8c00]/10 flex items-center justify-center group-hover:bg-[#ff8c00]/20 transition-all">
            <i class="fa-solid fa-key text-[#ff8c00]"></i>
          </div>
          <div>
            <p class="text-white font-medium text-sm">Đổi mật khẩu</p>
            <p class="text-gray-600 text-xs">Bảo mật tài khoản</p>
          </div>
        </router-link>

        <!-- Nút Admin nếu là admin -->
        <router-link v-if="authStore.user?.role === 'ADMIN'" to="/admin/products"
                     class="col-span-2 bg-[#ff8c00]/10 border border-[#ff8c00]/30 rounded-2xl p-4 flex items-center gap-3 hover:border-[#ff8c00]/60 transition-all group">
          <div class="w-10 h-10 rounded-full bg-[#ff8c00]/20 flex items-center justify-center">
            <i class="fa-solid fa-gear text-[#ff8c00]"></i>
          </div>
          <div>
            <p class="text-[#ff8c00] font-bold text-sm">Quản lý Admin</p>
            <p class="text-gray-500 text-xs">Quản lý sản phẩm và danh mục</p>
          </div>
        </router-link>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue';
import { useAuthStore } from '../stores/auth';
import api from '../services/api';

const authStore = useAuthStore();
const activeTab = ref('info');
const loading = ref(false);
const uploading = ref(false);
const error = ref('');
const successMsg = ref('');
const fileInput = ref(null);
const previewUrl = ref('');

const favorites = ref([]);
const reviews = ref([]);

const form = reactive({ fullName: '', phone: '', address: '', avatarUrl: '', bankName: '', accountNumber: '', accountName: '' });

const initials = computed(() => {
  const name = form.fullName || '';
  return name.split(' ').map(w => w[0]).slice(-2).join('').toUpperCase() || '?';
});

onMounted(async () => {
  loadProfile();
});

const loadProfile = async () => {
  try {
    const res = await api.get('/user/profile');
    if (res.data.success) {
      const u = res.data.data;
      form.fullName = u.fullName || '';
      form.phone = u.phone || '';
      form.address = u.address || '';
      form.avatarUrl = u.avatarUrl || '';
      form.bankName = u.bankName || '';
      form.accountNumber = u.accountNumber || '';
      form.accountName = u.accountName || '';
    }
  } catch (e) {
    error.value = 'Không thể tải thông tin hồ sơ.';
  }
};

const loadFavorites = async () => {
  try {
    const res = await api.get('/favorites/my');
    if (res.data.success) favorites.value = res.data.data;
  } catch (e) { console.error(e); }
};

const loadReviews = async () => {
  try {
    const res = await api.get('/reviews/my');
    if (res.data.success) reviews.value = res.data.data;
  } catch (e) { console.error(e); }
};

const removeFavorite = async (productId) => {
  try {
    await api.post(`/favorites/toggle/${productId}`);
    favorites.value = favorites.value.filter(f => f.product.id !== productId);
    successMsg.value = 'Đã xóa khỏi danh sách yêu thích!';
    setTimeout(() => successMsg.value = '', 2000);
  } catch (e) { console.error(e); }
};

watch(activeTab, (newTab) => {
  if (newTab === 'favorites') loadFavorites();
  if (newTab === 'reviews') loadReviews();
  if (newTab === 'info') loadProfile();
});

// Mở dialog chọn file
const triggerFileInput = () => {
  fileInput.value?.click();
};

// Xử lý khi user chọn file
const handleFileChange = async (event) => {
  const file = event.target.files[0];
  if (!file) return;

  // Preview ngay lập tức
  previewUrl.value = URL.createObjectURL(file);

  // Upload lên server
  uploading.value = true;
  error.value = '';
  try {
    const formData = new FormData();
    formData.append('file', file);
    const res = await api.post('/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    if (res.data.success) {
      const newUrl = res.data.data;
      form.avatarUrl = newUrl; 
      
      if (authStore.user) {
        authStore.user.avatarUrl = newUrl;
        localStorage.setItem('user', JSON.stringify(authStore.user));
      }

      successMsg.value = 'Tải ảnh lên thành công!';
      setTimeout(() => successMsg.value = '', 4000);
    }
  } catch (e) {
    error.value = 'Lỗi tải ảnh lên.';
    previewUrl.value = '';
  } finally {
    uploading.value = false;
    event.target.value = ''; 
  }
};

const handleSave = async () => {
  error.value = '';
  successMsg.value = '';
  loading.value = true;
  try {
    const res = await api.put('/user/profile', form);
    if (res.data.success) {
      successMsg.value = 'Cập nhật hồ sơ thành công!';
      previewUrl.value = ''; 
      if (authStore.user) {
        authStore.user.name = form.fullName;
        authStore.user.avatarUrl = form.avatarUrl;
        authStore.user.bankName = form.bankName;
        authStore.user.accountNumber = form.accountNumber;
        authStore.user.accountName = form.accountName;
        localStorage.setItem('user', JSON.stringify(authStore.user));
      }
    }
  } catch (e) {
    error.value = 'Lỗi khi cập nhật hồ sơ.';
  } finally {
    loading.value = false;
  }
};
</script>
