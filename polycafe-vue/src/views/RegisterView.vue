<template>
  <main class="min-h-[80vh] flex items-center justify-center bg-[#111111] py-12 px-4 sm:px-6 lg:px-8 relative overflow-hidden">
    
    <!-- Background Decorators -->
    <div class="absolute top-0 left-0 w-full h-full z-0 pointer-events-none">
        <div class="absolute -top-[20%] -right-[10%] w-[50%] h-[50%] rounded-full bg-[#ff8c00] opacity-5 filter blur-[150px]"></div>
        <div class="absolute bottom-[10%] -left-[10%] w-[40%] h-[60%] rounded-full bg-[#ff8c00] opacity-5 filter blur-[120px]"></div>
    </div>

    <!-- Main Card -->
    <div class="max-w-md w-full bg-[#1a1a1a] p-6 sm:p-8 rounded-2xl border border-gray-800 shadow-[0_0_50px_rgba(0,0,0,0.5)] relative z-10 transition-all duration-500"
         :class="{'scale-[1.02] border-[#ff8c00]/30': step === 2}">
      
      <!-- Header Area -->
      <div class="text-center mb-8">
        <router-link to="/" class="inline-flex items-center gap-2 text-white text-2xl font-black tracking-widest uppercase mb-4 group inline-block">
            <i class="fa-solid fa-mug-hot text-[#ff8c00] group-hover:-rotate-12 transition-transform duration-300"></i>
            <span>POLY <span class="text-gray-400">CAFE</span></span>
        </router-link>
        
        <!-- Step Indicators -->
        <h2 class="text-2xl font-bold text-white mb-2 transition-all duration-300">
            {{ step === 1 ? 'Khởi Tạo Tài Khoản' : 'Xác Thực Email' }}
        </h2>
        <p class="text-gray-400 text-sm transition-all duration-300">
            {{ step === 1 ? 'Nhập thông tin cơ bản để bắt đầu' : `Chúng tôi đã gửi mã 6 số tới ${formData.email}` }}
        </p>
      </div>

      <!-- Hiển thị báo lỗi -->
      <div v-if="authStore.error" class="bg-red-500/10 border border-red-500/50 text-red-500 text-sm p-3 rounded-lg text-center mb-6 animate-fade-in flex items-center gap-2 justify-center">
        <i class="fa-solid fa-triangle-exclamation"></i>
        {{ authStore.error }}
      </div>
      
      <!-- Hiển thị Success -->
      <div v-if="successMsg" class="bg-green-500/10 border border-green-500/50 text-green-500 text-sm p-3 rounded-lg text-center mb-6 animate-fade-in flex items-center gap-2 justify-center">
        <i class="fa-solid fa-check-circle"></i>
        {{ successMsg }}
      </div>

      <!-- ================= STEP 1: THÔNG TIN CƠ BẢN ================= -->
      <form v-if="step === 1" class="space-y-5 animate-slide-up" @submit.prevent="handleRequestOtp">
        
        <!-- Họ Tên -->
        <div>
          <label class="block text-sm font-medium text-gray-300 mb-1">Họ và Tên</label>
          <div class="relative group">
              <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none transition-colors group-focus-within:text-[#ff8c00] text-gray-500">
                  <i class="fa-solid fa-font"></i>
              </div>
              <input v-model="formData.fullName" type="text" required 
                     class="appearance-none rounded-xl block w-full px-4 py-2.5 pl-10 border border-gray-700 bg-gray-900 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00] focus:border-transparent transition-all text-sm" 
                     placeholder="Ví dụ: Nguyễn Văn A">
          </div>
        </div>

        <!-- Email -->
        <div>
          <label class="block text-sm font-medium text-gray-300 mb-1">Email (Được dùng để đăng nhập)</label>
          <div class="relative group">
              <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none transition-colors group-focus-within:text-[#ff8c00] text-gray-500">
                  <i class="fa-regular fa-envelope"></i>
              </div>
              <input v-model="formData.email" type="email" required 
                     class="appearance-none rounded-xl block w-full px-4 py-2.5 pl-10 border border-gray-700 bg-gray-900 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00] focus:border-transparent transition-all text-sm" 
                     placeholder="Địa chỉ email hợp lệ">
          </div>
        </div>
        
        <!-- Mật khẩu -->
        <div>
          <label class="block text-sm font-medium text-gray-300 mb-1">Mật khẩu</label>
          <div class="relative group">
              <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none transition-colors group-focus-within:text-[#ff8c00] text-gray-500">
                  <i class="fa-solid fa-lock"></i>
              </div>
              <input v-model="formData.password" type="password" required minlength="6"
                     class="appearance-none rounded-xl block w-full px-4 py-2.5 pl-10 border border-gray-700 bg-gray-900 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00] focus:border-transparent transition-all text-sm" 
                     placeholder="Ít nhất 6 ký tự">
          </div>
        </div>

        <!-- Số điện thoại đã được xóa để tối giản Form -->

        <!-- Nút Gửi Request -->
        <div class="pt-2">
          <button type="submit" :disabled="authStore.loading" 
                  class="group relative w-full flex justify-center items-center gap-2 py-3 px-4 border border-transparent text-sm font-bold rounded-xl text-white bg-[#ff8c00] hover:bg-[#e67e22] focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-offset-gray-900 focus:ring-[#ff8c00] transition-all duration-300 shadow-[0_0_15px_rgba(255,140,0,0.3)] hover:shadow-[0_0_25px_rgba(255,140,0,0.5)] disabled:opacity-50 disabled:cursor-not-allowed">
            <i v-if="authStore.loading" class="fa-solid fa-circle-notch fa-spin"></i>
            <i v-else class="fa-regular fa-paper-plane"></i>
            {{ authStore.loading ? 'Đang gửi mã...' : 'Lấy Mã Xác Thực OTP' }}
          </button>
        </div>
      </form>


      <!-- ================= STEP 2: NHẬP OTP 6 SỐ ================= -->
      <form v-if="step === 2" class="space-y-6 animate-slide-left" @submit.prevent="handleRegister">
        
        <!-- 6 Ô OTP -->
        <div class="flex justify-between gap-2 sm:gap-4 px-2">
            <input v-for="(digit, index) in 6" :key="index"
                   type="text" maxlength="1" required
                   v-model="otpDigits[index]"
                   @input="focusNext($event, index)"
                   @keydown.delete="focusPrev($event, index)"
                   @paste="handlePaste"
                   class="w-10 h-12 sm:w-12 sm:h-14 text-center text-xl font-bold rounded-xl border border-gray-700 bg-gray-900 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00] focus:border-transparent transition-all select-all otp-input">
        </div>

        <!-- Action Đếm ngược -->
        <div class="text-center text-sm">
            <p v-if="countdown > 0" class="text-gray-400">
                Gửi lại mã sau <span class="text-[#ff8c00] font-bold font-mono">{{ countdown }}s</span>
            </p>
            <button v-else @click.prevent="handleRequestOtp" type="button" class="text-[#ff8c00] hover:text-white font-medium underline underline-offset-4 transition-colors">
                Gửi lại mã OTP
            </button>
        </div>

        <!-- Buttons Panel -->
        <div class="space-y-3 pt-2">
          <button type="submit" :disabled="authStore.loading || !isOtpComplete" 
                  class="group relative w-full flex justify-center py-3 px-4 border border-transparent text-sm font-bold rounded-xl text-white bg-[#ff8c00] hover:bg-[#e67e22] focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-offset-gray-900 focus:ring-[#ff8c00] transition-all duration-300 shadow-[0_0_15px_rgba(255,140,0,0.3)] disabled:opacity-50 disabled:shadow-none disabled:cursor-not-allowed disabled:bg-gray-700">
            <span v-if="authStore.loading" class="mr-2"><i class="fa-solid fa-circle-notch fa-spin"></i></span>
            {{ authStore.loading ? 'Đang xác thực...' : 'Hoàn Tất Đăng Ký' }}
          </button>
          
          <button type="button" @click="step = 1" :disabled="authStore.loading"
                  class="w-full flex justify-center py-2.5 px-4 border border-gray-700 text-sm font-medium rounded-xl text-gray-300 bg-transparent hover:bg-gray-800 focus:outline-none transition-colors disabled:opacity-50 disabled:cursor-not-allowed">
            Quay lại sửa Email
          </button>
        </div>
      </form>

      <!-- Bottom Links -->
      <div v-if="step === 1" class="mt-8 pt-6 border-t border-gray-800 text-center text-sm text-gray-400">
          Đã có tài khoản? 
          <router-link to="/login" class="font-bold text-[#ff8c00] hover:text-[#e67e22] transition-colors ml-1">Đăng nhập</router-link>
      </div>

    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import api from '../services/api';

const router = useRouter();
const authStore = useAuthStore();

// Xóa lỗi cũ khi vào trang
onMounted(() => {
    authStore.error = null;
});

// Trạng thái Bước hiện tại
const step = ref(1);
const successMsg = ref('');
const countdown = ref(0);
let timer = null;

// Xóa lỗi khi chuyển bước
watch(step, () => {
    authStore.error = null;
    successMsg.value = '';
});

// Form Data (Step 1)
const formData = reactive({
    email: '',
    fullName: '',
    password: ''
});

// OTP Data (Step 2)
const otpDigits = reactive(Array(6).fill(''));
const isOtpComplete = computed(() => otpDigits.every(d => d !== ''));

/**
 * HÀM 1: Request server gửi mã OTP về Email
 */
const handleRequestOtp = async () => {
    authStore.error = null;
    successMsg.value = '';
    authStore.loading = true;
    
    try {
        const response = await api.post('/auth/otp/send', { email: formData.email });
        
        if (response.data.success) {
            successMsg.value = 'Mã OTP đã được gửi! Vui lòng kiểm tra Hộp thư hoặc thư mục Spam/Quảng cáo.';
            step.value = 2;
            startCountdown(60); // Đếm ngược 60s
        } else {
            authStore.error = response.data.message || 'Không thể gửi mã xác nhận.';
        }
    } catch (error) {
        authStore.error = error.response?.data?.message || 'Lỗi kết nối máy chủ gửi OTP.';
    } finally {
        authStore.loading = false;
    }
};

/**
 * HÀM 2: Gửi trọn vẹn Form + Mã OTP để đăng ký dữ liệu
 */
const handleRegister = async () => {
    if (!isOtpComplete.value) return;
    
    authStore.error = null;
    successMsg.value = '';
    authStore.loading = true;
    
    const finalOtpCode = otpDigits.join('');
    
    try {
        const response = await api.post(`/auth/register?otp=${finalOtpCode}`, formData);
        
        if (response.data.success) {
            // Đăng ký thành công!! Tự động đăng nhập luôn
            const data = response.data.data;
            if (data?.token) {
                authStore.token = data.token;
                authStore.user = {
                    email: data.email,
                    id: data.id,
                    name: data.fullName || data.name || data.email,
                    role: data.role || 'USER'
                };
                localStorage.setItem('token', data.token);
                localStorage.setItem('user', JSON.stringify(authStore.user));
            }
            successMsg.value = 'Đăng ký thành công! Đang chuyển hướng về trang chủ...';
            
            setTimeout(() => {
                router.push('/');
            }, 1500);
            
        } else {
            authStore.error = response.data.message || 'Mã OTP không đúng.';
            otpDigits.fill(''); // Clear mã sai
            document.querySelector('.otp-input')?.focus();
        }
    } catch (error) {
        authStore.error = error.response?.data?.message || 'Mã số OTP không hợp lệ hoặc đã quá hạn!';
        otpDigits.fill(''); 
        document.querySelector('.otp-input')?.focus();
    } finally {
        authStore.loading = false;
    }
};

// ================= LUỒNG UI NHẬP MÃ TỰ ĐỘNG CHUYỂN Ô =================
const focusNext = (event, index) => {
    // Chỉ lấy 1 ký tự cuối
    if(otpDigits[index] && otpDigits[index].length > 1) {
        otpDigits[index] = otpDigits[index].slice(-1);
    }
    // Chuyển Focus
    if (event.target.value && index < 5) {
        const nextInput = event.target.parentElement.children[index + 1];
        nextInput?.focus();
    }
};

const focusPrev = (event, index) => {
    if (!event.target.value && index > 0) {
        const prevInput = event.target.parentElement.children[index - 1];
        prevInput?.focus();
    } else {
        otpDigits[index] = '';
    }
};

const handlePaste = (event) => {
    event.preventDefault();
    const pastedData = event.clipboardData.getData('text').trim().slice(0, 6);
    if (!/^\d+$/.test(pastedData)) return; // Chỉ nhận số
    
    for (let i = 0; i < pastedData.length; i++) {
        if (i < 6) otpDigits[i] = pastedData[i];
    }
    
    // Auto focus tới ô trống kế
    const targetIndex = Math.min(pastedData.length, 5);
    event.target.parentElement.children[targetIndex]?.focus();
};

const startCountdown = (seconds) => {
    countdown.value = seconds;
    clearInterval(timer);
    timer = setInterval(() => {
        if (countdown.value > 0) {
            countdown.value--;
        } else {
            clearInterval(timer);
        }
    }, 1000);
};

onUnmounted(() => {
    clearInterval(timer);
});
</script>

<style scoped>
/* Chrome, Safari, Edge, Opera */
input::-webkit-outer-spin-button,
input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}
</style>
