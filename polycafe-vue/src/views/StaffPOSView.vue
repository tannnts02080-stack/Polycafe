<template>
  <main class="min-h-screen bg-[#0a0a0a] flex flex-col h-screen overflow-hidden">
    <!-- Shift Overlay (Nếu chưa mở ca) -->
    <div v-if="!currentShift && !loading" class="fixed inset-0 z-[100] bg-black/90 backdrop-blur-md flex items-center justify-center p-4">
      <div class="bg-[#1a1a1a] border border-gray-800 w-full max-w-md rounded-3xl p-8 shadow-2xl animate-scaleIn">
        <div class="text-center mb-8">
          <div class="w-20 h-20 bg-[#ff8c00]/10 text-[#ff8c00] rounded-2xl flex items-center justify-center mx-auto mb-4">
            <i class="fa-solid fa-cash-register text-4xl"></i>
          </div>
          <h2 class="text-2xl font-black text-white uppercase tracking-wider">Bắt Đầu Ca Làm Việc</h2>
          <p class="text-gray-500 text-sm mt-2">Vui lòng nhập số dư tiền mặt đầu ca để bắt đầu bán hàng</p>
        </div>

        <div class="space-y-6">
          <div class="space-y-2">
            <label class="text-[10px] text-gray-500 uppercase font-black ml-1">Tiền mặt đầu ca (VNĐ)</label>
            <input :value="displayInitialBalance" 
                   @input="e => displayInitialBalance = e.target.value"
                   type="text" 
                   class="w-full bg-black/40 border border-gray-800 rounded-2xl py-4 px-5 text-white text-xl font-bold focus:outline-none focus:border-[#ff8c00] transition-all"
                   placeholder="0">
          </div>

          <button @click="handleOpenShift" 
                  :disabled="submitting"
                  class="w-full bg-[#ff8c00] hover:bg-[#ff7b00] text-white py-5 rounded-2xl font-black uppercase tracking-widest transition-all shadow-lg shadow-[#ff8c00]/20 flex items-center justify-center gap-3">
            <i v-if="submitting" class="fa-solid fa-circle-notch fa-spin"></i>
            <span v-else>Mở Ca & Bắt Đầu</span>
          </button>

          <button @click="$router.back()" 
                  class="w-full bg-transparent border border-gray-700 text-gray-400 py-4 rounded-2xl font-bold uppercase tracking-widest text-sm hover:border-gray-500 hover:text-white transition-all flex items-center justify-center gap-2">
            <i class="fa-solid fa-arrow-left"></i>
            Quay lại
          </button>
        </div>
      </div>
    </div>

    <!-- Main POS Interface -->
    <div v-else class="flex flex-1 overflow-hidden print:hidden">
      <!-- Left: Product Grid -->
      <div class="flex-1 flex flex-col bg-[#111111] border-r border-gray-800">
        <!-- POS Header -->
        <div class="p-4 border-b border-gray-800 flex items-center justify-between bg-black/20">
          <div class="flex items-center gap-4">
            <div class="bg-green-500/10 text-green-500 px-3 py-1 rounded-full text-[10px] font-bold flex items-center gap-2">
              <span class="w-1.5 h-1.5 bg-green-500 rounded-full animate-pulse"></span>
              ĐANG TRONG CA
            </div>
            <div class="text-gray-500 text-xs text-nowrap">
              Bắt đầu: <span class="text-gray-300">{{ formatDateTime(currentShift?.startTime) }}</span>
            </div>
          </div>
          
          <div class="flex items-center gap-3">
            <div class="relative">
              <i class="fa-solid fa-magnifying-glass absolute left-3 top-1/2 -translate-y-1/2 text-gray-600 text-xs"></i>
              <input v-model="searchQuery" type="text" placeholder="Tìm món nhanh..."
                     class="bg-black/40 border border-gray-800 rounded-xl py-2 pl-9 pr-4 text-xs text-white focus:outline-none focus:border-[#ff8c00]/40 w-64 transition-all">
            </div>
            <button @click="openHistoryModal" class="text-gray-400 hover:text-[#ff8c00] px-3 py-2 bg-gray-900 border border-gray-800 rounded-xl text-xs font-bold transition-colors flex items-center gap-2" title="Lịch sử bán hàng">
               <i class="fa-solid fa-receipt"></i> Lịch sử Hóa đơn
            </button>
            <button @click="showCloseShiftModal = true" class="text-gray-500 hover:text-red-500 p-2 transition-colors ml-2" title="Đóng ca">
               <i class="fa-solid fa-power-off"></i>
            </button>
          </div>
        </div>

        <!-- Categories Bar -->
        <div class="px-4 py-3 flex gap-2 overflow-x-auto no-scrollbar border-b border-gray-800 bg-black/10">
          <button @click="selectedCategory = null" 
                  :class="!selectedCategory ? 'bg-[#ff8c00] text-white' : 'bg-gray-800/50 text-gray-400 hover:bg-gray-800'"
                  class="px-5 py-2 rounded-xl text-[11px] font-bold uppercase transition-all flex-shrink-0">
            Tất cả
          </button>
          <button v-for="cat in categories" :key="cat.id" 
                  @click="selectedCategory = cat.id"
                  :class="selectedCategory === cat.id ? 'bg-[#ff8c00] text-white' : 'bg-gray-800/50 text-gray-400 hover:bg-gray-800'"
                  class="px-5 py-2 rounded-xl text-[11px] font-bold uppercase transition-all flex-shrink-0">
            {{ cat.name }}
          </button>
        </div>

        <!-- Products Area -->
        <div class="flex-1 overflow-y-auto p-4 custom-scrollbar">
          <div v-if="loadingProducts" class="flex items-center justify-center h-full">
            <i class="fa-solid fa-circle-notch fa-spin text-3xl text-[#ff8c00]/30"></i>
          </div>
          <div v-else class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xxl:grid-cols-5 gap-4">
            <div v-for="product in filteredProducts" :key="product.id"
                 @click="addToCart(product)"
                 class="group bg-[#1a1a1a] border border-gray-800 rounded-2xl overflow-hidden hover:border-[#ff8c00]/50 transition-all cursor-pointer flex flex-col hover:-translate-y-1">
              <div class="aspect-square bg-gray-900 relative overflow-hidden">
                <img :src="product.imageUrl || 'https://images.unsplash.com/photo-1541167760496-162955ed8a9f?w=400'" 
                     class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500">
                <div class="absolute inset-0 bg-gradient-to-t from-black/80 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition-opacity flex items-end p-3">
                   <div class="bg-[#ff8c00] text-white p-2 rounded-lg w-full text-center text-[10px] font-black uppercase">Thêm ngay</div>
                </div>
              </div>
              <div class="p-3">
                <h4 class="text-white font-bold text-xs line-clamp-2 min-h-[32px]">{{ product.name }}</h4>
                <p class="text-[#ff8c00] font-black text-sm mt-1">{{ formatPrice(product.price) }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Right: Cart & Order Summary -->
      <div class="w-[400px] bg-[#1a1a1a] flex flex-col shadow-2xl relative">
        <div class="p-5 border-b border-gray-800 flex items-center justify-between bg-white/5">
          <h3 class="text-lg font-black text-white uppercase tracking-widest">Đơn hàng hiện tại</h3>
          <button @click="clearCart" class="text-gray-600 hover:text-red-500 transition-colors text-xs font-bold uppercase">Xóa hết</button>
        </div>

        <!-- Cart Items -->
        <div class="flex-1 overflow-y-auto p-4 flex flex-col gap-3 custom-scrollbar">
          <div v-if="posCart.length === 0" class="h-full flex flex-col items-center justify-center text-center opacity-30 grayscale">
            <i class="fa-solid fa-cart-arrow-down text-6xl mb-4"></i>
            <p class="text-xs font-black uppercase tracking-widest leading-loose">Chưa có món nào<br>Phục vụ ngay thôi!</p>
          </div>

          <div v-for="(item, index) in posCart" :key="index" 
               class="bg-black/30 border border-white/5 rounded-2xl p-3 flex items-center gap-4">
            <div class="w-12 h-12 rounded-xl overflow-hidden bg-gray-900 flex-shrink-0">
              <img :src="item.product.imageUrl || 'https://images.unsplash.com/photo-1541167760496-162955ed8a9f?w=200'" class="w-full h-full object-cover">
            </div>
            <div class="flex-1 min-w-0">
              <h5 class="text-white font-bold text-[11px] truncate uppercase tracking-tight">{{ item.product.name }}</h5>
              <p class="text-[#ff8c00] font-black text-xs">{{ formatPrice(item.product.price) }}</p>
            </div>
            <div class="flex items-center gap-2">
              <button @click="decreaseQty(item)" class="w-6 h-6 rounded-lg bg-gray-800 text-white flex items-center justify-center hover:bg-gray-700 transition-all text-xs">-</button>
              <span class="text-white font-bold text-xs w-4 text-center">{{ item.quantity }}</span>
              <button @click="increaseQty(item)" class="w-6 h-6 rounded-lg bg-[#ff8c00] text-white flex items-center justify-center hover:bg-[#ff7b00] transition-all text-xs">+</button>
            </div>
          </div>
        </div>

        <!-- Summary & Checkout -->
        <div class="p-6 bg-black/40 border-t border-gray-800 space-y-4">
          <!-- Voucher Input -->
          <div v-if="posCart.length > 0" class="space-y-2">
            <label class="text-[10px] text-gray-500 uppercase font-black ml-1">Mã giảm giá (Voucher)</label>
            <div class="flex gap-2">
              <input v-model="voucherCode" type="text" placeholder="Nhập mã..."
                     :disabled="appliedVoucher"
                     class="flex-1 bg-black/40 border border-gray-800 rounded-xl py-2.5 px-3 text-white text-xs font-bold focus:outline-none focus:border-[#ff8c00]/50 transition-all uppercase"
                     :class="appliedVoucher ? 'opacity-50' : ''">
              <button v-if="!appliedVoucher" @click="checkVoucher"
                      :disabled="!voucherCode.trim() || checkingVoucher"
                      class="px-4 py-2.5 bg-[#ff8c00] text-white rounded-xl text-xs font-black uppercase hover:bg-[#ff7b00] transition-all disabled:opacity-30">
                <i v-if="checkingVoucher" class="fa-solid fa-circle-notch fa-spin"></i>
                <span v-else>Áp dụng</span>
              </button>
              <button v-else @click="removeVoucher"
                      class="px-4 py-2.5 bg-red-500/20 text-red-400 rounded-xl text-xs font-black uppercase hover:bg-red-500 hover:text-white transition-all">
                <i class="fa-solid fa-xmark"></i>
              </button>
            </div>
            <p v-if="voucherError" class="text-red-400 text-[10px] font-bold"><i class="fa-solid fa-circle-exclamation mr-1"></i>{{ voucherError }}</p>
            <p v-if="appliedVoucher" class="text-green-400 text-[10px] font-bold"><i class="fa-solid fa-check-circle mr-1"></i>Đã áp dụng: Giảm {{ formatPrice(appliedVoucher.discountAmount) }}</p>
          </div>

          <div class="space-y-2">
            <div class="flex justify-between text-gray-500 text-xs">
              <span>Tạm tính ({{ posCart.length }} món)</span>
              <span>{{ formatPrice(subtotal) }}</span>
            </div>
            <div v-if="appliedVoucher" class="flex justify-between text-green-400 text-xs font-bold">
              <span>Giảm giá ({{ appliedVoucher.code }})</span>
              <span>-{{ formatPrice(appliedVoucher.discountAmount) }}</span>
            </div>
            <div class="flex justify-between items-center text-white font-black text-lg pt-2 border-t border-white/5">
              <span class="uppercase tracking-widest text-sm">Tổng cộng</span>
              <span class="text-2xl text-[#ff8c00]">{{ formatPrice(finalTotal) }}</span>
            </div>
          </div>

          <div class="grid grid-cols-2 gap-3 pt-4">
             <button @click="handlePrint" class="bg-gray-800 text-white py-4 rounded-2xl font-black uppercase text-[10px] tracking-widest hover:bg-gray-700 transition-all flex flex-col items-center justify-center gap-1">
                <i class="fa-solid fa-print"></i> In Tạm Tính
             </button>
             <button @click="handlePOSCheckout" 
                     :disabled="posCart.length === 0 || processingCheckout"
                     class="bg-[#ff8c00] text-white py-4 rounded-2xl font-black uppercase text-[10px] tracking-widest hover:bg-[#ff7b00] transition-all shadow-xl shadow-[#ff8c00]/20 flex flex-col items-center justify-center gap-1">
                <i v-if="processingCheckout" class="fa-solid fa-circle-notch fa-spin"></i>
                <template v-else>
                  <i class="fa-solid fa-check-double"></i> Thanh toán
                </template>
             </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Close Shift Modal -->
    <div v-if="showCloseShiftModal" class="fixed inset-0 z-[110] bg-black/95 backdrop-blur-md flex items-center justify-center p-4">
       <div class="bg-[#1a1a1a] border border-gray-800 w-full max-w-sm rounded-3xl p-8 shadow-2xl animate-scaleIn">
          <div class="flex items-center justify-between mb-8">
            <h3 class="text-xl font-black text-white uppercase tracking-widest">Đóng Ca & Đối Soát</h3>
            <button @click="showCloseShiftModal = false" class="text-gray-500 hover:text-white transition-colors">
              <i class="fa-solid fa-xmark text-xl"></i>
            </button>
          </div>

          <div class="space-y-6">
            <div class="bg-black/30 rounded-2xl p-4 border border-white/5 flex items-center justify-between">
               <span class="text-gray-500 text-xs uppercase font-bold">Số dư đầu ca</span>
               <span class="text-white font-black">{{ formatPrice(currentShift?.initialBalance || 0) }}</span>
            </div>
            
            <div class="space-y-2">
              <label class="text-[10px] text-gray-500 uppercase font-black ml-1">Tiền mặt cuối ca thực tế</label>
              <input :value="displayFinalBalance"
                     @input="e => displayFinalBalance = e.target.value"
                     type="text" 
                     class="w-full bg-black/40 border border-gray-800 rounded-2xl py-4 px-5 text-white text-xl font-bold focus:outline-none focus:border-red-500/50 transition-all"
                     placeholder="Nhập số tiền...">
            </div>

            <button @click="handleCloseShift" 
                    :disabled="submitting"
                    class="w-full bg-red-600 hover:bg-red-700 text-white py-4 rounded-2xl font-black uppercase tracking-widest transition-all shadow-lg shadow-red-600/20 flex items-center justify-center gap-3">
              <i v-if="submitting" class="fa-solid fa-circle-notch fa-spin"></i>
              <span v-else>Xác Nhận Đóng Ca</span>
            </button>
          </div>
       </div>
    </div>

    <!-- POS History Modal -->
    <div v-if="showHistoryModal" class="fixed inset-0 z-[110] bg-black/95 backdrop-blur-md flex items-center justify-center p-4 print:hidden">
       <div class="bg-[#1a1a1a] border border-gray-800 w-full max-w-3xl rounded-3xl p-8 shadow-2xl animate-scaleIn flex flex-col max-h-[90vh]">
          <div class="flex items-center justify-between mb-6">
            <h3 class="text-xl font-black text-white uppercase tracking-widest"><i class="fa-solid fa-list-check text-[#ff8c00] mr-2"></i> Lịch sử Hóa Đơn (Ca Này)</h3>
            <button @click="showHistoryModal = false" class="text-gray-500 hover:text-white transition-colors">
              <i class="fa-solid fa-xmark text-xl"></i>
            </button>
          </div>

          <div class="flex-1 overflow-y-auto custom-scrollbar pr-2 space-y-4">
            <div v-if="loadingHistory" class="flex justify-center p-10"><i class="fa-solid fa-circle-notch fa-spin text-3xl text-[#ff8c00]"></i></div>
            <div v-else-if="myOrders.length === 0" class="text-center p-10 text-gray-500 font-medium">Chưa có hóa đơn nào được tạo trong ca này.</div>
            <div v-else v-for="order in myOrders" :key="order.id" class="bg-black/40 border border-gray-800 rounded-2xl p-4 flex gap-4 items-start">
               <div class="w-12 h-12 bg-[#ff8c00]/10 text-[#ff8c00] rounded-xl flex items-center justify-center font-black flex-shrink-0">
                  #{{ order.id }}
               </div>
               <div class="flex-1">
                 <div class="flex justify-between items-start mb-2">
                   <div>
                     <span class="text-white font-bold">{{ formatDateTime(order.orderDate) }}</span>
                     <span class="text-green-500 text-xs font-bold px-2 py-0.5 rounded ml-2 bg-green-500/10 border border-green-500/20">THANH TOÁN XONG</span>
                   </div>
                   <div class="text-[#ff8c00] font-black text-lg">{{ formatPrice(order.totalAmount) }}</div>
                 </div>
                 
                 <div class="text-xs text-gray-500 mb-1">
                    <span v-for="(detail, i) in order.orderDetails" :key="detail.id">
                       {{ detail.quantity }}x {{ detail.product?.name }}<span v-if="i < order.orderDetails.length - 1">, </span>
                    </span>
                 </div>
                 <div v-if="order.voucherCode" class="text-[10px] text-green-500 font-bold bg-green-500/10 px-2 py-0.5 flex items-center gap-1 rounded inline-flex border border-green-500/20">
                    <i class="fa-solid fa-ticket"></i> Dùng mã: {{ order.voucherCode }} (-{{ formatPrice(order.discountAmount || 0) }})
                 </div>
               </div>
            </div>
          </div>
       </div>
    </div>

    <!-- Template Hóa Đơn (Ẩn, chỉ hiện khi in) -->
    <div id="print-receipt" class="hidden print:block bg-white text-black p-4 font-mono text-[11px] w-[80mm] mx-auto">
      <div class="text-center border-b border-dashed border-black pb-2 mb-2">
        <h2 class="text-sm font-bold uppercase">POLY CAFE</h2>
        <p class="text-[9px]">Quang Trung, Q.12, TP.HCM - 028.3715.9999</p>
      </div>
      
      <div class="mb-2 text-[9px] space-y-0.5">
        <div class="flex justify-between">
          <span>Ngày:</span> <span>{{ formatDateTime(new Date()) }}</span>
        </div>
        <div class="flex justify-between">
          <span>Thu ngân:</span> <span>{{ authStore.user?.name || 'Staff' }}</span>
        </div>
      </div>

      <table class="w-full mb-2 border-b border-dashed border-black pb-2">
        <thead>
          <tr class="border-b border-black text-[9px]">
            <th class="text-left py-1 uppercase">Món</th>
            <th class="text-center py-1 px-1 uppercase">SL</th>
            <th class="text-right py-1 uppercase">T.Tiền</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in posCart" :key="item.product.id" class="text-[10px]">
            <td class="py-1">{{ item.product.name }}</td>
            <td class="text-center py-1 px-1">{{ item.quantity }}</td>
            <td class="text-right py-1">{{ formatPrice(item.product.price * item.quantity).replace('₫', '') }}</td>
          </tr>
        </tbody>
      </table>

      <div class="flex justify-between text-[10px] uppercase mb-1">
        <span>Tạm tính:</span>
        <span>{{ formatPrice(subtotal) }}</span>
      </div>
      <div v-if="appliedVoucher" class="flex justify-between text-[10px] uppercase mb-1 border-b border-dashed border-black pb-1">
        <span>Voucher ({{ appliedVoucher.code }}):</span>
        <span>-{{ formatPrice(appliedVoucher.discountAmount) }}</span>
      </div>
      <div class="flex justify-between font-bold text-xs uppercase pt-1">
        <span>Tổng cộng:</span>
        <span>{{ formatPrice(finalTotal) }}</span>
      </div>

      <div class="mt-4 text-center">
        <p class="font-bold uppercase text-[9px]">Cảm ơn & Hẹn gặp lại!</p>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';
import { useAuthStore } from '../stores/auth';

const authStore = useAuthStore();
const loading = ref(true);
const loadingProducts = ref(false);
const submitting = ref(false);
const processingCheckout = ref(false);
const currentShift = ref(null);
const initialBalance = ref(0);
const finalBalance = ref(0);
const showCloseShiftModal = ref(false);

const showHistoryModal = ref(false);
const loadingHistory = ref(false);
const myOrders = ref([]);

// Computed for formatted currency input
const displayInitialBalance = computed({
  get: () => initialBalance.value === 0 ? '' : initialBalance.value.toString().replace(/\B(?=(\d{3})+(?!\d))/g, "."),
  set: (val) => {
    const num = parseInt(val.replace(/\./g, '')) || 0;
    initialBalance.value = num;
  }
});

const displayFinalBalance = computed({
  get: () => finalBalance.value === 0 ? '' : finalBalance.value.toString().replace(/\B(?=(\d{3})+(?!\d))/g, "."),
  set: (val) => {
    const num = parseInt(val.replace(/\./g, '')) || 0;
    finalBalance.value = num;
  }
});

const categories = ref([]);
const products = ref([]);
const selectedCategory = ref(null);
const searchQuery = ref('');
const posCart = ref([]);

// Fetch Initial Data
const loadInitialData = async () => {
  try {
    loading.value = true;
    const shiftRes = await api.get('/shifts/current');
    if (shiftRes.data.success) {
      currentShift.value = shiftRes.data.data;
    }

    const catRes = await api.get('/categories');
    categories.value = catRes.data.data;

    await loadProducts();
  } catch (err) {
    console.error("Lỗi tải dữ liệu ban đầu:", err);
  } finally {
    loading.value = false;
  }
};

const loadProducts = async () => {
  try {
    loadingProducts.value = true;
    const res = await api.get('/products');
    products.value = res.data.data;
  } catch (err) {
    console.error("Lỗi tải sản phẩm:", err);
  } finally {
    loadingProducts.value = false;
  }
};

// Shift Actions
const handleOpenShift = async () => {
  if (initialBalance.value < 0) return alert("Số tiền không hợp lệ");
  submitting.value = true;
  try {
    const res = await api.post('/shifts/open', { initialBalance: initialBalance.value });
    if (res.data.success) {
      currentShift.value = res.data.data;
      alert("Mở ca thành công! Chúc đại ca một ngày mua may bán đắt.");
    }
  } catch (err) {
    alert(err.response?.data?.message || "Lỗi khi mở ca");
  } finally {
    submitting.value = false;
  }
};

const handleCloseShift = async () => {
  submitting.value = true;
  try {
    const res = await api.post('/shifts/close', { finalBalance: finalBalance.value });
    if (res.data.success) {
      const closedShift = res.data.data;
      alert(`Đóng ca thành công!\nTổng doanh thu: ${formatPrice(closedShift.totalRevenue)}\nSố dư cuối: ${formatPrice(closedShift.finalBalance)}`);
      currentShift.value = null;
      showCloseShiftModal.value = false;
    }
  } catch (err) {
    alert(err.response?.data?.message || "Lỗi khi đóng ca");
  } finally {
    submitting.value = false;
  }
};

// POS Actions
const filteredProducts = computed(() => {
  let result = products.value;
  if (selectedCategory.value) {
    result = result.filter(p => p.category?.id === selectedCategory.value);
  }
  if (searchQuery.value) {
    result = result.filter(p => p.name.toLowerCase().includes(searchQuery.value.toLowerCase()));
  }
  return result;
});

const subtotal = computed(() => {
  return posCart.value.reduce((sum, item) => sum + (item.product.price * item.quantity), 0);
});

const addToCart = (product) => {
  const existing = posCart.value.find(item => item.product.id === product.id);
  if (existing) {
    existing.quantity++;
  } else {
    posCart.value.push({ product, quantity: 1 });
  }
};

const increaseQty = (item) => item.quantity++;
const decreaseQty = (item) => {
  if (item.quantity > 1) {
    item.quantity--;
  } else {
    const index = posCart.value.indexOf(item);
    posCart.value.splice(index, 1);
  }
};

const clearCart = () => posCart.value = [];

const handlePrint = () => {
  if (posCart.value.length === 0) return alert("Giỏ hàng trống!");

  // Build rows from cart
  const rows = posCart.value.map((item, i) => `
    <tr>
      <td style="padding:10px 8px;border-bottom:1px solid #eee;text-align:center">${i + 1}</td>
      <td style="padding:10px 8px;border-bottom:1px solid #eee">${item.product.name}</td>
      <td style="padding:10px 8px;border-bottom:1px solid #eee;text-align:center">${item.quantity}</td>
      <td style="padding:10px 8px;border-bottom:1px solid #eee;text-align:right">${formatPrice(item.product.price)}</td>
      <td style="padding:10px 8px;border-bottom:1px solid #eee;text-align:right;font-weight:600">${formatPrice(item.product.price * item.quantity)}</td>
    </tr>
  `).join('');

  const now = formatDateTime(new Date());
  const staff = authStore.user?.name || 'Staff';
  const total = formatPrice(subtotal.value);
  const itemCount = posCart.value.reduce((s, i) => s + i.quantity, 0);

  const printWindow = window.open('', '_blank', 'width=800,height=900');
  printWindow.document.write(`<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Hoa don tam tinh - Poly Cafe</title>
  <style>
    *{margin:0;padding:0;box-sizing:border-box}
    body{font-family:'Segoe UI',Arial,sans-serif;font-size:15px;color:#222;background:#fff;padding:0}
    .page{width:100%;max-width:100%;padding:40px}
    .header{text-align:center;padding-bottom:20px;border-bottom:3px double #222;margin-bottom:24px}
    .header h1{font-size:28px;font-weight:800;letter-spacing:2px;margin-bottom:4px}
    .header p{font-size:13px;color:#666}
    .bill-title{text-align:center;font-size:22px;font-weight:700;text-transform:uppercase;letter-spacing:3px;margin:20px 0;color:#333}
    .info{display:flex;justify-content:space-between;margin-bottom:20px;font-size:14px;color:#555}
    table{width:100%;border-collapse:collapse;margin-bottom:24px}
    thead th{background:#f5f5f5;padding:12px 8px;font-size:13px;text-transform:uppercase;letter-spacing:1px;font-weight:700;border-top:2px solid #222;border-bottom:2px solid #222}
    .summary{display:flex;flex-direction:column;align-items:flex-end;gap:8px;padding-top:16px;border-top:2px solid #222}
    .summary .row{display:flex;justify-content:space-between;width:300px;font-size:15px}
    .summary .total{font-size:22px;font-weight:800;border-top:2px solid #222;padding-top:10px;margin-top:4px}
    .footer-note{text-align:center;margin-top:40px;padding-top:20px;border-top:1px dashed #ccc;font-size:14px;color:#888}
    .footer-note strong{color:#222}
    @page{size:A4;margin:20mm}
  </style>
</head>
<body>
  <div class="page">
    <div class="header">
      <h1>POLY CAFE</h1>
      <p>Quang Trung, Q.12, TP.HCM &mdash; 028.3715.9999</p>
    </div>

    <div class="bill-title">Hoa don tam tinh</div>

    <div class="info">
      <div><strong>Ngay:</strong> ${now}</div>
      <div><strong>Thu ngan:</strong> ${staff}</div>
    </div>

    <table>
      <thead>
        <tr>
          <th style="text-align:center;width:50px">STT</th>
          <th style="text-align:left">Ten mon</th>
          <th style="text-align:center;width:60px">SL</th>
          <th style="text-align:right;width:120px">Don gia</th>
          <th style="text-align:right;width:140px">Thanh tien</th>
        </tr>
      </thead>
      <tbody>${rows}</tbody>
    </table>

    <div class="summary">
      <div class="row">
        <span>So mon:</span>
        <span>${itemCount}</span>
      </div>
      <div class="row total">
        <span>TONG CONG:</span>
        <span>${total}</span>
      </div>
    </div>

    <div class="footer-note">
      <p><strong>Cam on & Hen gap lai!</strong></p>
      <p>Day la hoa don tam tinh, khong co gia tri thanh toan.</p>
    </div>
  </div>
</body>
</html>`);
  printWindow.document.close();
  printWindow.focus();
  setTimeout(() => {
    printWindow.print();
    printWindow.close();
  }, 300);
};

// Voucher
const voucherCode = ref('');
const checkingVoucher = ref(false);
const appliedVoucher = ref(null);
const voucherError = ref('');

const finalTotal = computed(() => {
  let total = subtotal.value;
  if (appliedVoucher.value) {
    total = Math.max(0, total - appliedVoucher.value.discountAmount);
  }
  return total;
});

const checkVoucher = async () => {
  if (!voucherCode.value.trim()) return;
  checkingVoucher.value = true;
  voucherError.value = '';
  try {
    const res = await api.get(`/vouchers/check/${voucherCode.value.trim()}`, {
      params: { orderAmount: subtotal.value }
    });
    if (res.data.success) {
      appliedVoucher.value = res.data.data;
    } else {
      voucherError.value = res.data.message;
    }
  } catch (err) {
    voucherError.value = 'Lỗi kiểm tra mã giảm giá';
  } finally {
    checkingVoucher.value = false;
  }
};

const removeVoucher = () => {
  appliedVoucher.value = null;
  voucherCode.value = '';
  voucherError.value = '';
};

const handlePOSCheckout = async () => {
  if (posCart.value.length === 0) return;
  processingCheckout.value = true;
  try {
    const orderData = {
        totalAmount: finalTotal.value,
        note: "Đơn hàng tại quầy (POS)",
        orderSource: 'POS',
        status: 'PENDING',
        voucherCode: appliedVoucher.value ? appliedVoucher.value.code : null,
        orderDetails: posCart.value.map(item => ({
            productId: item.product.id,
            quantity: item.quantity,
            priceAtTimeOfPurchase: item.product.price
        }))
    };
    
    const res = await api.post('/orders', orderData);
    if (res.data.success) {
        handlePrint();
        alert("Thanh toán thành công! Đã mở lệnh in hóa đơn.");
        clearCart();
        removeVoucher();
    }
  } catch (err) {
    alert("Lỗi thanh toán: " + (err.response?.data?.message || err.message));
  } finally {
    processingCheckout.value = false;
  }
};

const openHistoryModal = async () => {
  showHistoryModal.value = true;
  loadingHistory.value = true;
  try {
    const res = await api.get('/orders/my-pos-history');
    if (res.data.success) {
      // Chỉ lấy hóa đơn trong ca hiện tại bằng cách filter orderDate >= shift.startTime
      if (currentShift.value) {
        const shiftStart = new Date(currentShift.value.startTime).getTime();
        myOrders.value = res.data.data.filter(o => new Date(o.orderDate).getTime() >= shiftStart);
      } else {
        myOrders.value = res.data.data;
      }
    }
  } catch(err) {
      console.error("Lỗi lấy lịch sử", err);
  } finally {
      loadingHistory.value = false;
  }
};

// Utilities
const formatPrice = (price) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
};

const formatDateTime = (date) => {
  if (!date) return "--:--";
  return new Date(date).toLocaleString('vi-VN');
};

onMounted(loadInitialData);
</script>

<style scoped>
@media print {
  /* Ẩn TUYỆT ĐỐI tất cả mọi thứ trên trang */
  * {
    visibility: hidden !important;
    margin: 0 !important;
    padding: 0 !important;
  }

  /* Chỉ hiển thị duy nhất khối hóa đơn */
  #print-receipt, #print-receipt * {
    visibility: visible !important;
  }

  #print-receipt {
    display: block !important;
    position: absolute !important;
    left: 0 !important;
    top: 0 !important;
    width: 80mm !important;
    background: white !important;
    color: black !important;
    padding: 4mm !important;
    border: none !important;
  }

  @page {
    size: 80mm auto;
    margin: 0;
  }
}

.no-scrollbar::-webkit-scrollbar { display: none; }
.no-scrollbar { -ms-overflow-style: none; scrollbar-width: none; }

.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #222; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #333; }

@keyframes scaleIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}
.animate-scaleIn { animation: scaleIn 0.3s ease-out; }
</style>
