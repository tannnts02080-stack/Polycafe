<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-6xl mx-auto">

      <!-- Header -->
      <div class="flex items-center justify-between mb-8">
        <div>
          <h1 class="text-2xl font-bold text-white">⚙️ Quản Lý Sản Phẩm</h1>
          <p class="text-gray-500 text-sm mt-1">Admin — Thêm, sửa, ẩn/hiện sản phẩm</p>
        </div>
        <button @click="openModal(null)"
                class="flex items-center gap-2 bg-[#ff8c00] hover:bg-[#e67e22] text-white font-bold px-5 py-2.5 rounded-xl transition-all shadow-[0_0_15px_rgba(255,140,0,0.3)]">
          <i class="fa-solid fa-plus"></i> Thêm Sản Phẩm
        </button>
      </div>

      <!-- Thông báo -->
      <div v-if="msg.text" :class="msg.type === 'success' ? 'bg-green-500/10 border-green-500/30 text-green-400' : 'bg-red-500/10 border-red-500/30 text-red-400'"
           class="mb-4 border p-3 rounded-xl text-sm flex items-center gap-2">
        <i :class="msg.type === 'success' ? 'fa-solid fa-check-circle' : 'fa-solid fa-circle-exclamation'"></i>
        {{ msg.text }}
      </div>

      <!-- Bảng sản phẩm -->
      <div class="bg-[#1a1a1a] border border-gray-800 rounded-2xl overflow-hidden">
        <table class="w-full text-sm">
          <thead>
            <tr class="text-gray-400 border-b border-gray-800">
              <th class="text-left p-4">Sản phẩm</th>
              <th class="text-left p-4">Danh mục</th>
              <th class="text-right p-4">Giá</th>
              <th class="text-right p-4">Tồn kho</th>
              <th class="text-center p-4">Trạng thái</th>
              <th class="text-center p-4">Hành động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading">
              <td colspan="6" class="text-center py-10 text-gray-500">
                <i class="fa-solid fa-circle-notch fa-spin text-[#ff8c00] text-2xl"></i>
              </td>
            </tr>
            <tr v-else-if="products.length === 0">
              <td colspan="6" class="text-center py-10 text-gray-500">Chưa có sản phẩm nào.</td>
            </tr>
            <tr v-for="p in products" :key="p.id"
                class="border-b border-gray-800/50 hover:bg-white/5 transition-colors">
              <td class="p-4">
                <div class="flex items-center gap-3">
                  <img v-if="p.imageUrl" :src="p.imageUrl" class="w-10 h-10 rounded-lg object-cover bg-gray-800" :alt="p.name">
                  <div v-else class="w-10 h-10 rounded-lg bg-gray-800 flex items-center justify-center text-gray-600">
                    <i class="fa-solid fa-mug-hot"></i>
                  </div>
                  <div>
                    <p class="text-white font-medium">{{ p.name }}</p>
                    <p class="text-gray-500 text-xs truncate max-w-[180px]">{{ p.description }}</p>
                  </div>
                </div>
              </td>
              <td class="p-4 text-gray-400">{{ p.category?.name || '—' }}</td>
              <td class="p-4 text-right text-[#ff8c00] font-medium">{{ formatPrice(p.price) }}</td>
              <td class="p-4 text-right text-gray-300">{{ p.stockQuantity }}</td>
              <td class="p-4 text-center">
                <span :class="p.isActive ? 'bg-green-500/20 text-green-400' : 'bg-gray-500/20 text-gray-500'"
                      class="text-xs font-medium px-2.5 py-1 rounded-full">
                  {{ p.isActive ? 'Đang bán' : 'Đã ẩn' }}
                </span>
              </td>
              <td class="p-4">
                <div class="flex justify-center gap-2">
                  <button @click="openModal(p)" class="p-2 text-blue-400 hover:bg-blue-500/10 rounded-lg transition-colors" title="Sửa">
                    <i class="fa-solid fa-pen-to-square"></i>
                  </button>
                  <button @click="toggleProduct(p)" class="p-2 hover:bg-white/5 rounded-lg transition-colors"
                          :class="p.isActive ? 'text-yellow-400' : 'text-green-400'" :title="p.isActive ? 'Ẩn' : 'Hiện'">
                    <i :class="p.isActive ? 'fa-solid fa-eye-slash' : 'fa-solid fa-eye'"></i>
                  </button>
                  <button @click="deleteProduct(p.id)" class="p-2 text-red-400 hover:bg-red-500/10 rounded-lg transition-colors" title="Xóa">
                    <i class="fa-solid fa-trash"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Modal Thêm/Sửa -->
      <div v-if="showModal" class="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
        <div class="bg-[#1a1a1a] border border-gray-700 rounded-2xl p-6 w-full max-w-lg">
          <div class="flex items-center justify-between mb-6">
            <h2 class="text-xl font-bold text-white">{{ editingProduct ? 'Sửa Sản Phẩm' : 'Thêm Sản Phẩm Mới' }}</h2>
            <button @click="showModal = false" class="text-gray-500 hover:text-white"><i class="fa-solid fa-xmark text-xl"></i></button>
          </div>

          <form @submit.prevent="handleSubmit" class="space-y-4">
            <div class="grid grid-cols-2 gap-4">
              <div class="col-span-2">
                <label class="block text-xs text-gray-400 mb-1">Tên sản phẩm *</label>
                <input v-model="form.name" required class="w-full bg-gray-900 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
              </div>
              <div>
                <label class="block text-xs text-gray-400 mb-1">Giá (VNĐ) *</label>
                <input v-model="form.price" type="number" required min="0" class="w-full bg-gray-900 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
              </div>
              <div>
                <label class="block text-xs text-gray-400 mb-1">Tồn kho *</label>
                <input v-model="form.stockQuantity" type="number" required min="0" class="w-full bg-gray-900 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
              </div>
              <div class="col-span-2">
                <label class="block text-xs text-gray-400 mb-1">Danh mục *</label>
                <select v-model="form.categoryId" required class="w-full bg-gray-900 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00]">
                  <option value="" disabled>-- Chọn danh mục --</option>
                  <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
                </select>
              </div>
              <div class="col-span-2">
                <label class="block text-xs text-gray-400 mb-1">Hình ảnh sản phẩm</label>
                <div class="flex gap-2">
                  <input v-model="form.imageUrl" class="flex-1 bg-gray-900 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm focus:outline-none focus:ring-2 focus:ring-[#ff8c00]" placeholder="Dán link hoặc chọn file...">
                  <button type="button" @click="$refs.fileInput.click()" :disabled="uploading"
                          class="bg-gray-800 hover:bg-gray-700 text-gray-300 px-4 rounded-xl text-sm transition-colors border border-gray-700 disabled:opacity-50">
                    <i v-if="uploading" class="fa-solid fa-circle-notch fa-spin"></i>
                    <i v-else class="fa-solid fa-upload"></i>
                  </button>
                  <input type="file" ref="fileInput" class="hidden" accept="image/*" @change="handleFileUpload">
                </div>
              </div>
              <div class="col-span-2">
                <label class="block text-xs text-gray-400 mb-1">Mô tả</label>
                <textarea v-model="form.description" rows="2" class="w-full bg-gray-900 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm resize-none focus:outline-none focus:ring-2 focus:ring-[#ff8c00]"></textarea>
              </div>
            </div>

            <div class="flex gap-3 pt-2">
              <button type="button" @click="showModal = false"
                      class="flex-1 py-2.5 border border-gray-700 text-gray-300 rounded-xl hover:bg-gray-800 transition-colors text-sm">
                Hủy
              </button>
              <button type="submit" :disabled="submitting"
                      class="flex-1 py-2.5 bg-[#ff8c00] hover:bg-[#e67e22] text-white font-bold rounded-xl transition-all disabled:opacity-50 text-sm">
                <i v-if="submitting" class="fa-solid fa-circle-notch fa-spin mr-2"></i>
                {{ editingProduct ? 'Lưu thay đổi' : 'Tạo sản phẩm' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useAuthStore } from '../stores/auth';
import api from '../services/api';

const authStore = useAuthStore();
const products = ref([]);
const categories = ref([]);
const loading = ref(true);
const submitting = ref(false);
const showModal = ref(false);
const editingProduct = ref(null);
const uploading = ref(false);
const msg = reactive({ text: '', type: '' });

const form = reactive({ name: '', description: '', price: '', stockQuantity: 0, imageUrl: '', categoryId: '', isActive: true });

const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p);
const showMsg = (text, type = 'success') => { msg.text = text; msg.type = type; setTimeout(() => msg.text = '', 3000); };

const handleFileUpload = async (event) => {
  const file = event.target.files[0];
  if (!file) return;

  const formData = new FormData();
  formData.append('file', file);
  
  uploading.value = true;
  try {
    const res = await api.post('/upload/image?folder=products', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    if (res.data.success) {
      form.imageUrl = res.data.data;
      showMsg('Tải ảnh lên thành công!');
    }
  } catch (e) {
    showMsg('Lỗi tải ảnh!', 'error');
  } finally {
    uploading.value = false;
    event.target.value = ''; // Reset input file
  }
};

const loadData = async () => {
  loading.value = true;
  try {
    const [pRes, cRes] = await Promise.all([
      api.get('/products/admin/all'),
      api.get('/categories/admin/all')
    ]);
    if (pRes.data.success) products.value = pRes.data.data;
    if (cRes.data.success) categories.value = cRes.data.data;
  } finally {
    loading.value = false;
  }
};

const openModal = (product) => {
  editingProduct.value = product;
  if (product) {
    Object.assign(form, {
      name: product.name, description: product.description || '',
      price: product.price, stockQuantity: product.stockQuantity,
      imageUrl: product.imageUrl || '', categoryId: product.category?.id || '',
      isActive: product.isActive
    });
  } else {
    Object.assign(form, { name: '', description: '', price: '', stockQuantity: 0, imageUrl: '', categoryId: '', isActive: true });
  }
  showModal.value = true;
};

const handleSubmit = async () => {
  submitting.value = true;
  try {
    const payload = { name: form.name, description: form.description, price: +form.price, stockQuantity: +form.stockQuantity, imageUrl: form.imageUrl, isActive: form.isActive };
    if (editingProduct.value) {
      await api.put(`/products/admin/${editingProduct.value.id}?categoryId=${form.categoryId}`, payload);
      showMsg('Cập nhật sản phẩm thành công!');
    } else {
      await api.post(`/products/admin?categoryId=${form.categoryId}`, payload);
      showMsg('Thêm sản phẩm thành công!');
    }
    showModal.value = false;
    loadData();
  } catch (e) {
    showMsg(e.response?.data?.message || 'Có lỗi xảy ra!', 'error');
  } finally {
    submitting.value = false;
  }
};

const toggleProduct = async (product) => {
  try {
    await api.patch(`/products/admin/${product.id}/toggle`, {});
    product.isActive = !product.isActive;
    showMsg(`Đã ${product.isActive ? 'hiện' : 'ẩn'} sản phẩm!`);
  } catch (e) {
    showMsg('Lỗi cập nhật trạng thái!', 'error');
  }
};

const deleteProduct = async (id) => {
  if (!confirm('Bạn có chắc muốn xóa sản phẩm này?')) return;
  try {
    await api.delete(`/products/admin/${id}`);
    showMsg('Xóa sản phẩm thành công!');
    loadData();
  } catch (e) {
    showMsg('Lỗi xóa sản phẩm!', 'error');
  }
};

onMounted(loadData);
</script>
