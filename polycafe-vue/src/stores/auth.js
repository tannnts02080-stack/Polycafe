import { defineStore } from 'pinia';
import api from '../services/api';
import router from '../router';

export const useAuthStore = defineStore('auth', {
    state: () => {
        let user = null;
        try {
            const userStr = localStorage.getItem('user');
            if (userStr && userStr !== "undefined") {
                user = JSON.parse(userStr);
            }
        } catch (e) {
            console.error("Invalid user in localStorage", e);
            localStorage.removeItem('user');
        }
        return {
            user: user,
            token: localStorage.getItem('token') || null,
            loading: false,
            error: null
        };
    },

    getters: {
        isAuthenticated: (state) => !!state.token,
    },

    actions: {
        async login(email, password) {
            this.loading = true;
            this.error = null;
            try {
                const response = await api.post('/auth/login', {
                    email,
                    password
                });

                // Kiểm tra cấu trúc API trả về từ Spring Boot
                if (response.data.success && response.data.data.token) {
                    this.token = response.data.data.token;
                    this.user = {
                        email: response.data.data.email,
                        id: response.data.data.id || 1,
                        name: response.data.data.fullName || response.data.data.name || response.data.data.email,
                        role: response.data.data.role || "USER",
                        avatarUrl: response.data.data.avatarUrl || null
                    };
                    
                    localStorage.setItem('token', this.token);
                    localStorage.setItem('user', JSON.stringify(this.user));
                    localStorage.removeItem('cart'); // Xóa giỏ hàng cũ khi đăng nhập tài khoản mới
                    
                    return true;
                } else {
                    this.error = "Đăng nhập thất bại. Thông tin không chính xác.";
                    return false;
                }
            } catch (err) {
                console.error("Login Error:", err);
                this.error = err.response?.data?.message || err.message || "Không thể kết nối máy chủ";
                return false;
            } finally {
                this.loading = false;
            }
        },

        logout() {
            this.token = null;
            this.user = null;
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            localStorage.removeItem('cart');  // Xóa giỏ hàng khi đăng xuất
            router.push('/');
        }
    }
});
