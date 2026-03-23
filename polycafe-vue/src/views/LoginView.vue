<template>
  <main class="min-h-[80vh] flex items-center justify-center bg-[#111111] py-12 px-4 sm:px-6 lg:px-8 relative">
    
    <!-- Background Decorators -->
    <div class="absolute top-0 left-0 w-full h-full overflow-hidden z-0 pointer-events-none">
        <div class="absolute -top-[20%] -left-[10%] w-[50%] h-[50%] rounded-full bg-[#ff8c00] opacity-5 filter blur-[150px]"></div>
        <div class="absolute top-[60%] -right-[10%] w-[40%] h-[60%] rounded-full bg-[#ff8c00] opacity-5 filter blur-[120px]"></div>
    </div>

    <div class="max-w-md w-full space-y-6 bg-[#1a1a1a] p-6 sm:p-8 rounded-2xl border border-gray-800 shadow-2xl relative z-10">
      
      <!-- Header Area -->
      <div class="text-center">
        <router-link to="/" class="inline-flex items-center gap-2 text-white text-2xl font-black tracking-widest uppercase mb-4 group">
            <i class="fa-solid fa-mug-hot text-[#ff8c00] group-hover:-rotate-12 transition-transform duration-300"></i>
            <span>POLY <span class="text-gray-400">CAFE</span></span>
        </router-link>
        <h2 class="text-2xl font-bold text-white mb-2">Đăng Nhập</h2>
        <p class="text-gray-400 text-sm">Vui lòng điền thông tin để tiếp tục</p>
      </div>

      <!-- Hiển thị báo lỗi từ API nếu có -->
      <div v-if="authStore.error" class="bg-red-500/10 border border-red-500/50 text-red-500 text-sm p-3 rounded-lg text-center animate-fade-in">
        {{ authStore.error }}
      </div>

      <!-- Login Form Actions -->
      <form class="mt-6 space-y-5" @submit.prevent="handleLogin">
        <div class="space-y-3">
          
          <!-- Email Field -->
          <div>
            <label for="email-address" class="block text-sm font-medium text-gray-300 mb-1">Email</label>
            <div class="relative">
                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <i class="fa-regular fa-envelope text-gray-500"></i>
                </div>
                <input id="email-address" v-model="email" name="email" type="email" autocomplete="email" required 
                       class="appearance-none rounded-xl relative block w-full px-4 py-2.5 pl-10 border border-gray-700 bg-gray-900 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00] focus:border-transparent transition-colors text-sm" 
                       placeholder="Nhập địa chỉ email của bạn">
            </div>
          </div>
          
          <!-- Password Field -->
          <div>
            <label for="password" class="block text-sm font-medium text-gray-300 mb-1">Mật khẩu</label>
            <div class="relative">
                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <i class="fa-solid fa-lock text-gray-500"></i>
                </div>
                <input id="password" v-model="password" name="password" type="password" autocomplete="current-password" required 
                       class="appearance-none rounded-xl relative block w-full px-4 py-2.5 pl-10 border border-gray-700 bg-gray-900 text-white focus:outline-none focus:ring-2 focus:ring-[#ff8c00] focus:border-transparent transition-colors text-sm" 
                       placeholder="Nhập mật khẩu">
            </div>
          </div>
        </div>

        <!-- Remember Me & Forgot Password -->
        <div class="flex items-center justify-between mt-3">
          <div class="flex items-center">
            <input id="remember-me" name="remember-me" type="checkbox" class="h-4 w-4 rounded border-gray-700 bg-gray-900 text-[#ff8c00] focus:ring-[#ff8c00] focus:ring-offset-gray-900">
            <label for="remember-me" class="ml-2 block text-sm text-gray-400">
              Ghi nhớ tôi
            </label>
          </div>

          <div class="text-sm">
            <router-link to="/forgot-password" class="font-medium text-[#ff8c00] hover:text-[#e67e22] transition-colors">
              Quên mật khẩu?
            </router-link>
          </div>
        </div>

        <!-- Submit Button -->
        <div class="mt-5">
          <button type="submit" :disabled="authStore.loading" class="group relative w-full flex justify-center py-2.5 px-4 border border-transparent text-sm font-bold rounded-xl text-white bg-[#ff8c00] hover:bg-[#e67e22] focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-offset-gray-900 focus:ring-[#ff8c00] transition-all duration-300 shadow-[0_0_15px_rgba(255,140,0,0.3)] hover:shadow-[0_0_25px_rgba(255,140,0,0.5)] disabled:opacity-50 disabled:cursor-not-allowed">
            <span v-if="authStore.loading" class="absolute left-0 inset-y-0 flex items-center pl-3">
              <i class="fa-solid fa-circle-notch fa-spin"></i>
            </span>
            {{ authStore.loading ? 'Đang xử lý...' : 'Đăng Nhập' }}
          </button>
        </div>
      </form>

      <!-- Divider -->
      <div class="mt-6">
        <div class="relative">
          <div class="absolute inset-0 flex items-center">
            <div class="w-full border-t border-gray-700"></div>
          </div>
          <div class="relative flex justify-center text-xs">
            <span class="px-3 bg-[#1a1a1a] text-gray-500 uppercase tracking-wider">Hoặc tiếp tục với</span>
          </div>
        </div>

        <!-- Google Login Button -->
        <div class="mt-5">
          <a href="http://localhost:8080/oauth2/authorization/google?prompt=select_account" class="w-full flex items-center justify-center gap-3 py-2.5 px-4 border border-gray-700 rounded-xl shadow-sm bg-white hover:bg-gray-50 text-sm font-medium text-gray-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-offset-gray-900 focus:ring-gray-300 transition-colors">
            <img class="h-5 w-5" src="https://www.svgrepo.com/show/475656/google-color.svg" alt="Google Logo">
            <span>Đăng nhập qua Google</span>
          </a>
        </div>
      </div>
      
      <!-- Register Link -->
      <div class="mt-6 text-center text-sm text-gray-400">
          Chưa có tài khoản? 
          <router-link to="/register" class="font-bold text-[#ff8c00] hover:text-[#e67e22] transition-colors">Đăng ký ngay</router-link>
      </div>

    </div>
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();

const email = ref('');
const password = ref('');

onMounted(() => {
    // Lắng nghe Token từ Google OAuth2 Redirect trả về
    const tokenFromUrl = route.query.token;
    if (tokenFromUrl) {
        try {
            // Decode Base64 JWT Payload để bóc tách Thông tin Khách từ Google
            const base64Url = tokenFromUrl.split('.')[1];
            const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
            const binaryString = window.atob(base64);
            const bytes = new Uint8Array(binaryString.length);
            for (let i = 0; i < binaryString.length; i++) {
                bytes[i] = binaryString.charCodeAt(i);
            }
            const jsonPayload = new TextDecoder('utf-8').decode(bytes);
            
            const decoded = JSON.parse(jsonPayload);
            const userInfo = {
                email: decoded.sub || "Google User",
                id: decoded.id || 1,
                role: decoded.role || "USER",
                name: route.query.name || decoded.name || decoded.sub,
                avatarUrl: route.query.avatarUrl || decoded.avatarUrl || null
            };
            
            // Cập nhật State cho Pinia Store
            localStorage.setItem('token', tokenFromUrl);
            localStorage.setItem('user', JSON.stringify(userInfo));
            authStore.token = tokenFromUrl;
            authStore.user = userInfo;
            
            // Xóa query param và chuyển hướng về trang chủ
            router.push('/');
        } catch(e) {
            authStore.error = "Lỗi xác thực Token Google.";
            console.error(e);
        }
    }
});

const handleLogin = async () => {
    // Gọi action login bên trong Auth Store Axios
    const success = await authStore.login(email.value, password.value);
    
    if (success) {
        // Đăng nhập đúng API JWT, chuyển luôn về trang chủ
        router.push('/');
    }
};
</script>
