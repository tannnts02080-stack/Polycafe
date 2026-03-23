<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-7xl mx-auto">
      
      <!-- Header -->
      <div class="flex flex-col md:flex-row md:items-center justify-between gap-6 mb-8">
        <div>
          <h1 class="text-3xl font-black text-white flex items-center gap-3">
            <i class="fa-solid fa-file-invoice-dollar text-green-500"></i> Quản Lý Lương & Thanh Toán
          </h1>
          <p class="text-gray-500 text-sm mt-1">Duyệt lệnh rút tiền, trả lương thủ công, thưởng và phạt nhân viên.</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-4">
          <div class="relative">
             <i class="fa-solid fa-search absolute left-4 top-1/2 -translate-y-1/2 text-gray-500"></i>
             <input v-model="searchQuery" type="text" placeholder="Tìm theo tên NV, mã GD, STK..." 
                    class="bg-[#1a1a1a] border border-gray-800 text-white pl-10 pr-4 py-3 rounded-2xl outline-none focus:border-green-500 w-full sm:w-64 md:w-80 transition-colors">
          </div>
          <button @click="showManualModal = true" class="bg-green-500 text-white px-6 py-3 rounded-2xl font-bold uppercase hover:bg-green-600 transition-colors shadow-lg shadow-green-500/20 flex items-center justify-center gap-2">
             <i class="fa-solid fa-plus"></i> Phiếu Kế Toán
          </button>
        </div>
      </div>

      <!-- Quick Stats -->
      <div class="grid grid-cols-2 lg:grid-cols-4 gap-4 sm:gap-6 mb-8">
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-6">
          <div class="text-gray-500 text-[10px] sm:text-xs font-black uppercase tracking-wider mb-2">Chờ Duyệt Rút Tiền</div>
          <div class="text-2xl sm:text-3xl font-black text-yellow-500">{{ formatPrice(stats.pendingAmount) }}</div>
          <div class="text-xs text-gray-500 mt-1">{{ stats.pendingCount }} lệnh chờ xử lý</div>
        </div>
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-6">
          <div class="text-gray-500 text-[10px] sm:text-xs font-black uppercase tracking-wider mb-2">Đã Chi Trả (Tháng này)</div>
          <div class="text-2xl sm:text-3xl font-black text-green-500">{{ formatPrice(stats.paidAmount) }}</div>
        </div>
      </div>

      <!-- Tabs -->
      <div class="flex gap-2 sm:gap-6 border-b border-gray-800 mb-8 overflow-x-auto custom-scrollbar">
        <button @click="activeTab = 'pending'" 
                :class="activeTab === 'pending' ? 'text-yellow-500 border-yellow-500 bg-yellow-500/5' : 'text-gray-500 border-transparent hover:text-gray-300'" 
                class="pb-3 px-4 border-b-2 font-black uppercase text-sm sm:text-base whitespace-nowrap transition-colors rounded-t-lg">
          <i class="fa-solid fa-clock-rotate-left mr-2"></i> Yêu Cầu Rút Tiền 
          <span v-if="stats.pendingCount > 0" class="ml-2 bg-yellow-500 text-black px-2 py-0.5 rounded-full text-[10px]">{{ stats.pendingCount }}</span>
        </button>
        <button @click="activeTab = 'history'" 
                :class="activeTab === 'history' ? 'text-[#ff8c00] border-[#ff8c00] bg-[#ff8c00]/5' : 'text-gray-500 border-transparent hover:text-gray-300'" 
                class="pb-3 px-4 border-b-2 font-black uppercase text-sm sm:text-base whitespace-nowrap transition-colors rounded-t-lg">
          <i class="fa-solid fa-list-check mr-2"></i> Lịch Sử Giao Dịch
        </button>
        <button @click="activeTab = 'balances'" 
                :class="activeTab === 'balances' ? 'text-blue-500 border-blue-500 bg-blue-500/5' : 'text-gray-500 border-transparent hover:text-gray-300'" 
                class="pb-3 px-4 border-b-2 font-black uppercase text-sm sm:text-base whitespace-nowrap transition-colors rounded-t-lg">
          <i class="fa-solid fa-users mr-2"></i> Dư Nợ Nhân Viên
        </button>
      </div>

      <!-- TAB 1: PENDING WITHDRAWALS -->
      <div v-show="activeTab === 'pending'" class="animate-fadeIn">
        <div v-if="pendingRequests.length === 0" class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-16 flex flex-col items-center text-center">
          <i class="fa-solid fa-check-double text-4xl text-green-500/50 mb-6"></i>
          <h3 class="text-xl font-bold text-white mb-2" v-if="searchQuery">Không có kết quả tìm kiếm</h3>
          <h3 class="text-xl font-bold text-white mb-2" v-else>Không có yêu cầu nào</h3>
          <p class="text-gray-500 max-w-sm">Tất cả các lệnh rút tiền đã được xử lý xong!</p>
        </div>

        <div v-else class="grid grid-cols-1 lg:grid-cols-2 gap-6">
           <div v-for="req in pendingRequests" :key="req.id" class="bg-[#1a1a1a] border border-yellow-500/20 rounded-3xl p-6 relative overflow-hidden">
             <div class="absolute right-0 top-0 bg-yellow-500/10 text-yellow-500 text-[10px] font-bold px-3 py-1 rounded-bl-xl border-b border-l border-yellow-500/20">CHỜ DUYỆT</div>
             
             <div class="flex items-start justify-between mb-4">
               <div class="flex items-center gap-3">
                 <div class="w-12 h-12 rounded-full bg-gray-800 flex items-center justify-center overflow-hidden shrink-0">
                    <img v-if="req.user.avatarUrl" :src="req.user.avatarUrl" class="w-full h-full object-cover">
                    <span v-else class="text-gray-400 font-bold">{{ req.user.fullName.charAt(0) }}</span>
                 </div>
                 <div>
                   <div class="text-white font-bold">{{ req.user.fullName }}</div>
                   <div class="text-xs text-gray-500">Mã yêu cầu: #TX-{{ String(req.id).padStart(5, '0') }}</div>
                 </div>
               </div>
               <div class="text-right">
                 <div class="text-2xl font-black text-yellow-500">{{ formatPrice(req.amount) }}</div>
                 <div class="text-[10px] text-gray-500">{{ formatDateTime(req.createdAt) }}</div>
               </div>
             </div>

             <div class="bg-black/50 rounded-2xl p-4 mb-6 border border-gray-800">
                <div class="grid grid-cols-2 gap-4 text-xs">
                   <div>
                      <div class="text-gray-500 mb-1 uppercase text-[10px] font-bold">Ngân hàng</div>
                      <div class="text-white font-bold">{{ req.bankName }}</div>
                   </div>
                   <div>
                      <div class="text-gray-500 mb-1 uppercase text-[10px] font-bold">Số tài khoản</div>
                      <div class="text-white font-bold">{{ req.accountNumber }}</div>
                   </div>
                   <div class="col-span-2">
                      <div class="text-gray-500 mb-1 uppercase text-[10px] font-bold">Tên chủ tài khoản</div>
                      <div class="text-white font-bold">{{ req.accountName }}</div>
                   </div>
                   <div class="col-span-2" v-if="req.note">
                      <div class="text-gray-500 mb-1 uppercase text-[10px] font-bold">Ghi chú từ NV</div>
                      <div class="text-gray-300 italic">"{{ req.note }}"</div>
                   </div>
                </div>
             </div>

             <div class="flex gap-3">
               <button @click="openRejectModal(req)" class="flex-1 py-3 rounded-xl font-bold uppercase text-red-500 bg-red-500/10 border border-red-500/20 hover:bg-red-500 hover:text-white transition-colors">Từ chối & Hoàn ví</button>
               <button @click="approveWithdrawal(req.id)" class="flex-[2] py-3 rounded-xl font-bold uppercase text-white bg-green-500 hover:bg-green-600 transition-colors shadow-lg shadow-green-500/20">Đã chuyển khoản xong</button>
             </div>
           </div>
        </div>
      </div>

      <!-- TAB 2: HISTORY -->
      <div v-show="activeTab === 'history'" class="animate-fadeIn">
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl overflow-hidden shadow-2xl">
          <div class="overflow-x-auto">
            <table class="w-full text-left border-collapse min-w-[900px]">
              <thead>
                <tr class="bg-black/40 border-b border-gray-800 text-[10px] sm:text-xs uppercase tracking-wider text-gray-500">
                  <th class="p-4 font-bold">Mã / Thời gian</th>
                  <th class="p-4 font-bold">Nhân Viên</th>
                  <th class="p-4 font-bold">Phân Loại</th>
                  <th class="p-4 font-bold text-right">Số Tiền</th>
                  <th class="p-4 font-bold text-center">Trạng Thái</th>
                  <th class="p-4 font-bold">Ghi Chú</th>
                </tr>
              </thead>
              <tbody class="text-xs sm:text-sm divide-y divide-gray-800/50">
                <tr v-for="tx in completedTransactions" :key="tx.id" class="hover:bg-white/5 transition-colors">
                  <td class="p-4">
                    <div class="text-gray-300 font-mono text-xs mb-1">#TX-{{ String(tx.id).padStart(5, '0') }}</div>
                    <div class="text-gray-500 text-[10px]">{{ formatDateTime(tx.createdAt) }}</div>
                  </td>
                  <td class="p-4 font-bold text-white">{{ tx.user.fullName }}</td>
                  <td class="p-4">
                    <span v-if="tx.type === 'SHIFT_SALARY'" class="text-green-500 font-bold"><i class="fa-solid fa-briefcase mr-1"></i> Tích Lương Ca</span>
                    <span v-else-if="tx.type === 'WITHDRAW'" class="text-yellow-500 font-bold"><i class="fa-solid fa-money-bill-transfer mr-1"></i> Rút Lương </span>
                    <span v-else-if="tx.type === 'PAYMENT'" class="text-blue-500 font-bold"><i class="fa-solid fa-hand-holding-dollar mr-1"></i> Thanh toán thủ công</span>
                    <span v-else-if="tx.type === 'DEDUCTION'" class="text-red-500 font-bold"><i class="fa-solid fa-file-invoice-dollar mr-1"></i> Phạt tiền</span>
                    <span v-else-if="tx.type === 'BONUS'" class="text-purple-500 font-bold"><i class="fa-solid fa-gift mr-1"></i> Thưởng</span>
                    <span v-else>{{ tx.type }}</span>
                  </td>
                  <td class="p-4 font-black text-right" :class="getAmountColorAdmin(tx.type)">
                    {{ getAmountPrefixAdmin(tx.type) }}{{ formatPrice(tx.amount) }}
                  </td>
                  <td class="p-4 text-center">
                    <span v-if="tx.status === 'COMPLETED'" class="inline-flex px-2 py-1 bg-green-500/10 border border-green-500/20 text-green-500 rounded text-[10px] font-bold">THÀNH CÔNG</span>
                    <span v-else-if="tx.status === 'REJECTED'" class="inline-flex px-2 py-1 bg-red-500/10 border border-red-500/20 text-red-500 rounded text-[10px] font-bold">TỪ CHỐI</span>
                  </td>
                  <td class="p-4 text-gray-400 text-[10px] max-w-[250px]">
                    <div class="line-clamp-2" :title="tx.note">{{ tx.note }}</div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- TAB 3: STAFF BALANCES -->
      <div v-show="activeTab === 'balances'" class="animate-fadeIn">
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
           <div v-if="filteredStaffBalances.length === 0" class="col-span-full text-center text-gray-500 italic py-10">
              Không tìm thấy nhân viên nào phù hợp.
           </div>
           <div v-for="staff in filteredStaffBalances" :key="staff.id" class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-6 flex flex-col justify-between">
              <div class="flex items-center justify-between mb-4">
                 <div class="flex items-center gap-3">
                   <div class="w-12 h-12 rounded-full bg-gray-800 flex items-center justify-center overflow-hidden shrink-0">
                      <img v-if="staff.avatarUrl" :src="staff.avatarUrl" class="w-full h-full object-cover">
                      <span v-else class="text-gray-400 font-bold">{{ staff.fullName.charAt(0) }}</span>
                   </div>
                   <div>
                     <div class="text-white font-bold">{{ staff.fullName }}</div>
                     <div class="text-[10px] text-gray-500 uppercase tracking-widest">{{ staff.role }}</div>
                   </div>
                 </div>
              </div>

              <!-- Thẻ tài khoản ngân hàng -->
              <div class="mb-4 bg-black/40 border border-gray-800/50 rounded-xl p-3 text-xs flex items-center gap-3">
                 <div class="w-8 h-8 rounded-full bg-blue-500/10 text-blue-500 flex items-center justify-center shrink-0">
                    <i class="fa-solid fa-building-columns"></i>
                 </div>
                 <div v-if="staff.bankName || staff.accountNumber" class="flex-1">
                    <div class="text-gray-400 text-[10px] mb-0.5"><span class="font-bold text-gray-300 text-xs">{{ staff.bankName }}</span></div>
                    <div class="text-white font-mono tracking-wider">{{ staff.accountNumber }}</div>
                    <div class="text-gray-500 uppercase text-[10px]">{{ staff.accountName }}</div>
                 </div>
                 <div v-else class="text-gray-600 italic flex-1 text-[10px]">
                    Chưa cập nhật Tài khoản Ngân hàng
                 </div>
              </div>
              <div class="bg-black/30 rounded-2xl p-4 text-center border border-gray-800 mb-4">
                 <div class="text-[10px] font-bold text-gray-500 uppercase mb-1">Dư nợ lương (Cần trả)</div>
                 <div class="text-2xl font-black text-blue-400">{{ formatPrice(staff.salaryBalance) }}</div>
              </div>
              <button @click="prefillManualPayment(staff)" class="w-full py-2.5 rounded-xl border border-blue-500/20 bg-blue-500/10 text-blue-500 font-bold hover:bg-blue-500 hover:text-white transition-colors text-sm">
                 Thanh toán cho người này
              </button>
           </div>
        </div>
      </div>

    </div>

    <!-- MODAL MANUAL VOUCHER -->
    <div v-if="showManualModal" class="fixed inset-0 z-[100] bg-black/90 backdrop-blur-sm flex items-center justify-center p-4">
      <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl w-full max-w-lg shadow-2xl animate-scaleIn flex flex-col max-h-[90vh]">
         <div class="p-6 sm:p-8 border-b border-gray-800 flex justify-between items-center shrink-0">
            <h3 class="text-xl sm:text-2xl outline-none font-black text-white uppercase flex items-center gap-2">
               <i class="fa-solid fa-file-signature text-green-500"></i> Phiếu Kế Toán
            </h3>
            <button @click="showManualModal = false" class="text-gray-500 hover:text-white transition-colors"><i class="fa-solid fa-xmark text-xl"></i></button>
         </div>
         
         <div class="p-6 sm:p-8 overflow-y-auto custom-scrollbar">
            <form @submit.prevent="submitManual" class="space-y-5">
               
               <div>
                  <label class="block text-gray-400 text-[10px] font-bold uppercase mb-2">Nhân viên nhận/bị trừ *</label>
                  <select v-model="manualForm.userId" required class="w-full bg-[#111] border border-gray-800 rounded-xl px-4 py-3 text-white focus:border-green-500 outline-none transition-colors">
                     <option value="" disabled>-- Chọn Nhân Viên --</option>
                     <option v-for="s in staffBalances" :key="s.id" :value="s.id">{{ s.fullName }} (Ví: {{ formatPrice(s.salaryBalance) }})</option>
                  </select>
               </div>

               <div>
                  <label class="block text-gray-400 text-[10px] font-bold uppercase mb-2">Loại giao dịch *</label>
                  <div class="grid grid-cols-3 gap-2">
                     <button type="button" @click="manualForm.type = 'PAYMENT'" :class="manualForm.type === 'PAYMENT' ? 'bg-blue-500 text-white border-blue-500' : 'bg-[#111] text-gray-400 border-gray-800'" class="p-2 rounded-xl text-[10px] font-bold border transition-colors flex flex-col items-center gap-1 justify-center"><i class="fa-solid fa-hand-holding-dollar text-base"></i> Thanh Toán / Trả Lương (Trừ ví)</button>
                     <button type="button" @click="manualForm.type = 'DEDUCTION'" :class="manualForm.type === 'DEDUCTION' ? 'bg-red-500 text-white border-red-500' : 'bg-[#111] text-gray-400 border-gray-800'" class="p-2 rounded-xl text-[10px] font-bold border transition-colors flex flex-col items-center gap-1 justify-center"><i class="fa-solid fa-file-invoice-dollar text-base"></i> Phạt Tiền / Trừ Lương (Trừ ví)</button>
                     <button type="button" @click="manualForm.type = 'BONUS'" :class="manualForm.type === 'BONUS' ? 'bg-purple-500 text-white border-purple-500' : 'bg-[#111] text-gray-400 border-gray-800'" class="p-2 rounded-xl text-[10px] font-bold border transition-colors flex flex-col items-center gap-1 justify-center"><i class="fa-solid fa-gift text-base"></i> Thưởng Thêm (Cộng ví)</button>
                  </div>
               </div>

               <div>
                  <label class="block text-gray-400 text-[10px] font-bold uppercase mb-2">Số tiền *</label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none text-green-500 font-bold">₫</div>
                    <input :value="displayAmount" @input="handleAmountInput" type="text" required
                           class="w-full bg-[#111] border border-gray-800 rounded-xl pl-8 pr-4 py-3 text-white font-bold focus:border-green-500 outline-none transition-colors" placeholder="Ví dụ: 50.000">
                  </div>
                  <p v-if="isWarningDeduction" class="text-yellow-500 text-[10px] mt-1"><i class="fa-solid fa-triangle-exclamation"></i> Cảnh báo: Số tiền trừ lớn hơn số dư ví hiện tại của nhân viên!</p>
               </div>

               <div>
                  <label class="block text-gray-400 text-[10px] font-bold uppercase mb-2">Lý do / Ghi chú *</label>
                  <textarea v-model="manualForm.note" required class="w-full bg-[#111] border border-gray-800 rounded-xl px-4 py-3 text-white focus:border-green-500 outline-none resize-none h-20 transition-colors" placeholder="Ví dụ: Thanh toán lương nửa tháng 3..."></textarea>
               </div>

               <div v-if="manualError" class="bg-red-500/10 border border-red-500/20 text-red-500 text-xs p-3 rounded-lg">{{ manualError }}</div>

               <div class="pt-4 flex gap-4">
                  <button type="button" @click="showManualModal = false" class="flex-1 py-3 rounded-xl font-bold uppercase text-gray-400 bg-[#222] hover:bg-gray-800 transition-colors">Hủy</button>
                  <button type="submit" :disabled="submitting || !manualForm.amount || !manualForm.userId" 
                          class="flex-[2] py-3 rounded-xl font-bold uppercase bg-green-500 text-white hover:bg-green-600 transition-colors flex justify-center items-center gap-2">
                     <i v-if="submitting" class="fa-solid fa-circle-notch fa-spin"></i> Xác nhận lập phiếu
                  </button>
               </div>
            </form>
         </div>
      </div>
    </div>

    <!-- MODAL REJECT -->
    <div v-if="showRejectModal" class="fixed inset-0 z-[100] bg-black/90 backdrop-blur-sm flex items-center justify-center p-4">
      <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl w-full max-w-sm p-8 shadow-2xl animate-scaleIn">
         <h3 class="text-xl font-black text-red-500 uppercase mb-4 text-center">Từ Chối Rút Tiền</h3>
         <p class="text-sm text-gray-400 mb-6 text-center">Bạn đang từ chối khoản tiền <strong>{{ formatPrice(rejectData?.amount) }}</strong> của <strong>{{ rejectData?.user?.fullName }}</strong>. Tiền sẽ được cộng lại vào ví nhân viên.</p>
         
         <div class="mb-6">
            <label class="block text-gray-400 text-[10px] font-bold uppercase mb-2">Lý do từ chối *</label>
            <input v-model="rejectReason" type="text" required class="w-full bg-[#111] border border-gray-800 rounded-xl px-4 py-3 text-white focus:border-red-500 outline-none transition-colors" placeholder="Ví dụ: Sai số tài khoản...">
         </div>

         <div class="flex gap-4">
            <button @click="showRejectModal = false" class="flex-1 py-3 rounded-xl font-bold uppercase text-gray-400 hover:bg-gray-800 transition-colors">Hủy</button>
            <button @click="submitReject" :disabled="submitting || !rejectReason.trim()" 
                    class="flex-[1.5] py-3 rounded-xl font-bold uppercase bg-red-500 text-white hover:bg-red-600 transition-colors disabled:opacity-50 flex justify-center gap-2">
               Xác nhận từ chối
            </button>
         </div>
      </div>
    </div>

  </main>
</template>

<script setup>
import { ref, onMounted, computed, reactive } from 'vue';
import api from '../services/api';

const activeTab = ref('pending'); // pending | history | balances
const loading = ref(true);
const transactions = ref([]);
const staffBalances = ref([]);
const searchQuery = ref('');

// Stats
const stats = computed(() => {
  const pending = transactions.value.filter(tx => tx.status === 'PENDING');
  const paidThisMonth = transactions.value.filter(tx => {
    if(tx.status !== 'COMPLETED') return false;
    if(tx.type !== 'WITHDRAW' && tx.type !== 'PAYMENT') return false;
    const txDate = new Date(tx.processedAt || tx.createdAt);
    const now = new Date();
    return txDate.getMonth() === now.getMonth() && txDate.getFullYear() === now.getFullYear();
  });

  return {
    pendingCount: pending.length,
    pendingAmount: pending.reduce((sum, tx) => sum + tx.amount, 0),
    paidAmount: paidThisMonth.reduce((sum, tx) => sum + tx.amount, 0)
  };
});

const applySearchTx = (txs) => {
  if (!searchQuery.value) return txs;
  const q = searchQuery.value.toLowerCase();
  return txs.filter(tx => 
    tx.user?.fullName?.toLowerCase().includes(q) || 
    String(tx.id).includes(q) || 
    (tx.note && tx.note.toLowerCase().includes(q)) ||
    (tx.accountNumber && tx.accountNumber.includes(q))
  );
};

const pendingRequests = computed(() => applySearchTx(transactions.value.filter(tx => tx.status === 'PENDING')));
const completedTransactions = computed(() => applySearchTx(transactions.value.filter(tx => tx.status !== 'PENDING')));

const filteredStaffBalances = computed(() => {
  if (!searchQuery.value) return staffBalances.value;
  const q = searchQuery.value.toLowerCase();
  return staffBalances.value.filter(s => 
    s.fullName?.toLowerCase().includes(q) || 
    s.email?.toLowerCase().includes(q)
  );
});

const loadData = async () => {
  loading.value = true;
  try {
    const resTx = await api.get('/payroll/admin/all');
    if (resTx.data?.success) transactions.value = resTx.data.data;

    const resUsers = await api.get('/users/admin/staff');
    if (resUsers.data?.success) {
       staffBalances.value = resUsers.data.data;
    }
  } catch (err) {
    console.error(err);
    alert('Lỗi khi tải dữ liệu lương');
  } finally {
    loading.value = false;
  }
};

onMounted(loadData);

// --- Approve Logic ---
const approveWithdrawal = async (id) => {
  if (!confirm("Xác nhận bạn đã chuyển khoản số tiền này thành công?")) return;
  try {
    const res = await api.post(`/payroll/admin/${id}/approve`);
    if (res.data.success) {
      alert('Đã duyệt thành công!');
      loadData();
    }
  } catch (err) {
     alert(err.response?.data?.message || 'Có lỗi xảy ra');
  }
};

// --- Reject Logic ---
const showRejectModal = ref(false);
const rejectData = ref(null);
const rejectReason = ref('');
const submitting = ref(false);

const openRejectModal = (req) => {
  rejectData.value = req;
  rejectReason.value = '';
  showRejectModal.value = true;
};

const submitReject = async () => {
  if (!rejectReason.value) return;
  submitting.value = true;
  try {
    const res = await api.post(`/payroll/admin/${rejectData.value.id}/reject`, { reason: rejectReason.value });
    if (res.data.success) {
      alert('Đã từ chối và hoàn tiền vào ví!');
      showRejectModal.value = false;
      loadData();
    }
  } catch (err) {
     alert(err.response?.data?.message || 'Có lỗi xảy ra');
  } finally {
     submitting.value = false;
  }
};

// --- Manual Adjustment Logic ---
const showManualModal = ref(false);
const manualError = ref('');
const displayAmount = ref('');
const manualForm = reactive({
  userId: '',
  type: 'PAYMENT',
  amount: null,
  note: ''
});

const handleAmountInput = (e) => {
  let rawValue = e.target.value.replace(/\D/g, '');
  manualForm.amount = rawValue ? parseInt(rawValue, 10) : null;
  displayAmount.value = manualForm.amount ? new Intl.NumberFormat('vi-VN').format(manualForm.amount) : '';
  e.target.value = displayAmount.value;
};

const isWarningDeduction = computed(() => {
  if (!manualForm.userId || !manualForm.amount || manualForm.type === 'BONUS') return false;
  const staff = staffBalances.value.find(s => s.id === manualForm.userId);
  return staff && manualForm.amount > staff.salaryBalance;
});

const prefillManualPayment = (staff) => {
  manualForm.userId = staff.id;
  manualForm.type = 'PAYMENT';
  manualForm.amount = null; // Let them type
  displayAmount.value = '';
  manualForm.note = '';
  showManualModal.value = true;
  activeTab.value = 'pending'; // Switch back away from balances
};

const submitManual = async () => {
  manualError.value = '';
  submitting.value = true;
  try {
    const res = await api.post('/payroll/admin/manual', manualForm);
    if (res.data.success) {
      alert('Lập phiếu giao dịch thành công!');
      showManualModal.value = false;
      manualForm.amount = null;
      displayAmount.value = '';
      manualForm.note = '';
      loadData();
    }
  } catch (err) {
     manualError.value = err.response?.data?.message || 'Có lỗi xảy ra';
  } finally {
     submitting.value = false;
  }
};

// --- Utils ---
const formatPrice = (price) => {
  if (!price) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
};

const formatDateTime = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleString('vi-VN', { hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit', year: 'numeric' });
};

// Colors from admin view (admin sees everything reversed relative to company vs staff)
const getAmountPrefixAdmin = (type) => {
  // Đối với kế toán: SHIFT_SALARY làm nợ tăng (-), WITHDRAW làm nợ giảm (+) -> Tùy logic.
  // Ở đây hiển thị theo flow dòng tiền (Tiền lương là tiền tăng vào túi nv, rút là trừ ví nv)
  if (type === 'SHIFT_SALARY' || type === 'BONUS') return '+';
  if (type === 'WITHDRAW' || type === 'PAYMENT' || type === 'DEDUCTION') return '-';
  return '';
};

const getAmountColorAdmin = (type) => {
  if (type === 'SHIFT_SALARY' || type === 'BONUS') return 'text-green-500';
  if (type === 'WITHDRAW' || type === 'PAYMENT' || type === 'DEDUCTION') return 'text-red-500';
  return 'text-white';
};

</script>
