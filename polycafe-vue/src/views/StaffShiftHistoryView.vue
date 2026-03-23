<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-6xl mx-auto">
      
      <!-- Header Section -->
      <div class="flex flex-col md:flex-row md:items-center justify-between gap-6 mb-8">
        <div>
          <h1 class="text-3xl font-black text-white flex items-center gap-3">
            <i class="fa-solid fa-clock-rotate-left text-[#ff8c00]"></i> Lịch sử làm việc & Lương
          </h1>
          <p class="text-gray-500 text-sm mt-1">Theo dõi các ca trực, thống kê lương cá nhân và yêu cầu rút tiền.</p>
        </div>
      </div>

      <!-- Tabs -->
      <div class="flex gap-2 sm:gap-6 border-b border-gray-800 mb-8 overflow-x-auto custom-scrollbar">
        <button @click="activeTab = 'shifts'" 
                :class="activeTab === 'shifts' ? 'text-[#ff8c00] border-[#ff8c00] bg-[#ff8c00]/5' : 'text-gray-500 border-transparent hover:text-gray-300'" 
                class="pb-3 px-4 border-b-2 font-black uppercase text-sm sm:text-base whitespace-nowrap transition-colors rounded-t-lg">
          <i class="fa-solid fa-calendar-check mr-2"></i> Ca Làm Việc
        </button>
        <button @click="activeTab = 'payroll'" 
                :class="activeTab === 'payroll' ? 'text-green-500 border-green-500 bg-green-500/5' : 'text-gray-500 border-transparent hover:text-gray-300'" 
                class="pb-3 px-4 border-b-2 font-black uppercase text-sm sm:text-base whitespace-nowrap transition-colors rounded-t-lg">
          <i class="fa-solid fa-wallet mr-2"></i> Ví Lương & Rút Tiền
        </button>
      </div>

      <!-- ========================================== -->
      <!-- TAB 1: CA LÀM VIỆC                           -->
      <!-- ========================================== -->
      <div v-show="activeTab === 'shifts'" class="animate-fadeIn">
        <!-- Quick Stats Cards -->
        <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 lg:gap-6 mb-8">
          <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-5 sm:p-6 flex items-center gap-4">
            <div class="w-12 h-12 rounded-2xl bg-blue-500/10 text-blue-500 flex items-center justify-center text-xl shrink-0"><i class="fa-solid fa-stopwatch"></i></div>
            <div>
              <p class="text-gray-500 text-[10px] sm:text-xs font-black uppercase tracking-wider mb-1">Tổng Giờ Làm</p>
              <div class="text-xl sm:text-2xl font-black text-white">{{ totalHoursWorked }}<span class="text-sm font-normal text-gray-500 ml-1">giờ</span></div>
            </div>
          </div>
          <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-5 sm:p-6 flex items-center gap-4">
            <div class="w-12 h-12 rounded-2xl bg-red-500/10 text-red-500 flex items-center justify-center text-xl shrink-0"><i class="fa-solid fa-triangle-exclamation"></i></div>
            <div>
              <p class="text-gray-500 text-[10px] sm:text-xs font-black uppercase tracking-wider mb-1">Tiền Phạt / Trừ</p>
              <div class="text-xl sm:text-2xl font-black text-red-500">{{ formatPrice(totalPenalty) }}</div>
            </div>
          </div>
          <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-5 sm:p-6 flex items-center gap-4">
            <div class="w-12 h-12 rounded-2xl bg-green-500/10 text-green-500 flex items-center justify-center text-xl shrink-0"><i class="fa-solid fa-sack-dollar"></i></div>
            <div>
              <p class="text-gray-500 text-[10px] sm:text-xs font-black uppercase tracking-wider mb-1">Tổng Lương Thực Nhận</p>
              <div class="text-xl sm:text-2xl font-black text-green-500">{{ formatPrice(totalSalary) }}</div>
            </div>
          </div>
        </div>

        <!-- Empty State -->
        <div v-if="!loading && shifts.length === 0" class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-16 flex flex-col items-center text-center">
          <i class="fa-solid fa-clipboard-check text-4xl text-gray-600 mb-6"></i>
          <h3 class="text-xl font-bold text-white mb-2">Chưa có dữ liệu làm việc</h3>
          <p class="text-gray-500 max-w-sm">Bắt đầu mở ca ở quầy POS để ghi nhận thời gian làm việc nhé!</p>
        </div>

        <!-- Table -->
        <div v-else class="bg-[#1a1a1a] border border-gray-800 rounded-3xl overflow-hidden shadow-2xl">
          <div class="overflow-x-auto">
            <table class="w-full text-left border-collapse min-w-[800px]">
              <thead>
                <tr class="bg-black/40 border-b border-gray-800 text-[10px] sm:text-xs uppercase tracking-wider text-gray-500">
                  <th class="p-4 sm:p-5 font-bold">Mã Ca / Thời Gian</th>
                  <th class="p-4 sm:p-5 font-bold text-right">Thu / Chênh Lệch</th>
                  <th class="p-4 sm:p-5 font-bold text-right">Tiền Phạt</th>
                  <th class="p-4 sm:p-5 font-bold text-center">Giờ Làm</th>
                  <th class="p-4 sm:p-5 font-bold text-right">Lương Thực Nhận</th>
                  <th class="p-4 sm:p-5 font-bold text-center">Trạng Thái</th>
                </tr>
              </thead>
              <tbody class="text-xs sm:text-sm divide-y divide-gray-800/50">
                <tr v-for="shift in shifts" :key="shift.id" class="hover:bg-white/5 transition-colors">
                  <td class="p-4 sm:p-5">
                    <div class="text-white font-medium mb-1">Mã ca: <span class="text-gray-400 font-mono">#{{ shift.id }}</span></div>
                    <div class="text-[10px] sm:text-xs text-gray-500 flex flex-col sm:flex-row gap-1 sm:gap-3">
                      <span><i class="fa-solid fa-play text-[#ff8c00] mr-1"></i>{{ formatDateTime(shift.startTime) }}</span>
                      <span v-if="shift.endTime"><i class="fa-solid fa-stop text-red-400 mr-1"></i>{{ formatDateTime(shift.endTime) }}</span>
                    </div>
                  </td>
                  <td class="p-4 sm:p-5 text-right">
                    <div class="text-white font-medium">{{ formatPrice(shift.totalRevenue || 0) }}</div>
                    <div v-if="shift.finalBalance !== null" class="text-[10px] sm:text-xs mt-1">
                      <span :class="{'text-red-500': calcDiff(shift) < 0, 'text-green-500': calcDiff(shift) > 0, 'text-gray-500': calcDiff(shift) === 0}">
                        {{ calcDiff(shift) > 0 ? '+' : '' }}{{ formatPrice(calcDiff(shift)) }}
                      </span>
                    </div>
                    <div v-else class="text-xs text-gray-600 italic mt-1">--</div>
                  </td>
                  <td class="p-4 sm:p-5 text-right">
                    <div v-if="shift.penaltyAmount">
                      <span class="text-red-500 font-black">-{{ formatPrice(shift.penaltyAmount) }}</span>
                      <div class="text-[9px] sm:text-[10px] text-red-500 mt-1 max-w-[150px] ml-auto truncate" :title="shift.penaltyReason">{{ shift.penaltyReason }}</div>
                    </div>
                    <span v-else class="text-gray-600 italic">--</span>
                  </td>
                  <td class="p-4 sm:p-5 text-center">
                    <span v-if="shift.hoursWorked !== null" class="font-bold text-blue-400 border border-blue-400/20 bg-blue-400/10 px-2 py-1 rounded">{{ shift.hoursWorked }}h</span>
                    <span v-else class="text-gray-600 italic">--</span>
                  </td>
                  <td class="p-4 sm:p-5 text-right">
                    <div v-if="shift.calculatedSalary !== null" class="text-sm sm:text-lg font-black text-green-500">{{ formatPrice(shift.calculatedSalary) }}</div>
                    <span v-else class="text-gray-600 italic">--</span>
                  </td>
                  <td class="p-4 sm:p-5 text-center">
                    <span v-if="shift.status === 'OPENING'" class="inline-flex items-center gap-1.5 px-2 py-1 rounded-md bg-orange-500/10 text-orange-500 text-[9px] sm:text-[10px] font-bold border border-orange-500/20 whitespace-nowrap"><span class="w-1.5 h-1.5 rounded-full bg-orange-500 animate-pulse"></span> ĐANG TRỰC</span>
                    <span v-else class="inline-flex items-center gap-1.5 px-2 py-1 rounded-md bg-gray-500/10 text-gray-400 text-[9px] sm:text-[10px] font-bold border border-gray-500/20"><i class="fa-solid fa-check"></i> ĐÃ ĐÓNG</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- ========================================== -->
      <!-- TAB 2: VÍ LƯƠNG & GIAO DỊCH                -->
      <!-- ========================================== -->
      <div v-show="activeTab === 'payroll'" class="animate-fadeIn">
        <div class="grid grid-cols-1 md:grid-cols-12 gap-6 mb-8">
          
          <!-- Balance Card -->
          <div class="md:col-span-5 bg-gradient-to-br from-[#1a1a1a] to-green-900/10 border border-green-500/20 rounded-3xl p-8 relative overflow-hidden shadow-2xl flex flex-col justify-between">
            <div class="absolute -right-4 -top-4 w-32 h-32 bg-green-500/10 rounded-full blur-3xl"></div>
            <div>
              <div class="text-green-500 font-bold uppercase tracking-widest text-xs mb-2 flex items-center gap-2">
                <i class="fa-solid fa-wallet"></i> Ví Lương Khả Dụng
              </div>
              <div class="text-5xl font-black text-white mb-2">{{ formatPrice(salaryBalance) }}</div>
              <p class="text-gray-400 text-xs">Phần lương chưa rút sẽ được tích lũy tại đây</p>
            </div>
            <button @click="openWithdrawModal" class="mt-8 w-full bg-green-500 text-white py-4 rounded-2xl font-black uppercase tracking-wider hover:bg-green-600 hover:scale-[1.02] transition-all shadow-lg shadow-green-500/20 flex items-center justify-center gap-2">
               <i class="fa-solid fa-money-bill-transfer"></i> Tạo Lệnh Rút Tiền
            </button>
          </div>

          <!-- Bank Account & Transaction Stats -->
          <div class="md:col-span-7 flex flex-col gap-6">
            <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl p-6 shadow-xl flex-1 flex flex-col">
               <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-4 border-b border-gray-800 pb-3 flex items-center justify-between">
                  <span><i class="fa-solid fa-building-columns mr-2"></i>Tài khoản nhận lương mặc định</span>
                  <router-link to="/profile" class="text-[#ff8c00] hover:text-[#e67e22] text-[10px]"><i class="fa-solid fa-pen"></i> Chỉnh sửa</router-link>
               </div>
               
               <div class="flex-1 flex flex-col justify-center">
                  <div v-if="userProfile?.bankName || userProfile?.accountNumber" class="bg-black/30 border border-gray-800/80 rounded-2xl p-5 relative overflow-hidden">
                     <div class="absolute right-0 top-0 text-gray-800/20 text-8xl -mt-4 -mr-4 pointer-events-none"><i class="fa-solid fa-building-columns"></i></div>
                     <div class="relative z-10">
                        <div class="text-xs text-gray-400 font-bold uppercase tracking-widest mb-1">{{ userProfile.bankName }}</div>
                        <div class="text-2xl font-mono text-white tracking-widest font-black mb-2">{{ userProfile.accountNumber }}</div>
                        <div class="text-sm text-gray-400 font-bold uppercase">{{ userProfile.accountName }}</div>
                     </div>
                  </div>
                  <div v-else class="bg-red-500/5 border border-red-500/20 rounded-2xl p-5 text-center flex flex-col items-center justify-center h-full">
                     <i class="fa-solid fa-triangle-exclamation text-red-500 text-3xl mb-3"></i>
                     <div class="text-red-400 font-bold mb-1">Thiếu thông tin nhận lương</div>
                     <div class="text-gray-500 text-[10px] sm:text-xs mb-3">Vui lòng cập nhật tài khoản để quản lý có thể thanh toán.</div>
                     <router-link to="/profile" class="bg-[#ff8c00] text-white px-4 py-2 rounded-xl text-xs font-bold transition-all hover:bg-[#e67e22]">Cập nhật ngay</router-link>
                  </div>
               </div>
            </div>

            <!-- Stats -->
            <div class="grid grid-cols-2 gap-6 bg-[#1a1a1a] border border-gray-800 rounded-3xl p-6 shadow-xl relative overflow-hidden">
            <div class="flex flex-col justify-center">
               <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-2">Đang Chờ Duyệt</div>
               <div class="text-3xl font-black text-yellow-500 mb-1">{{ formatPrice(totalPending) }}</div>
               <div class="text-xs text-gray-600">Lệnh rút chưa được xử lý</div>
            </div>
            <div class="flex flex-col justify-center">
               <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-2">Đã Rút Thành Công</div>
               <div class="text-3xl font-black text-blue-500 mb-1">{{ formatPrice(totalWithdrawn) }}</div>
               <div class="text-xs text-gray-600">Toàn bộ thời gian</div>
            </div>
          </div>

          </div>
        </div>

        <!-- Transaction Table -->
        <h2 class="text-xl font-black text-white mb-4">Lịch Sử Giao Dịch</h2>
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl overflow-hidden shadow-2xl">
          <div class="overflow-x-auto">
            <table class="w-full text-left border-collapse min-w-[700px]">
              <thead>
                <tr class="bg-black/40 border-b border-gray-800 text-[10px] sm:text-xs uppercase tracking-wider text-gray-500">
                  <th class="p-4 sm:p-5 font-bold">Mã / Thời gian</th>
                  <th class="p-4 sm:p-5 font-bold">Loại Giao Dịch</th>
                  <th class="p-4 sm:p-5 font-bold">Số Tiền</th>
                  <th class="p-4 sm:p-5 font-bold">Trạng Thái</th>
                  <th class="p-4 sm:p-5 font-bold">Thông tin & Ghi chú</th>
                </tr>
              </thead>
              <tbody class="text-xs sm:text-sm divide-y divide-gray-800/50">
                <tr v-if="transactions.length === 0">
                  <td colspan="5" class="p-10 text-center text-gray-500 italic">Chưa có giao dịch nào phát sinh.</td>
                </tr>
                <tr v-for="tx in transactions" :key="tx.id" class="hover:bg-white/5 transition-colors">
                  <td class="p-4 sm:p-5">
                    <div class="text-gray-400 font-mono text-xs mb-1">#TX-{{ String(tx.id).padStart(5, '0') }}</div>
                    <div class="text-gray-500 text-[10px]">{{ formatDateTime(tx.createdAt) }}</div>
                  </td>
                  <td class="p-4 sm:p-5">
                    <span v-if="tx.type === 'SHIFT_SALARY'" class="text-green-500 font-bold"><i class="fa-solid fa-briefcase mr-1"></i> Lương ca làm</span>
                    <span v-else-if="tx.type === 'WITHDRAW'" class="text-yellow-500 font-bold"><i class="fa-solid fa-money-bill-transfer mr-1"></i> Rút tiền</span>
                    <span v-else-if="tx.type === 'PAYMENT'" class="text-blue-500 font-bold"><i class="fa-solid fa-hand-holding-dollar mr-1"></i> Thanh toán lương</span>
                    <span v-else-if="tx.type === 'DEDUCTION'" class="text-red-500 font-bold"><i class="fa-solid fa-file-invoice-dollar mr-1"></i> Trừ lương/Phạt</span>
                    <span v-else-if="tx.type === 'BONUS'" class="text-purple-500 font-bold"><i class="fa-solid fa-gift mr-1"></i> Thưởng</span>
                    <span v-else>{{ tx.type }}</span>
                  </td>
                  <td class="p-4 sm:p-5 font-black" :class="getAmountColor(tx.type)">
                    {{ getAmountPrefix(tx.type) }}{{ formatPrice(tx.amount) }}
                  </td>
                  <td class="p-4 sm:p-5">
                    <span v-if="tx.status === 'COMPLETED'" class="inline-flex px-2 py-1 bg-green-500/10 border border-green-500/20 text-green-500 rounded text-[10px] font-bold"><i class="fa-solid fa-check mr-1"></i> THÀNH CÔNG</span>
                    <span v-else-if="tx.status === 'PENDING'" class="inline-flex px-2 py-1 bg-yellow-500/10 border border-yellow-500/20 text-yellow-500 rounded text-[10px] font-bold animate-pulse"><i class="fa-solid fa-clock mr-1"></i> CHỜ DUYỆT</span>
                    <span v-else-if="tx.status === 'REJECTED'" class="inline-flex px-2 py-1 bg-red-500/10 border border-red-500/20 text-red-500 rounded text-[10px] font-bold"><i class="fa-solid fa-xmark mr-1"></i> TỪ CHỐI</span>
                  </td>
                  <td class="p-4 sm:p-5 text-gray-400 text-[10px] max-w-[200px]">
                    <div v-if="tx.type === 'WITHDRAW'" class="mb-1 text-white">
                       STK: {{ tx.accountNumber }} - {{ tx.bankName }} ({{ tx.accountName }})
                    </div>
                    <div class="line-clamp-2" :title="tx.note">{{ tx.note }}</div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

    <!-- =============== LỆNH RÚT MODAL =============== -->
    <div v-if="showWithdrawModal" class="fixed inset-0 z-[100] bg-black/90 backdrop-blur-sm flex items-center justify-center p-4">
      <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl w-full max-w-lg shadow-2xl animate-scaleIn flex flex-col max-h-[90vh]">
         <div class="p-6 sm:p-8 border-b border-gray-800 flex justify-between items-center shrink-0">
            <h3 class="text-xl sm:text-2xl outline-none font-black text-white uppercase"><i class="fa-solid fa-money-bill-transfer text-green-500 mr-2"></i> Rút Lương</h3>
            <button @click="showWithdrawModal = false" class="text-gray-500 hover:text-white transition-colors"><i class="fa-solid fa-xmark text-xl"></i></button>
         </div>
         
         <div class="p-6 sm:p-8 overflow-y-auto custom-scrollbar">
            <!-- Balance Check -->
            <div class="bg-green-500/10 border border-green-500/20 rounded-2xl p-4 text-center mb-6">
               <div class="text-green-500 text-[10px] sm:text-xs uppercase font-bold mb-1">Số dư khả dụng</div>
               <div class="text-2xl sm:text-3xl font-black text-green-500">{{ formatPrice(salaryBalance) }}</div>
            </div>

            <!-- Form -->
            <form @submit.prevent="submitWithdraw" class="space-y-4">
               <div>
                  <label class="block text-gray-400 text-[10px] font-bold uppercase mb-1">Số tiền muốn rút *</label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none text-green-500 font-bold">₫</div>
                    <input :value="displayAmount" @input="handleAmountInput" type="text" required
                           class="w-full bg-[#111] border border-gray-800 rounded-xl pl-8 pr-4 py-3 text-white font-bold focus:border-green-500 outline-none transition-colors" placeholder="Ví dụ: 50.000">
                  </div>
                  <p v-if="withdrawForm.amount > salaryBalance" class="text-red-500 text-[10px] mt-1">Số tiền rút không được vượt quá số dư.</p>
               </div>
               
               <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                     <label class="block text-gray-400 text-[10px] font-bold uppercase mb-1">Tên Ngân hàng *</label>
                     <input v-model="withdrawForm.bankName" type="text" required class="w-full bg-[#111] border border-gray-800 rounded-xl px-4 py-3 text-white focus:border-green-500 outline-none transition-colors" placeholder="VD: MB Bank">
                  </div>
                  <div>
                     <label class="block text-gray-400 text-[10px] font-bold uppercase mb-1">Số tài khoản *</label>
                     <input v-model="withdrawForm.accountNumber" type="text" required class="w-full bg-[#111] border border-gray-800 rounded-xl px-4 py-3 text-white focus:border-green-500 outline-none transition-colors" placeholder="0123456789">
                  </div>
               </div>

               <div>
                  <label class="block text-gray-400 text-[10px] font-bold uppercase mb-1">Tên chủ tài khoản *</label>
                  <input v-model="withdrawForm.accountName" type="text" required class="w-full bg-[#111] border border-gray-800 rounded-xl px-4 py-3 text-white focus:border-green-500 outline-none transition-colors uppercase" placeholder="NGUYEN VAN A">
               </div>

               <div>
                  <label class="block text-gray-400 text-[10px] font-bold uppercase mb-1">Ghi chú thêm</label>
                  <textarea v-model="withdrawForm.note" class="w-full bg-[#111] border border-gray-800 rounded-xl px-4 py-3 text-white focus:border-green-500 outline-none resize-none h-20 transition-colors" placeholder="Ví dụ: Ứng lương trước, Hoặc rút một phần..."></textarea>
               </div>

               <div v-if="submitError" class="bg-red-500/10 border border-red-500/20 text-red-500 text-xs p-3 rounded-lg">{{ submitError }}</div>

               <div class="pt-4 flex gap-4">
                  <button type="button" @click="showWithdrawModal = false" class="flex-1 py-3 rounded-xl font-bold uppercase text-gray-400 bg-[#222] hover:bg-gray-800 transition-colors">Hủy</button>
                  <button type="submit" :disabled="submitting || withdrawForm.amount > salaryBalance || !withdrawForm.amount" 
                          class="flex-[2] py-3 rounded-xl font-bold uppercase bg-green-500 text-white hover:bg-green-600 transition-colors disabled:opacity-50 flex justify-center items-center gap-2 shadow-lg shadow-green-500/20">
                     <i v-if="submitting" class="fa-solid fa-circle-notch fa-spin"></i>
                     Xác nhận rút
                  </button>
               </div>
            </form>
         </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed, reactive } from 'vue';
import api from '../services/api';
import { useAuthStore } from '../stores/auth';

const authStore = useAuthStore();

const activeTab = ref('shifts'); // 'shifts' | 'payroll'
const shifts = ref([]);
const transactions = ref([]);
const salaryBalance = ref(0);
const userProfile = ref(null);

// Withdraw form state
const showWithdrawModal = ref(false);
const submitting = ref(false);
const submitError = ref('');
const displayAmount = ref('');
const withdrawForm = reactive({
  amount: null,
  bankName: '',
  accountNumber: '',
  accountName: '',
  note: ''
});

const handleAmountInput = (e) => {
  let rawValue = e.target.value.replace(/\D/g, '');
  withdrawForm.amount = rawValue ? parseInt(rawValue, 10) : null;
  displayAmount.value = withdrawForm.amount ? new Intl.NumberFormat('vi-VN').format(withdrawForm.amount) : '';
  e.target.value = displayAmount.value;
};

const loadInitialData = async () => {
  loading.value = true;
  try {
    // Tải thông tin shifts
    const resShifts = await api.get('/shifts/my-shifts');
    if (resShifts.data.success) {
      shifts.value = resShifts.data.data;
    }
    
    // Tải lại user auth để update lại ví nếu có
    await authStore.fetchUser();
    salaryBalance.value = authStore.user?.salaryBalance || 0;

    // Tải profile chi tiết để lấy tt ngân hàng
    try {
      const resProf = await api.get('/user/profile');
      if (resProf.data.success) {
        userProfile.value = resProf.data.data;
      }
    } catch (e) { console.error(e); }

    // Tải lịch sử giao dịch
    const resTx = await api.get('/payroll/withdraw/my');
    if (resTx.data.success) {
      transactions.value = resTx.data.data;
    }
  } catch (err) {
    console.error("Lỗi khi tải dữ liệu:", err);
  } finally {
    loading.value = false;
  }
};

onMounted(loadInitialData);

// --- Withdraw Logic ---
const openWithdrawModal = () => {
  submitError.value = '';
  withdrawForm.amount = null;
  displayAmount.value = '';
  withdrawForm.bankName = userProfile.value?.bankName || '';
  withdrawForm.accountNumber = userProfile.value?.accountNumber || '';
  withdrawForm.accountName = userProfile.value?.accountName || '';
  withdrawForm.note = '';
  showWithdrawModal.value = true;
};

const submitWithdraw = async () => {
  submitError.value = '';
  if (withdrawForm.amount > salaryBalance.value || withdrawForm.amount <= 0) {
    submitError.value = 'Số tiền rút không hợp lệ!';
    return;
  }
  
  submitting.value = true;
  try {
    const res = await api.post('/payroll/withdraw', withdrawForm);
    if (res.data.success) {
      alert('Gửi lệnh rút tiền thành công. Vui lòng chờ quản trị viên duyệt!');
      showWithdrawModal.value = false;
      // Trừ trực tiếp UI tạm thời rồi reload
      salaryBalance.value -= withdrawForm.amount;
      await loadInitialData();
    }
  } catch (err) {
    submitError.value = err.response?.data?.message || 'Có lỗi xảy ra khi tạo lệnh rút.';
  } finally {
    submitting.value = false;
  }
};

// --- Helpers ---
const calcDiff = (shift) => {
  if (shift.finalBalance === null) return 0;
  const expected = (shift.initialBalance || 0) + (shift.totalRevenue || 0);
  return shift.finalBalance - expected;
};

const formatPrice = (price) => {
  if (!price) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
};

const formatDateTime = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleString('vi-VN', { 
    hour: '2-digit', minute: '2-digit', 
    day: '2-digit', month: '2-digit', year: 'numeric' 
  });
};

const getAmountPrefix = (type) => {
  if (type === 'SHIFT_SALARY' || type === 'BONUS') return '+';
  if (type === 'WITHDRAW' || type === 'PAYMENT' || type === 'DEDUCTION') return '-';
  return '';
};

const getAmountColor = (type) => {
  if (type === 'SHIFT_SALARY' || type === 'BONUS') return 'text-green-500';
  if (type === 'WITHDRAW' || type === 'PAYMENT' || type === 'DEDUCTION') return 'text-red-500';
  return 'text-white';
};

// --- Computeds Shifts ---
const totalHoursWorked = computed(() => {
  return shifts.value.reduce((acc, shift) => acc + (shift.hoursWorked || 0), 0);
});
const totalPenalty = computed(() => {
  return shifts.value.reduce((acc, shift) => acc + (shift.penaltyAmount || 0), 0);
});
const totalSalary = computed(() => {
  return shifts.value.reduce((acc, shift) => acc + (shift.calculatedSalary || 0), 0);
});

// --- Computeds Payroll ---
const totalPending = computed(() => {
  return transactions.value.filter(tx => tx.type === 'WITHDRAW' && tx.status === 'PENDING').reduce((s, tx) => s + tx.amount, 0);
});
const totalWithdrawn = computed(() => {
  return transactions.value.filter(tx => (tx.type === 'WITHDRAW' || tx.type === 'PAYMENT') && tx.status === 'COMPLETED').reduce((s, tx) => s + tx.amount, 0);
});
</script>
