
import { useEffect, useState } from 'react';

import {
    Routes,
    Route,
    useNavigate
} from 'react-router';

import ShopHeader from './components/ShopHeader';
import Cart from './components/Cart';
import ProtectedRoute from './components/ProtectedRoute';

import HomePage from './pages/HomePage';
import ProductsPage from './pages/ProductsPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import ProfilePage from './pages/ProfilePage';
import OrdersPage from './pages/OrdersPage';
import NotFoundPage from './pages/NotFoundPage';
import OrderDetailsPage from './pages/OrderDetailsPage';

import { useAuth } from './context/AuthContext';
import { createOrder } from './services/orderService';

import './App.css';

function App() {
    const navigate = useNavigate();

    const {
        user,
        accessToken,
        tokenType,
        isAuthenticated
    } = useAuth();

    const [products, setProducts] = useState([]);

    const [cartItems, setCartItems] = useState(() => {
        try {
            const savedCart = localStorage.getItem('shopsphere-cart');

            if (!savedCart) return [];

            const parsedCart = JSON.parse(savedCart);

            return Array.isArray(parsedCart) ? parsedCart : [];
        } catch (error) {
            console.error('Unable to load saved cart:', error);
            return [];
        }
    });

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    const [placingOrder, setPlacingOrder] = useState(false);
    const [orderError, setOrderError] = useState('');

    // Fetch products through the API Gateway.
    useEffect(() => {
        async function fetchProducts() {
            try {
                setLoading(true);
                setError('');

                const response = await fetch('/api/products');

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
                    throw new Error('Unexpected product response format');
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

    // Save cart whenever cartItems changes.
    useEffect(() => {
        localStorage.setItem(
            'shopsphere-cart',
            JSON.stringify(cartItems)
        );
    }, [cartItems]);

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

    function removeFromCart(productId) {
        setCartItems((currentItems) =>
            currentItems.filter((item) => item.id !== productId)
        );
    }

    const cartCount = cartItems.reduce(
        (total, item) => total + item.quantity,
        0
    );

    const cartTotal = cartItems.reduce(
        (total, item) =>
            total + Number(item.price) * item.quantity,
        0
    );

    async function handlePlaceOrder() {
        setOrderError('');

        if (!isAuthenticated || !user?.id || !accessToken) {
            navigate('/login', {
                state: {
                    notice: 'Please login before placing an order.'
                }
            });

            return;
        }

        if (cartItems.length === 0) {
            setOrderError('Your shopping cart is empty.');
            return;
        }

        setPlacingOrder(true);

        try {
            const orderRequest = {
                customerId: user.id,
                items: cartItems.map((item) => ({
                    productId: item.id,
                    quantity: item.quantity
                }))
            };

            console.log('Creating ShopSphere order...');

            const createdOrder = await createOrder(
                orderRequest,
                accessToken,
                tokenType || 'Bearer'
            );

            console.log('Order created:', createdOrder);

            setCartItems([]);

            navigate('/orders', {
                state: {
                    newOrderId: createdOrder.id
                }
            });
        } catch (error) {
            console.error('Order creation failed:', error);

            setOrderError(
                error.message || 'Unable to place order.'
            );
        } finally {
            setPlacingOrder(false);
        }
    }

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
                        <ProtectedRoute>
                            <main className="main-content">
                                <h1>Your Shopping Cart</h1>

                                <Cart
                                    cartItems={cartItems}
                                    cartCount={cartCount}
                                    cartTotal={cartTotal}
                                    onChangeQuantity={changeCartQuantity}
                                    onRemove={removeFromCart}
                                    onPlaceOrder={handlePlaceOrder}
                                    placingOrder={placingOrder}
                                    orderError={orderError}
                                />
                            </main>
                        </ProtectedRoute>
                    }
                />

                <Route
                    path="/login"
                    element={<LoginPage />}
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

                <Route
                    path="/orders"
                    element={
                        <ProtectedRoute>
                            <OrdersPage />
                        </ProtectedRoute>
                    }
                />

                <Route
                    path="/orders/:orderId"
                    element={
                        <ProtectedRoute>
                            <OrderDetailsPage />
                        </ProtectedRoute>
                    }
                />

                <Route
                    path="*"
                    element={<NotFoundPage />}
                />
            </Routes>
        </>
    );
}

export default App;
