<template>
  <div class="flex flex-col min-h-screen bg-[#111111] text-white overflow-x-clip font-sans antialiased">
    <Header />
    
    <main class="flex-grow">
      <!-- Đây là nơi các View (Home, Login, Cart) sẽ được render -->
      <RouterView />
    </main>
    
    <Footer />
  </div>
</template>

<script setup>
import { RouterView } from 'vue-router'
import Header from './components/common/Header.vue'
import Footer from './components/common/Footer.vue'
</script>

<style>
/* CSS toàn cục có thể để ở main.css */
</style>
