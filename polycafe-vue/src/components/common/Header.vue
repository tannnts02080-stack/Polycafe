<template>
  <header class="bg-[#111111]/95 backdrop-blur-md border-b border-gray-800 sticky top-0 z-50">
      <div class="max-w-7xl mx-auto px-4 md:px-8 py-4 flex items-center justify-between">
          <!-- Logo -->
          <router-link to="/" class="flex items-center gap-3 text-white text-2xl font-black tracking-widest shrink-0 uppercase group">
              <i class="fa-solid fa-mug-hot text-[#ff8c00] group-hover:-rotate-12 transition-transform duration-300"></i>
              <span>POLY <span class="text-gray-400">CAFE</span></span>
          </router-link>

          <!-- Right Side Desktop Items (Grouped Nav & Tools) -->
          <div class="flex items-center gap-6 md:gap-10">
              
                  <!-- Navigation Links -->
                  <nav class="hidden md:flex gap-8 text-sm font-semibold tracking-wide uppercase">
                      <router-link to="/" 
                                   class="relative py-2 text-gray-400 hover:text-white transition-colors after:absolute after:bottom-0 after:left-0 after:w-0 hover:after:w-full after:h-[2px] after:bg-[#ff8c00] after:transition-all after:duration-300"
                                   :class="{ 'text-[#ff8c00] after:w-full': $route.path === '/' && !$route.hash }">
                          Trang chủ
                      </router-link>
                      
                      <router-link to="/menu" 
                                   class="relative py-2 text-gray-400 hover:text-white transition-colors after:absolute after:bottom-0 after:left-0 after:w-0 hover:after:w-full after:h-[2px] after:bg-[#ff8c00] after:transition-all after:duration-300"
                                   active-class="text-[#ff8c00] after:w-full">
                          Thực đơn
                      </router-link>
                      
                      <a href="/#about" 
                         class="relative py-2 text-gray-400 hover:text-white transition-colors after:absolute after:bottom-0 after:left-0 after:w-0 hover:after:w-full after:h-[2px] after:bg-[#ff8c00] after:transition-all after:duration-300"
                         :class="{ 'text-[#ff8c00] after:w-full': $route.hash === '#about' }">
                        Về chúng tôi
                      </a>
                      <a href="/#contact" 
                         class="relative py-2 text-gray-400 hover:text-white transition-colors after:absolute after:bottom-0 after:left-0 after:w-0 hover:after:w-full after:h-[2px] after:bg-[#ff8c00] after:transition-all after:duration-300"
                         :class="{ 'text-[#ff8c00] after:w-full': $route.hash === '#contact' }">
                        Liên hệ
                      </a>
                  </nav>

              <!-- Divider -->
              <div class="hidden md:block h-6 w-px bg-gray-700"></div>

              <!-- User Actions (Icon & Cart) -->
              <div class="flex items-center gap-6">
                  <!-- Chưa đăng nhập -->
                  <router-link v-if="!authStore.isAuthenticated" to="/login" class="text-gray-400 hover:text-[#ff8c00] hover:scale-110 transition-all duration-300">
                      <i class="fa-regular fa-user text-xl"></i>
                  </router-link>

                  <!-- Đã đăng nhập -->
                  <div v-else class="relative group cursor-pointer flex items-center gap-2 text-gray-400 hover:text-white transition-colors">
                      <div class="w-8 h-8 rounded-full bg-[#ff8c00] flex items-center justify-center text-white font-bold text-sm overflow-hidden">
                          <img v-if="authStore.user?.avatarUrl"
                               :src="authStore.user.avatarUrl"
                               class="w-full h-full object-cover"
                               :alt="authStore.user?.name"
                               @error="authStore.user.avatarUrl = null">
                          <span v-else>{{ authStore.user?.name?.charAt(0).toUpperCase() || 'U' }}</span>
                      </div>
                      <span class="hidden md:block text-sm max-w-[250px] truncate whitespace-nowrap">{{ authStore.user?.name || 'User' }}</span>
                      
                      <!-- Dropdown Menu -->
                      <div class="absolute top-10 right-0 w-48 bg-[#1a1a1a] border border-gray-800 rounded-xl shadow-2xl opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-300 transform origin-top-right scale-95 group-hover:scale-100 p-2 z-50">
                          <router-link to="/profile" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                              <i class="fa-regular fa-id-badge w-5"></i> Hồ sơ
                          </router-link>
                          <router-link to="/orders" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                              <i class="fa-solid fa-receipt w-5"></i> Đơn hàng
                          </router-link>

                          <!-- Staff Sections (Only for strictly STAFF) -->
                          <template v-if="authStore.user?.role === 'STAFF'">
                              <div class="h-px bg-gray-800 my-1"></div>
                              <p class="px-4 py-1 text-[10px] font-bold text-gray-600 uppercase tracking-widest">Nhân viên</p>
                              <router-link to="/staff/pos" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-cash-register w-5"></i> POS (Bán hàng)
                              </router-link>
                              <router-link to="/staff/kds" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-kitchen-set w-5"></i> KDS (Nhà bếp)
                              </router-link>
                              <router-link to="/staff/my-shifts" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-clock-rotate-left w-5"></i> Lịch sử Lương/Ca
                              </router-link>
                              <router-link to="/staff/vouchers" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-ticket w-5"></i> Kiểm tra Voucher
                              </router-link>
                          </template>

                          <!-- Admin Only -->
                          <template v-if="authStore.user?.role === 'ADMIN'">
                              <div class="h-px bg-gray-800 my-1"></div>
                              <p class="px-4 py-1 text-[10px] font-bold text-gray-600 uppercase tracking-widest">Quản trị</p>
                              <router-link to="/admin/dashboard" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-chart-line w-5"></i> Dashboard
                              </router-link>
                              <router-link to="/admin/shifts" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-cash-register w-5"></i> Ca làm việc
                              </router-link>
                              <router-link to="/admin/products" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-box w-5"></i> Sản phẩm
                              </router-link>
                              <router-link to="/admin/orders" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-clipboard-list w-5"></i> Đơn hàng
                              </router-link>
                              <router-link to="/admin/order-history" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-clock-rotate-left w-5"></i> Lịch sử Đơn
                              </router-link>
                              <router-link to="/admin/vouchers" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-ticket w-5"></i> Voucher
                              </router-link>
                              <router-link to="/admin/users" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-users-gear w-5"></i> Người dùng
                              </router-link>
                              <router-link to="/admin/payroll" class="block px-4 py-2 text-sm text-gray-300 hover:bg-[#ff8c00] hover:text-white rounded-lg transition-colors">
                                  <i class="fa-solid fa-sack-dollar w-5"></i> Quản lý Lương
                              </router-link>
                          </template>

                          <div class="h-px bg-gray-800 my-1"></div>
                          <button @click="authStore.logout()" class="w-full text-left px-4 py-2 text-sm text-red-400 hover:bg-red-500 hover:text-white rounded-lg transition-colors">
                              <i class="fa-solid fa-arrow-right-from-bracket w-5"></i> Đăng xuất
                          </button>
                      </div>
                  </div>

                  <router-link to="/cart" class="text-gray-400 hover:text-[#ff8c00] hover:scale-110 transition-all duration-300 relative group">
                      <i class="fa-solid fa-cart-shopping text-xl"></i>
                      <span v-if="cartStore.totalItems > 0"
                            class="absolute -top-2 -right-2 bg-[#ff8c00] text-[10px] text-white font-bold min-w-[16px] h-4 flex items-center justify-center rounded-full border border-[#111111] px-1">
                        {{ cartStore.totalItems > 99 ? '99+' : cartStore.totalItems }}
                      </span>
                  </router-link>
                  
                  <!-- Mobile Menu Button -->
                  <button class="md:hidden text-gray-300 hover:text-[#ff8c00] transition-colors">
                      <i class="fa-solid fa-bars text-2xl"></i>
                  </button>
              </div>
          </div>
      </div>
  </header>
</template>

<script setup>
import { RouterLink } from 'vue-router';
import { useAuthStore } from '../../stores/auth';
import { useCartStore } from '../../stores/cart';

const authStore = useAuthStore();
const cartStore = useCartStore();
</script>
