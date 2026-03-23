<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-7xl mx-auto">
      
      <!-- Header Section -->
      <div class="flex flex-col md:flex-row md:items-center justify-between gap-6 mb-10">
        <div>
          <h1 class="text-3xl font-black text-white flex items-center gap-3">
            <i class="fa-solid fa-users-gear text-[#ff8c00]"></i> Quản Lý Người Dùng
          </h1>
          <p class="text-gray-500 text-sm mt-1">Điều hành đội ngũ nhân sự và quản lý cộng đồng thành viên PolyCafe</p>
        </div>
        <div class="flex items-center gap-3">
          <button @click="openAddStaffModal" 
                  class="bg-[#ff8c00] hover:bg-[#ff7b00] text-white px-6 py-3 rounded-2xl font-bold text-sm transition-all shadow-lg shadow-[#ff8c00]/20 flex items-center gap-2">
            <i class="fa-solid fa-user-plus"></i> Thêm Nhân Viên Mới
          </button>
        </div>
      </div>

      <!-- Main Layout: 2 Cards -->
      <div class="grid grid-cols-1 xl:grid-cols-2 gap-8">
        
        <!-- Card 1: Danh sách Nhân Viên (Staff & Admin) -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl overflow-hidden flex flex-col h-[700px]">
          <div class="p-6 border-b border-gray-800 flex items-center justify-between bg-white/5">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl bg-blue-500/10 text-blue-500 flex items-center justify-center">
                <i class="fa-solid fa-user-shield text-xl"></i>
              </div>
              <div>
                <h2 class="text-lg font-bold text-white uppercase tracking-wider">Đội Ngũ Nhân Sự</h2>
                <p class="text-[10px] text-gray-500 uppercase font-black">Admin & Staff Management</p>
              </div>
            </div>
            <span class="bg-blue-500/10 text-blue-500 px-3 py-1 rounded-full text-[10px] font-bold">
              {{ staffList.length }} nhân sự
            </span>
          </div>
          
          <div class="flex-1 overflow-y-auto p-4 space-y-3 custom-scrollbar">
            <!-- Search Staff -->
            <div class="relative mb-4">
              <i class="fa-solid fa-magnifying-glass absolute left-4 top-1/2 -translate-y-1/2 text-gray-600 text-xs"></i>
              <input v-model="staffSearch" type="text" placeholder="Tìm kiếm nhân sự..."
                     class="w-full bg-black/30 border border-gray-800 rounded-xl py-2.5 pl-10 pr-4 text-xs text-white focus:outline-none focus:border-blue-500/40 transition-all">
            </div>

            <!-- Empty State for Staff -->
            <div v-if="filteredStaff.length === 0" class="h-full flex flex-col items-center justify-center text-center opacity-50 py-20">
              <i class="fa-solid fa-user-slash text-4xl mb-4 text-blue-500/50"></i>
              <p class="text-xs uppercase font-black tracking-widest">Không tìm thấy nhân sự</p>
            </div>

            <div v-for="user in filteredStaff" :key="user.id" 
                 class="group bg-black/20 border border-white/5 rounded-2xl p-4 hover:border-blue-500/30 transition-all flex items-center justify-between">
              <div class="flex items-center gap-4">
                <div class="w-12 h-12 rounded-full border-2 border-gray-800 p-0.5 group-hover:border-blue-500/40 transition-all flex-shrink-0">
                  <div class="w-full h-full rounded-full bg-gray-800 flex items-center justify-center text-white font-bold">
                    {{ user.fullName[0] }}
                  </div>
                </div>
                <div class="min-w-0">
                  <div class="flex items-center gap-2">
                    <p class="text-white font-bold text-sm truncate">{{ user.fullName }}</p>
                    <span :class="user.role === 'ADMIN' ? 'bg-red-500/10 text-red-500' : 'bg-blue-500/10 text-blue-500'" 
                          class="text-[9px] px-2 py-0.5 rounded-md font-black uppercase tracking-tighter flex-shrink-0">
                      {{ user.role }}
                    </span>
                    <span v-if="user.hourlyWage" class="text-[9px] px-2 py-0.5 rounded-md bg-green-500/10 text-green-500 font-bold uppercase tracking-tighter flex-shrink-0">
                      {{ formatPrice(user.hourlyWage) }}/h
                    </span>
                  </div>
                  <p class="text-gray-500 text-xs mt-0.5 truncate">{{ user.email }}</p>
                </div>
              </div>
              <!-- Column-based alignment for absolute OCD precision -->
              <div class="flex items-center gap-1 flex-shrink-0">
                <!-- Column 1.5: Set Wage (Fixed width) -->
                <div class="w-10 flex justify-center">
                  <button v-if="user.role !== 'ADMIN'" @click="updateWage(user)" 
                          class="p-2 text-yellow-500 hover:bg-yellow-500/10 rounded-xl transition-all" title="Thiết lập Lương">
                    <i class="fa-solid fa-hand-holding-dollar text-lg"></i>
                  </button>
                </div>
                <!-- Column 2: Toggle Status (Fixed width) -->
                <div class="w-10 flex justify-center">
                  <button @click="toggleUserStatus(user)" 
                          :class="user.isActive ? 'text-green-500 hover:bg-green-500/10' : 'text-gray-600 hover:bg-white/5'"
                          class="p-2 rounded-xl transition-all" title="Bật/Tắt trạng thái">
                    <i class="fa-solid" :class="user.isActive ? 'fa-toggle-on text-xl' : 'fa-toggle-off text-xl'"></i>
                  </button>
                </div>
                <!-- Column 3: Delete Action (Fixed width) -->
                <div class="w-10 flex justify-center">
                  <button v-if="user.role !== 'ADMIN'" @click="confirmDelete(user)" 
                          class="p-2 text-gray-600 hover:text-red-500 hover:bg-red-500/10 rounded-xl transition-all">
                    <i class="fa-solid fa-trash-can"></i>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Card 2: Danh sách Thành Viên (Members/Users) -->
        <div class="bg-[#1a1a1a] border border-gray-800 rounded-3xl overflow-hidden flex flex-col h-[700px]">
          <div class="p-6 border-b border-gray-800 flex items-center justify-between bg-white/5">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl bg-green-500/10 text-green-500 flex items-center justify-center">
                <i class="fa-solid fa-users text-xl"></i>
              </div>
              <div>
                <h2 class="text-lg font-bold text-white uppercase tracking-wider">Cộng Đồng Thành Viên</h2>
                <p class="text-[10px] text-gray-500 uppercase font-black">Customer base</p>
              </div>
            </div>
            <span class="bg-green-500/10 text-green-500 px-3 py-1 rounded-full text-[10px] font-bold">
              {{ memberList.length }} thành viên
            </span>
          </div>

          <div class="flex-1 overflow-y-auto p-4 space-y-3 custom-scrollbar">
            <!-- Search Member -->
            <div class="relative mb-4">
              <i class="fa-solid fa-magnifying-glass absolute left-4 top-1/2 -translate-y-1/2 text-gray-600 text-xs"></i>
              <input v-model="memberSearch" type="text" placeholder="Tìm kiếm thành viên..."
                     class="w-full bg-black/30 border border-gray-800 rounded-xl py-2.5 pl-10 pr-4 text-xs text-white focus:outline-none focus:border-[#ff8c00]/40 transition-all">
            </div>

            <!-- Empty State for Members -->
            <div v-if="filteredMembers.length === 0" class="py-20 flex flex-col items-center justify-center text-center opacity-50">
              <i class="fa-solid fa-users-slash text-4xl mb-4 text-green-500/50"></i>
              <p class="text-xs uppercase font-black tracking-widest">Không tìm thấy thành viên</p>
            </div>

            <div v-for="user in filteredMembers" :key="user.id" 
                 class="group bg-black/20 border border-white/5 rounded-2xl p-4 hover:border-green-500/30 transition-all flex items-center justify-between">
              <div class="flex items-center gap-4 overflow-hidden">
                <div class="w-10 h-10 rounded-full border border-gray-800 p-0.5 flex-shrink-0">
                  <div class="w-full h-full rounded-full bg-gray-900 flex items-center justify-center text-gray-400 font-bold text-xs uppercase">
                    {{ user.fullName[0] }}
                  </div>
                </div>
                <div class="min-w-0">
                  <p class="text-white font-bold text-sm tracking-tight truncate">{{ user.fullName }}</p>
                  <p class="text-gray-600 text-[11px] truncate">{{ user.email }}</p>
                </div>
              </div>
              <div class="flex items-center gap-1 flex-shrink-0">
                <!-- Status Badge -->
                <div :class="user.isActive ? 'text-green-500/60 bg-green-500/5 border-green-500/10' : 'text-red-500/40 bg-red-500/5 border-red-500/10'" 
                     class="text-[8px] px-2 py-1 rounded-lg font-bold uppercase border w-16 text-center mr-2">
                  {{ user.isActive ? 'Member' : 'Banned' }}
                </div>
                <!-- Toggle Button (Fixed width) -->
                <div class="w-10 flex justify-center">
                  <button @click="toggleUserStatus(user)" 
                          class="p-2 text-gray-600 hover:text-[#ff8c00] transition-all"
                          title="Thay đổi trạng thái">
                    <i class="fa-solid fa-shield-halved text-base"></i>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>

      <!-- Add Staff Modal -->
      <div v-if="showAddModal" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm">
        <div class="bg-[#1a1a1a] border border-gray-800 w-full max-w-md rounded-3xl p-8 shadow-2xl animate-scaleIn">
          <div class="flex items-center justify-between mb-8">
            <h3 class="text-xl font-black text-white uppercase tracking-widest italic">Hợp Tác Thành Viên</h3>
            <button @click="showAddModal = false" class="text-gray-500 hover:text-white transition-colors">
              <i class="fa-solid fa-xmark text-xl"></i>
            </button>
          </div>

          <form @submit.prevent="handleAddStaff" class="space-y-6">
            <div class="space-y-2">
              <label class="text-[10px] text-gray-500 uppercase font-black ml-1">Họ và Tên Nhân Viên</label>
              <input v-model="newStaff.fullName" required type="text" 
                     class="w-full bg-black/40 border border-gray-800 rounded-2xl py-4 px-5 text-white focus:outline-none focus:border-[#ff8c00] transition-all"
                     placeholder="Ví dụ: Nguyễn Văn A">
            </div>

            <div class="space-y-2">
              <label class="text-[10px] text-gray-500 uppercase font-black ml-1">Email Công Việc</label>
              <input v-model="newStaff.email" required type="email" 
                     class="w-full bg-black/40 border border-gray-800 rounded-2xl py-4 px-5 text-white focus:outline-none focus:border-[#ff8c00] transition-all"
                     placeholder="nhanvien@polycafe.com">
            </div>

            <div class="space-y-2">
              <label class="text-[10px] text-gray-500 uppercase font-black ml-1">Lương theo giờ (VND/h - Không bắt buộc)</label>
              <input v-model="newStaff.hourlyWage" type="number" 
                     class="w-full bg-black/40 border border-gray-800 rounded-2xl py-4 px-5 text-white focus:outline-none focus:border-[#ff8c00] transition-all"
                     placeholder="Ví dụ: 25000">
            </div>

            <div class="bg-blue-500/5 border border-blue-500/10 rounded-2xl p-4">
              <p class="text-[11px] text-blue-400 leading-relaxed italic">
                <i class="fa-solid fa-info-circle mr-1"></i> Mật khẩu mặc định là <strong class="text-white">123456@</strong>. 
                Nhân viên có thể đổi mật khẩu sau khi đăng nhập lần đầu.
              </p>
            </div>

            <button type="submit" 
                    :disabled="submitting"
                    class="w-full bg-[#ff8c00] hover:bg-[#ff7b00] text-white py-4 rounded-2xl font-bold transition-all shadow-lg shadow-[#ff8c00]/20 flex items-center justify-center gap-3">
              <i v-if="submitting" class="fa-solid fa-circle-notch fa-spin"></i>
              <span v-else>Xác Nhận Thêm Mới</span>
            </button>
          </form>
        </div>
      </div>

    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';

const staffList = ref([]);
const memberList = ref([]);
const showAddModal = ref(false);
const submitting = ref(false);
const staffSearch = ref('');
const memberSearch = ref('');

const newStaff = ref({
  fullName: '',
  email: '',
  hourlyWage: null
});

const loadUsers = async () => {
  try {
    // Tải Staff
    const staffRes = await api.get('/users/admin/staff');
    if (staffRes.data.success) {
      staffList.value = staffRes.data.data;
    } else {
      console.error("Lỗi Staff:", staffRes.data.message);
    }

    // Tải Member
    const memberRes = await api.get('/users/admin/members');
    if (memberRes.data.success) {
      memberList.value = memberRes.data.data;
    } else {
      console.error("Lỗi Member:", memberRes.data.message);
    }
  } catch (err) {
    console.error("Lỗi tải người dùng:", err);
    const status = err.response?.status;
    const msg = err.response?.data?.message || err.message;
    alert(`Lỗi kết nối API (${status}): ${msg}`);
  }
};

const openAddStaffModal = () => {
  newStaff.value = { fullName: '', email: '', hourlyWage: null };
  showAddModal.value = true;
};

const handleAddStaff = async () => {
  submitting.value = true;
  try {
    const res = await api.post('/users/admin/staff', newStaff.value);
    if (res.data.success) {
      alert(res.data.message);
      showAddModal.value = false;
      loadUsers();
    }
  } catch (err) {
    alert(err.response?.data?.message || "Lỗi khi thêm nhân viên");
  } finally {
    submitting.value = false;
  }
};

const toggleUserStatus = async (user) => {
  try {
    const res = await api.patch(`/users/admin/${user.id}/status`, { isActive: !user.isActive });
    if (res.data.success) {
      user.isActive = !user.isActive;
    }
  } catch (err) {
    alert("Lỗi cập nhật trạng thái");
  }
};

const confirmDelete = async (user) => {
  if (!confirm(`Đại ca có chắc chắn muốn XÓA nhân viên "${user.fullName}" không?`)) return;
  try {
    const res = await api.delete(`/users/admin/${user.id}`);
    if (res.data.success) {
      loadUsers();
    }
  } catch (err) {
    alert("Lỗi khi xóa người dùng");
  }
};

const updateWage = async (user) => {
  const newWageStr = prompt(`Cập nhật lương theo giờ (VND) cho nhân viên ${user.fullName}:`, user.hourlyWage || '');
  if (newWageStr === null) return; // Cancel
  
  const newWage = parseFloat(newWageStr);
  if (isNaN(newWage) || newWage < 0) {
    if (newWageStr !== '') return alert("Vui lòng nhập số hợp lệ lớn hơn 0!");
  }

  try {
    const res = await api.patch(`/users/admin/${user.id}/wage`, { hourlyWage: isNaN(newWage) ? null : newWage });
    if (res.data.success) {
      user.hourlyWage = res.data.data.hourlyWage;
      alert("Đã cập nhật lương thành công!");
    }
  } catch (err) {
    alert("Lỗi khi cập nhật lương");
  }
};

const formatPrice = (p) => {
  if (!p) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p);
};

const filteredStaff = computed(() => {
  if (!staffSearch.value) return staffList.value;
  const q = staffSearch.value.toLowerCase();
  return staffList.value.filter(s => 
    s.fullName.toLowerCase().includes(q) || 
    s.email.toLowerCase().includes(q)
  );
});

const filteredMembers = computed(() => {
  if (!memberSearch.value) return memberList.value;
  const q = memberSearch.value.toLowerCase();
  return memberList.value.filter(m => 
    m.fullName.toLowerCase().includes(q) || 
    m.email.toLowerCase().includes(q)
  );
});

onMounted(loadUsers);
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #333; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #444; }

@keyframes scaleIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}
.animate-scaleIn { animation: scaleIn 0.3s ease-out; }
</style>
