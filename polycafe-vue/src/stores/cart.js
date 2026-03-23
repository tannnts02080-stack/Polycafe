import { defineStore } from 'pinia';
import { ref, computed } from 'vue';

export const useCartStore = defineStore('cart', () => {
    let initialCart = [];
    try {
        const cartStr = localStorage.getItem('cart');
        if (cartStr && cartStr !== "undefined") {
            initialCart = JSON.parse(cartStr);
        }
    } catch (e) {
        console.error("Invalid cart in localStorage", e);
        localStorage.removeItem('cart');
    }
    const items = ref(initialCart);

    // Lưu cart vào localStorage mỗi khi thay đổi
    const saveToStorage = () => {
        localStorage.setItem('cart', JSON.stringify(items.value));
    };

    // Getters
    const totalItems = computed(() => items.value.reduce((sum, i) => sum + i.quantity, 0));
    const totalPrice = computed(() => items.value.reduce((sum, i) => sum + i.price * i.quantity, 0));

    // Actions
    const addItem = (product) => {
        const existing = items.value.find(i => i.id === product.id);
        if (existing) {
            existing.quantity = Math.min(existing.quantity + 1, product.stockQuantity);
        } else {
            items.value.push({
                id: product.id,
                name: product.name,
                price: product.price,
                imageUrl: product.imageUrl,
                stockQuantity: product.stockQuantity,
                quantity: 1
            });
        }
        saveToStorage();
    };

    const removeItem = (productId) => {
        items.value = items.value.filter(i => i.id !== productId);
        saveToStorage();
    };

    const updateQty = (productId, qty) => {
        const item = items.value.find(i => i.id === productId);
        if (item) {
            if (qty <= 0) removeItem(productId);
            else item.quantity = Math.min(qty, item.stockQuantity);
            saveToStorage();
        }
    };

    const clearCart = () => {
        items.value = [];
        localStorage.removeItem('cart');
    };

    return { items, totalItems, totalPrice, addItem, removeItem, updateQty, clearCart };
});
