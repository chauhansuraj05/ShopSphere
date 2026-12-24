
import { useEffect, useState } from 'react';

import {
    Routes,
    Route
} from 'react-router';

import ShopHeader from './components/ShopHeader';
import Cart from './components/Cart';

import HomePage from './pages/HomePage';
import ProductsPage from './pages/ProductsPage';
import LoginPage from './pages/LoginPage';
import NotFoundPage from './pages/NotFoundPage';
import RegisterPage from './pages/RegisterPage';
import ProtectedRoute from './components/ProtectedRoute';
import ProfilePage from './pages/ProfilePage';

import './App.css';

function App() {

    // Product data received from Spring Boot.
    const [products, setProducts] = useState([]);

    // Load previously saved shopping cart.
    const [cartItems, setCartItems] = useState(() => {

        try {
            const savedCart = localStorage.getItem('shopsphere-cart');

            if (!savedCart) {
                return [];
            }

            const parsedCart = JSON.parse(savedCart);

            return Array.isArray(parsedCart) ? parsedCart : [];

        } catch (error) {
            console.error('Unable to load saved cart:', error);
            return [];
        }
    });

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    // Fetch products from Product Service.
    useEffect(() => {

        async function fetchProducts() {

            try {
                setLoading(true);
                setError('');

                const response = await fetch(
                    'http://localhost:8083/products'
                );

                if (!response.ok) {
                    throw new Error(
                        `API request failed: ${response.status}`
                    );
                }

                const data = await response.json();

                const productList = Array.isArray(data)
                    ? data
                    : data.content;

                if (!Array.isArray(productList)) {
                    throw new Error(
                        'Unexpected product response format'
                    );
                }

                setProducts(productList);

            } catch (error) {
                console.error('Product API error:', error);
                setError(error.message);

            } finally {
                setLoading(false);
            }
        }

        fetchProducts();

    }, []);

    // Save cart whenever it changes.
    useEffect(() => {

        localStorage.setItem(
            'shopsphere-cart',
            JSON.stringify(cartItems)
        );

    }, [cartItems]);

    // Add a product or increase quantity.
    function handleAddToCart(product) {

        if (
            product.status !== 'ACTIVE' ||
            product.stockQuantity <= 0
        ) {
            return;
        }

        setCartItems((currentItems) => {

            const existingItem = currentItems.find(
                (item) => item.id === product.id
            );

            if (existingItem) {

                if (existingItem.quantity >= product.stockQuantity) {
                    return currentItems;
                }

                return currentItems.map((item) =>
                    item.id === product.id
                        ? {
                            ...item,
                            quantity: item.quantity + 1
                        }
                        : item
                );
            }

            return [
                ...currentItems,
                {
                    ...product,
                    quantity: 1
                }
            ];
        });
    }

    // Change product quantity.
    function changeCartQuantity(productId, change) {

        setCartItems((currentItems) =>
            currentItems.map((item) => {

                if (item.id !== productId) {
                    return item;
                }

                const newQuantity = Math.max(
                    1,
                    Math.min(
                        item.stockQuantity,
                        item.quantity + change
                    )
                );

                return {
                    ...item,
                    quantity: newQuantity
                };
            })
        );
    }

    // Remove product from cart.
    function removeFromCart(productId) {

        setCartItems((currentItems) =>
            currentItems.filter(
                (item) => item.id !== productId
            )
        );
    }

    // Calculate cart count.
    const cartCount = cartItems.reduce(
        (total, item) => total + item.quantity,
        0
    );

    // Calculate cart total.
    const cartTotal = cartItems.reduce(
        (total, item) =>
            total + Number(item.price) * item.quantity,
        0
    );

    return (
        <>
            <ShopHeader cartCount={cartCount} />

            <Routes>

                <Route
                    path="/"
                    element={<HomePage />}
                />

                <Route
                    path="/products"
                    element={
                        <ProductsPage
                            products={products}
                            loading={loading}
                            error={error}
                            onAddToCart={handleAddToCart}
                        />
                    }
                />

                <Route
                    path="/cart"
                    element={
                        <main className="main-content">

                            <h1>Your Shopping Cart</h1>

                            <Cart
                                cartItems={cartItems}
                                cartCount={cartCount}
                                cartTotal={cartTotal}
                                onChangeQuantity={changeCartQuantity}
                                onRemove={removeFromCart}
                            />

                        </main>
                    }
                />

                <Route
                    path="/login"
                    element={<LoginPage />}
                />

                <Route
                    path="*"
                    element={<NotFoundPage />}
                />

                <Route
                    path="/register"
                    element={<RegisterPage />}
                />

                <Route
                    path="/profile"
                    element={
                        <ProtectedRoute>
                            <ProfilePage />
                        </ProtectedRoute>
                    }
                />

            </Routes>
        </>
    );
}

export default App;
