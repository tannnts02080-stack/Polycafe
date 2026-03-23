import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/HomeView.vue'),
      meta: { title: 'Trang Chủ' }
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { title: 'Đăng Nhập' }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/RegisterView.vue'),
      meta: { title: 'Đăng Ký' }
    },
    {
      path: '/forgot-password',
      name: 'forgot-password',
      component: () => import('../views/ForgotPasswordView.vue'),
      meta: { title: 'Quên Mật Khẩu' }
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('../views/ProfileView.vue'),
      meta: { requiresAuth: true, title: 'Hồ Sơ Của Tôi' }
    },
    {
      path: '/orders',
      name: 'orders',
      component: () => import('../views/OrderHistoryView.vue'),
      meta: { requiresAuth: true, title: 'Lịch Sử Đơn Hàng' }
    },
    {
      path: '/admin/products',
      name: 'admin-products',
      component: () => import('../views/AdminProductView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, title: 'Quản Lý Sản Phẩm' }
    },
    {
      path: '/admin/orders',
      name: 'admin-orders',
      component: () => import('../views/AdminOrderView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, title: 'Quản Lý Đơn Hàng' }
    },
    {
      path: '/admin/dashboard',
      name: 'admin-dashboard',
      component: () => import('../views/AdminDashboardView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, title: 'Báo Cáo Thống Kê' }
    },
    {
      path: '/admin/shifts',
      name: 'admin-shifts',
      component: () => import('../views/AdminShiftView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, title: 'Quản Lý Ca Làm Việc' }
    },
    {
      path: '/admin/vouchers',
      name: 'admin-vouchers',
      component: () => import('../views/AdminVoucherView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, title: 'Quản Lý Voucher' }
    },
    {
      path: '/admin/users',
      name: 'admin-users',
      component: () => import('../views/AdminUserView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, title: 'Quản Lý Người Dùng' }
    },
    {
      path: '/admin/payroll',
      name: 'admin-payroll',
      component: () => import('../views/AdminPayrollView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, title: 'Quản Lý Lương' }
    },
    {
      path: '/admin/order-history',
      name: 'admin-order-history',
      component: () => import('../views/AdminOrderHistoryView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true, title: 'Lịch Sử Đơn Hàng' }
    },
    {
      path: '/menu',
      name: 'menu',
      component: () => import('../views/MenuView.vue'),
      meta: { title: 'Thực Đơn' }
    },
    {
      path: '/cart',
      name: 'cart',
      component: () => import('../views/CartView.vue'),
      meta: { title: 'Giỏ Hàng' }
    },
    {
      path: '/checkout',
      name: 'checkout',
      component: () => import('../views/CheckoutView.vue'),
      meta: { requiresAuth: true, title: 'Thanh Toán' }
    },
    {
      path: '/staff/pos',
      name: 'staff-pos',
      component: () => import('../views/StaffPOSView.vue'),
      meta: { requiresAuth: true, requiresStaff: true, title: 'Bán Hàng (POS)' }
    },
    {
      path: '/staff/kds',
      name: 'staff-kds',
      component: () => import('../views/StaffKDSView.vue'),
      meta: { requiresAuth: true, requiresStaff: true, title: 'Nhà Bếp (KDS)' }
    },
    {
      path: '/staff/my-shifts',
      name: 'staff-my-shifts',
      component: () => import('../views/StaffShiftHistoryView.vue'),
      meta: { requiresAuth: true, requiresStaff: true, title: 'Lịch Sử Lương/Ca' }
    },
    {
      path: '/staff/vouchers',
      name: 'staff-vouchers',
      component: () => import('../views/StaffVoucherCheckView.vue'),
      meta: { requiresAuth: true, requiresStaff: true, title: 'Kiểm Tra Voucher' }
    },
    {
      // Fallback: trang không tồn tại → về Home
      path: '/:pathMatch(.*)*',
      redirect: '/'
    }
  ],
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition;
    if (to.hash) return { el: to.hash, behavior: 'smooth' };
    return { top: 0, behavior: 'smooth' };
  }
})

// ✅ Navigation Guard — Kiểm tra quyền truy cập từng route
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  // Route cần đăng nhập nhưng chưa login
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return next({ name: 'login', query: { redirect: to.fullPath } })
  }

  // Route chỉ dành Admin nhưng không phải ADMIN
  if (to.meta.requiresAdmin && authStore.user?.role !== 'ADMIN') {
    return next({ name: 'home' })
  }

  // Route dành cho Staff/Admin nhưng không có quyền
  if (to.meta.requiresStaff && !['ADMIN', 'STAFF'].includes(authStore.user?.role)) {
    return next({ name: 'home' })
  }

  // Đã đăng nhập mà vào trang login/register → về Home
  if ((to.name === 'login' || to.name === 'register') && authStore.isAuthenticated) {
    return next({ name: 'home' })
  }

  // Cập nhật Tiêu đề trang
  const baseTitle = 'POLY CAFE';
  document.title = to.meta.title ? `${to.meta.title} | ${baseTitle}` : baseTitle;

  next()
})

export default router
