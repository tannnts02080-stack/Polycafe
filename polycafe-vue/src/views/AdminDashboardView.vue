<template>
  <main class="min-h-screen bg-[#111111] py-10 px-4">
    <div class="max-w-7xl mx-auto">
      
      <!-- Header -->
      <div class="mb-10 text-center md:text-left">
        <h1 class="text-4xl font-black text-white flex items-center gap-4 justify-center md:justify-start">
          <i class="fa-solid fa-chart-pie text-[#ff8c00]"></i> Dashboard Hệ Thống
        </h1>
        <p class="text-gray-500 mt-2">Tổng quan hoạt động kinh doanh của POLY CAFE</p>
      </div>

      <!-- Quick Actions (New) -->
      <div class="flex flex-wrap gap-4 mb-10">
        <router-link to="/admin/users" class="bg-blue-500/10 border border-blue-500/20 text-blue-400 px-6 py-3 rounded-2xl text-sm font-bold hover:bg-blue-500 hover:text-white transition-all flex items-center gap-2">
          <i class="fa-solid fa-users-gear"></i> Quản lý Nhân sự & Thành viên
        </router-link>
        <router-link to="/admin/vouchers" class="bg-purple-500/10 border border-purple-500/20 text-purple-400 px-6 py-3 rounded-2xl text-sm font-bold hover:bg-purple-500 hover:text-white transition-all flex items-center gap-2">
          <i class="fa-solid fa-ticket"></i> Quản lý Voucher
        </router-link>
      </div>

      <!-- Stats Cards -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-10">
        <div v-for="stat in statsCards" :key="stat.label" 
             class="bg-[#1a1a1a] border border-gray-800 p-6 rounded-3xl hover:border-[#ff8c00]/30 transition-all">
          <div class="flex items-center justify-between mb-4">
            <div class="w-12 h-12 rounded-2xl flex items-center justify-center text-xl" :class="stat.color">
              <i :class="stat.icon"></i>
            </div>
          </div>
          <p class="text-gray-500 text-sm font-medium">{{ stat.label }}</p>
          <h2 class="text-2xl font-black text-white mt-1">{{ stat.value }}</h2>
        </div>
      </div>

      <!-- Charts Section -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <!-- Doanh thu 7 ngày -->
        <div class="lg:col-span-2 bg-[#1a1a1a] border border-gray-800 p-6 rounded-3xl">
          <h3 class="text-white font-bold mb-6 flex items-center gap-2">
            <i class="fa-solid fa-chart-line text-[#ff8c00]"></i> Doanh thu 7 ngày gần nhất
          </h3>
          <div class="h-[300px]">
            <Line v-if="chartData.labels.length" :data="chartData" :options="chartOptions" />
            <div v-else class="h-full flex items-center justify-center text-gray-600">
               Đang tải dữ liệu...
            </div>
          </div>
        </div>

        <!-- Trạng thái đơn hàng (Mô phỏng) -->
        <div class="bg-[#1a1a1a] border border-gray-800 p-6 rounded-3xl">
          <h3 class="text-white font-bold mb-6 flex items-center gap-2">
             Tỉ lệ đơn hàng
          </h3>
          <div class="h-[250px] flex items-center justify-center">
             <i class="fa-solid fa-circle-nodes text-5xl text-gray-800"></i>
             <p class="ml-4 text-gray-500 text-sm italic">Tính năng <br>đang phát triển</p>
          </div>
        </div>
      </div>

    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js';
import { Line } from 'vue-chartjs';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

const stats = ref({
  totalRevenue: 0,
  totalOrders: 0,
  totalUsers: 0,
  totalProducts: 0,
  revenueChart: []
});

const fetchStats = async () => {
  try {
    const res = await api.get('/admin/dashboard/stats');
    if (res.data.success) {
      stats.value = res.data.data;
    }
  } catch (err) {
    console.error("Lỗi tải dashboard:", err);
  }
};

const formatPrice = (p) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0);

const statsCards = computed(() => [
  { label: 'Tổng doanh thu', value: formatPrice(stats.value.totalRevenue), icon: 'fa-solid fa-wallet', color: 'bg-green-500/10 text-green-500' },
  { label: 'Số đơn hàng', value: stats.value.totalOrders, icon: 'fa-solid fa-cart-shopping', color: 'bg-[#ff8c00]/10 text-[#ff8c00]' },
  { label: 'Khách hàng', value: stats.value.totalUsers, icon: 'fa-solid fa-users', color: 'bg-blue-500/10 text-blue-500' },
  { label: 'Sản phẩm', value: stats.value.totalProducts, icon: 'fa-solid fa-mug-hot', color: 'bg-purple-500/10 text-purple-500' }
]);

const chartData = computed(() => ({
  labels: stats.value.revenueChart.map(i => {
    const date = new Date(i.date);
    return `${date.getDate()}/${date.getMonth() + 1}`;
  }),
  datasets: [
    {
      label: 'Doanh thu',
      backgroundColor: 'rgba(255, 140, 0, 0.1)',
      borderColor: '#ff8c00',
      pointBackgroundColor: '#ff8c00',
      data: stats.value.revenueChart.map(i => i.amount),
      fill: true,
      tension: 0.4
    }
  ]
}));

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { display: false },
    tooltip: {
      callbacks: {
        label: (context) => `Doanh thu: ${formatPrice(context.parsed.y)}`
      }
    }
  },
  scales: {
    y: {
      grid: { color: 'rgba(255,255,255,0.05)' },
      ticks: { color: '#666', font: { size: 10 } }
    },
    x: {
      grid: { display: false },
      ticks: { color: '#666', font: { size: 10 } }
    }
  }
};

onMounted(fetchStats);
</script>
