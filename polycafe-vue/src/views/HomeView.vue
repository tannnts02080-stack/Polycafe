<template>
  <main>
      <!-- Hero Section -->
      <section class="relative h-[80vh] flex items-center justify-center text-center">
          <!-- Background Image overlay -->
          <div class="absolute inset-0 bg-cover bg-center opacity-40 mix-blend-overlay" style="background-image: url('https://images.unsplash.com/photo-1511920170033-f8396924c348?q=80&w=1974&auto=format&fit=crop');"></div>
          <!-- Radial Gradient overlay -->
          <div class="absolute inset-0 bg-[radial-gradient(circle_at_center,rgba(0,0,0,0.2)_0%,rgba(17,17,17,1)_100%)]"></div>
          
          <div class="relative z-10 px-4 max-w-4xl mx-auto flex flex-col items-center">
              <div class="flex items-center justify-center gap-4 mb-6 w-full">
                  <div class="h-[1px] bg-gray-600 flex-1 max-w-[100px]"></div>
                  <span class="text-[#ff8c00] font-medium tracking-[0.2em] text-sm uppercase">TRẢI NGHIỆM CÀ PHÊ TUYỆT ĐỈNH</span>
                  <div class="h-[1px] bg-gray-600 flex-1 max-w-[100px]"></div>
              </div>
              
              <h1 class="text-6xl md:text-8xl font-bold mb-6 tracking-tight leading-tight text-white">
                  Hương Vị <span class="text-[#ff8c00]">Nguyên Bản</span>
              </h1>
              
              <p class="text-gray-300 text-lg md:text-xl mb-12 max-w-2xl mx-auto leading-relaxed">
                  Thưởng thức những tách cà phê được pha chế tỉ mỉ từ những hạt cà phê hảo hạng nhất, mang đến cho bạn năng lượng hứng khởi cho ngày mới.
              </p>
              
              <a href="#menu" class="bg-[#ff8c00] hover:bg-[#e67e22] text-white font-semibold py-4 px-10 rounded-full transition-all duration-300 shadow-[0_0_20px_rgba(255,140,0,0.3)] hover:shadow-[0_0_30px_rgba(255,140,0,0.5)] flex items-center gap-2">
                  Khám Phá Thực Đơn
              </a>

              <div class="mt-20 flex flex-col items-center animate-bounce text-gray-500">
                  <span class="text-xs tracking-widest uppercase mb-2">KÉO XUỐNG</span>
                  <i class="fa-solid fa-computer-mouse text-xl"></i>
              </div>
          </div>
      </section>

      <!-- Core Values Section -->
      <section class="py-20 bg-[#111111]">
          <div class="container mx-auto px-4 max-w-6xl">
              <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
                  <!-- Value 1 -->
                  <div class="bg-[#1a1a1a] rounded-2xl p-10 text-center hover:-translate-y-2 transition-transform duration-300 border border-gray-800">
                      <div class="w-16 h-16 rounded-full bg-black border border-gray-700 mx-auto flex items-center justify-center mb-6">
                          <i class="fa-brands fa-envira text-2xl text-[#ff8c00]"></i>
                      </div>
                      <h3 class="text-xl font-bold mb-4 text-white">100% Nguyên Chất</h3>
                      <p class="text-gray-400 text-sm leading-relaxed">Tuyển chọn từ những hạt cà phê ngon nhất vùng Tây Nguyên, rang xay mộc không tẩm ướp.</p>
                  </div>
                  
                  <!-- Value 2 -->
                  <div class="bg-[#1a1a1a] rounded-2xl p-10 text-center hover:-translate-y-2 transition-transform duration-300 border border-gray-800">
                      <div class="w-16 h-16 rounded-full bg-black border border-gray-700 mx-auto flex items-center justify-center mb-6">
                          <i class="fa-solid fa-mug-hot text-2xl text-[#ff8c00]"></i>
                      </div>
                      <h3 class="text-xl font-bold mb-4 text-white">Pha Chế Chuyên Nghiệp</h3>
                      <p class="text-gray-400 text-sm leading-relaxed">Đội ngũ Barista giàu kinh nghiệm mang đến những tách cà phê với hương vị hoàn hảo nhất.</p>
                  </div>
                  
                  <!-- Value 3 -->
                  <div class="bg-[#1a1a1a] rounded-2xl p-10 text-center hover:-translate-y-2 transition-transform duration-300 border border-gray-800">
                      <div class="w-16 h-16 rounded-full bg-black border border-gray-700 mx-auto flex items-center justify-center mb-6">
                          <i class="fa-regular fa-clock text-2xl text-[#ff8c00]"></i>
                      </div>
                      <h3 class="text-xl font-bold mb-4 text-white">Phục Vụ Nhanh Chóng</h3>
                      <p class="text-gray-400 text-sm leading-relaxed">Giao hàng tận nơi nhanh chóng, đảm bảo cà phê luôn nóng hổi và trọn vẹn hương vị.</p>
                  </div>
              </div>
          </div>
      </section>

      <!-- Featured Menu Section -->
      <section class="py-24 bg-[#111111] relative">
          <div id="menu" class="container mx-auto px-4 max-w-7xl scroll-mt-24">
              <div class="text-center mb-16">
                  <h2 class="text-4xl md:text-5xl font-bold mb-4 text-white">
                      Thực Đơn <span class="text-[#ff8c00]">Nổi Bật</span>
                  </h2>
                  <div class="w-24 h-1 bg-[#ff8c00] mx-auto rounded-full mb-6"></div>
                  <p class="text-gray-400 max-w-2xl mx-auto">Khám phá những thức uống được yêu thích nhất tại Poly Cafe. Mỗi ly cà phê là một câu chuyện về hương vị.</p>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                  <!-- Product 1 -->
                  <div class="bg-[#1a1a1a] rounded-2xl overflow-hidden hover:-translate-y-2 transition-transform duration-300 border border-gray-800 group">
                      <div class="h-64 overflow-hidden relative">
                          <!-- Rating Badge -->
                          <div class="absolute top-4 right-4 bg-black/80 backdrop-blur-sm text-white px-3 py-1 rounded-full text-sm font-semibold flex items-center gap-1 z-10 border border-gray-700">
                              <i class="fa-solid fa-star text-[#ff8c00] text-xs"></i> 4.8
                          </div>
                          <img src="https://images.unsplash.com/photo-1559525839-b184a4d698c7?q=80&w=1964&auto=format&fit=crop" alt="Espresso" class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500">
                      </div>
                      <div class="p-6">
                          <h3 class="text-xl font-bold mb-2 text-white group-hover:text-[#ff8c00] transition-colors">Espresso Đậm Đặc</h3>
                          <p class="text-gray-400 text-sm mb-6 line-clamp-2">Cà phê nguyên chất chiết xuất dưới áp suất cao, mang hương vị mạnh mẽ đặc trưng.</p>
                          <div class="flex justify-between items-center">
                              <span class="text-[#ff8c00] font-bold text-xl">35.000đ</span>
                              <button class="w-10 h-10 rounded-full bg-[#222222] border border-gray-700 text-white flex items-center justify-center hover:bg-[#ff8c00] hover:border-[#ff8c00] transition-colors">
                                  <i class="fa-solid fa-cart-plus"></i>
                              </button>
                          </div>
                      </div>
                  </div>

                  <!-- Product 2 -->
                  <div class="bg-[#1a1a1a] rounded-2xl overflow-hidden hover:-translate-y-2 transition-transform duration-300 border border-gray-800 group">
                      <div class="h-64 overflow-hidden relative">
                          <div class="absolute top-4 right-4 bg-black/80 backdrop-blur-sm text-white px-3 py-1 rounded-full text-sm font-semibold flex items-center gap-1 z-10 border border-gray-700">
                              <i class="fa-solid fa-star text-[#ff8c00] text-xs"></i> 4.9
                          </div>
                          <img src="https://images.unsplash.com/photo-1534040385115-33dcb3acba5b?q=80&w=1974&auto=format&fit=crop" alt="Cappuccino" class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500">
                      </div>
                      <div class="p-6">
                          <h3 class="text-xl font-bold mb-2 text-[#ff8c00]">Cappuccino Nghệ Thuật</h3>
                          <p class="text-gray-400 text-sm mb-6 line-clamp-2">Sự kết hợp hoàn hảo giữa Espresso, sữa nóng và lớp bọt sữa bồng bềnh nghệ thuật.</p>
                          <div class="flex justify-between items-center">
                              <span class="text-[#ff8c00] font-bold text-xl">45.000đ</span>
                              <button class="w-10 h-10 rounded-full bg-[#222222] border border-gray-700 text-white flex items-center justify-center hover:bg-[#ff8c00] hover:border-[#ff8c00] transition-colors">
                                  <i class="fa-solid fa-cart-plus"></i>
                              </button>
                          </div>
                      </div>
                  </div>

                  <!-- Product 3 -->
                  <div class="bg-[#1a1a1a] rounded-2xl overflow-hidden hover:-translate-y-2 transition-transform duration-300 border border-gray-800 group">
                      <div class="h-64 overflow-hidden relative">
                          <div class="absolute top-4 right-4 bg-black/80 backdrop-blur-sm text-white px-3 py-1 rounded-full text-sm font-semibold flex items-center gap-1 z-10 border border-gray-700">
                              <i class="fa-solid fa-star text-[#ff8c00] text-xs"></i> 4.7
                          </div>
                          <img src="https://images.unsplash.com/photo-1461023058943-07fcbe16d735?q=80&w=2069&auto=format&fit=crop" alt="Iced Latte" class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500">
                      </div>
                      <div class="p-6">
                          <h3 class="text-xl font-bold mb-2 text-white group-hover:text-[#ff8c00] transition-colors">Iced Latte Thanh Mát</h3>
                          <p class="text-gray-400 text-sm mb-6 line-clamp-2">Cà phê sữa đá pha máy thanh mát, dịu nhẹ, thích hợp cho những ngày oi bức.</p>
                          <div class="flex justify-between items-center">
                              <span class="text-[#ff8c00] font-bold text-xl">45.000đ</span>
                              <button class="w-10 h-10 rounded-full bg-[#222222] border border-gray-700 text-white flex items-center justify-center hover:bg-[#ff8c00] hover:border-[#ff8c00] transition-colors">
                                  <i class="fa-solid fa-cart-plus"></i>
                              </button>
                          </div>
                      </div>
                  </div>

                  <!-- Product 4 -->
                  <div class="bg-[#1a1a1a] rounded-2xl overflow-hidden hover:-translate-y-2 transition-transform duration-300 border border-gray-800 group">
                      <div class="h-64 overflow-hidden relative">
                          <div class="absolute top-4 right-4 bg-black/80 backdrop-blur-sm text-white px-3 py-1 rounded-full text-sm font-semibold flex items-center gap-1 z-10 border border-gray-700">
                              <i class="fa-solid fa-star text-[#ff8c00] text-xs"></i> 5.0
                          </div>
                          <img src="https://images.unsplash.com/photo-1497935586351-b67a49e012bf?q=80&w=1969&auto=format&fit=crop" alt="Cold Brew" class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500">
                      </div>
                      <div class="p-6">
                          <h3 class="text-xl font-bold mb-2 text-white group-hover:text-[#ff8c00] transition-colors">Cold Brew Tinh Tế</h3>
                          <p class="text-gray-400 text-sm mb-6 line-clamp-2">Cà phê ủ lạnh 24h, mượt mà, ít chua, thoang thoảng hương trái cây mọng nước.</p>
                          <div class="flex justify-between items-center">
                              <span class="text-[#ff8c00] font-bold text-xl">55.000đ</span>
                              <button class="w-10 h-10 rounded-full bg-[#222222] border border-gray-700 text-white flex items-center justify-center hover:bg-[#ff8c00] hover:border-[#ff8c00] transition-colors">
                                  <i class="fa-solid fa-cart-plus"></i>
                              </button>
                          </div>
                      </div>
                  </div>
              </div>

              <div class="text-center mt-12">
                  <router-link to="/menu" class="inline-block border-2 border-[#ff8c00] text-[#ff8c00] hover:bg-[#ff8c00] hover:text-white font-semibold py-3 px-8 rounded-full transition-colors">
                      Xem Toàn Bộ Thực Đơn
                  </router-link>
              </div>
          </div>
      </section>

      <!-- Our Story / Stats Section -->
      <section class="py-24 bg-[#151515] border-y border-gray-800">
          <div class="container mx-auto px-4 max-w-7xl">
              <div class="grid grid-cols-1 lg:grid-cols-2 gap-16 items-center">
                  <!-- Image Grid/Composition -->
                  <div class="relative">
                      <div class="absolute -top-10 -left-10 w-40 h-40 border-t-2 border-l-2 border-[#ff8c00]/30 rounded-tl-3xl"></div>
                      <div class="absolute -bottom-10 -right-10 w-40 h-40 border-b-2 border-r-2 border-[#ff8c00]/30 rounded-br-3xl"></div>
                      <img src="https://images.unsplash.com/photo-1554118811-1e0d58224f24?q=80&w=2047&auto=format&fit=crop" alt="Poly Cafe Store" class="w-full rounded-2xl shadow-2xl relative z-10 opacity-90">
                  </div>

                  <!-- Text Content -->
                  <div id="about" class="space-y-8 scroll-mt-32">
                      <div>
                          <h2 class="text-4xl md:text-5xl font-bold mb-2 text-white">Câu Chuyện Của</h2>
                          <h2 class="text-4xl md:text-5xl font-bold text-[#ff8c00] mb-6">Poly Cafe</h2>
                          <div class="w-16 h-1 bg-[#ff8c00] rounded-full"></div>
                      </div>

                      <p class="text-gray-300 leading-relaxed text-lg">
                          Ra đời từ niềm đam mê bất tận với hạt cà phê Việt, <strong class="text-white">Poly Cafe</strong> không chỉ là một quán cà phê, mà là nơi hội tụ của những tâm hồn đồng điệu yêu cái đẹp và sự tinh tế trong từng giọt đắng.
                      </p>
                      
                      <p class="text-gray-400 leading-relaxed text-sm">
                          Chúng tôi tin rằng, một tách cà phê ngon có sức mạnh kết nối con người, khơi nguồn sáng tạo và mang lại sự bình yên trong cuộc sống hối hả. Tại Poly, không gian được thiết kế hiện đại nhưng vẫn giữ được sự ấm cúng, là chốn dừng chân lý tưởng cho những cuộc hẹn hò, làm việc hay đơn giản là tìm một góc nhỏ cho riêng mình.
                      </p>

                      <ul class="space-y-4 text-gray-300 text-sm">
                          <li class="flex items-start gap-3">
                              <i class="fa-regular fa-circle-check text-[#ff8c00] mt-1"></i>
                              <span>Nguồn hạt cà phê được chọn lọc kỹ càng từ nông trại.</span>
                          </li>
                          <li class="flex items-start gap-3">
                              <i class="fa-regular fa-circle-check text-[#ff8c00] mt-1"></i>
                              <span>Quy trình rang xay mộc, giữ nguyên hương vị bản thể.</span>
                          </li>
                          <li class="flex items-start gap-3">
                              <i class="fa-regular fa-circle-check text-[#ff8c00] mt-1"></i>
                              <span>Không gian mở, thân thiện và thân thiện với môi trường.</span>
                          </li>
                      </ul>

                      <!-- Stats Grid -->
                      <div class="grid grid-cols-3 gap-6 pt-8 border-t border-gray-800">
                          <div>
                              <div class="text-4xl font-bold text-[#ff8c00] mb-2">5+</div>
                              <div class="text-xs text-gray-400 tracking-wider uppercase">Năm Kinh Nghiệm</div>
                          </div>
                          <div>
                              <div class="text-4xl font-bold text-[#ff8c00] mb-2">20k+</div>
                              <div class="text-xs text-gray-400 tracking-wider uppercase">Khách Hàng</div>
                          </div>
                          <div>
                              <div class="text-4xl font-bold text-[#ff8c00] mb-2">15</div>
                              <div class="text-xs text-gray-400 tracking-wider uppercase">Món Đặc Trưng</div>
                          </div>
                      </div>
                  </div>
              </div>
          </div>
      </section>
  </main>
</template>

<script setup>
import { RouterLink } from 'vue-router'
</script>
