<template>
  <footer class="bg-black text-gray-400 py-16 border-t border-gray-800">
      <div class="container mx-auto px-4 grid grid-cols-1 md:grid-cols-4 gap-8">
          <!-- Brand Info -->
          <div>
              <router-link to="/" class="flex items-center gap-2 text-white text-2xl font-bold tracking-wider mb-6">
                  <i class="fa-solid fa-mug-hot text-[#ff8c00]"></i>
                  <span>POLY CAFE</span>
              </router-link>
              <p class="text-sm leading-relaxed mb-6">Đánh thức mọi giác quan với hương vị cà phê tuyệt hảo trong không gian đầy cảm hứng tại TP. Hồ Chí Minh.</p>
              <div class="flex gap-4">
                  <a href="#" class="w-10 h-10 rounded-full bg-gray-900 flex items-center justify-center hover:bg-[#ff8c00] hover:text-white transition-colors"><i class="fa-brands fa-facebook-f"></i></a>
                  <a href="#" class="w-10 h-10 rounded-full bg-gray-900 flex items-center justify-center hover:bg-[#ff8c00] hover:text-white transition-colors"><i class="fa-brands fa-instagram"></i></a>
                  <a href="#" class="w-10 h-10 rounded-full bg-gray-900 flex items-center justify-center hover:bg-[#ff8c00] hover:text-white transition-colors"><i class="fa-brands fa-twitter"></i></a>
              </div>
          </div>

          <!-- Links -->
          <div>
              <h4 class="text-white font-bold mb-6 tracking-widest uppercase text-sm">Khám Phá</h4>
              <ul class="space-y-3 text-sm">
                  <li><router-link to="/" class="hover:text-[#ff8c00] transition-colors"><i class="fa-solid fa-arrow-right text-[10px] mr-2"></i>Trang chủ</router-link></li>
                  <li><a href="#" class="hover:text-[#ff8c00] transition-colors"><i class="fa-solid fa-arrow-right text-[10px] mr-2"></i>Thực đơn</a></li>
                  <li><a href="#" class="hover:text-[#ff8c00] transition-colors"><i class="fa-solid fa-arrow-right text-[10px] mr-2"></i>Về chúng tôi</a></li>
              </ul>
          </div>

          <!-- Contact -->
          <div id="contact" class="scroll-mt-24">
              <h4 class="text-white font-bold mb-6 tracking-widest uppercase text-sm">Liên Hệ</h4>
              <ul class="space-y-4 text-sm">
                  <li class="flex items-start gap-3">
                      <i class="fa-solid fa-location-dot mt-1 text-[#ff8c00]"></i>
                      <span>TP. Hồ Chí Minh</span>
                  </li>
                  <li class="flex items-center gap-3">
                      <i class="fa-solid fa-phone text-[#ff8c00]"></i>
                      <span>0332182667</span>
                  </li>
                  <li class="flex items-center gap-3">
                      <i class="fa-solid fa-envelope text-[#ff8c00]"></i>
                      <span>hello@polycafe.vn</span>
                  </li>
              </ul>
          </div>

          <!-- Newsletter -->
          <div>
              <h4 class="text-white font-bold mb-6 tracking-widest uppercase text-sm">Nhận Khuyến Mãi</h4>
              <p class="text-sm mb-4">Đăng ký email để nhận cực nhiều ưu đãi.</p>
              <form @submit.prevent class="flex flex-col gap-3">
                  <input type="email" placeholder="Nhập email của bạn" class="bg-gray-900 border border-gray-800 text-white px-4 py-3 rounded-md focus:outline-none focus:border-[#ff8c00] text-sm">
                  <button type="submit" class="bg-[#ff8c00] hover:bg-[#e67e22] text-white font-medium py-3 rounded-md transition-colors text-sm">Đăng Ký</button>
              </form>
          </div>
      </div>
      <div class="container mx-auto px-4 mt-16 pt-8 border-t border-gray-900 flex flex-col md:flex-row justify-between items-center text-xs">
          <p>&copy; 2026 Poly Cafe. Tất cả quyền được bảo lưu.</p>
      </div>
  </footer>
</template>

<script setup>
import { RouterLink } from 'vue-router';
</script>
