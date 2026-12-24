import { useEffect, useState } from 'react';
import { Link } from 'react-router';

import { getCustomerOrders } from '../services/orderService';
import { useAuth } from '../context/AuthContext';

function OrdersPage() {
    const { user, accessToken, tokenType } = useAuth();

    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        let cancelled = false;

        async function fetchOrders() {
            try {
                setLoading(true);
                setError('');

                const data = await getCustomerOrders(
                    user.id,
                    accessToken,
                    tokenType || 'Bearer'
                );

                if (!cancelled) {
                    setOrders(data);
                }
            } catch (error) {
                if (!cancelled) {
                    setError(error.message || 'Unable to load your orders.');
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }

        if (user?.id && accessToken) {
            fetchOrders();
        } else {
            setLoading(false);
        }

        return () => {
            cancelled = true;
        };
    }, [user?.id, accessToken, tokenType]);

    if (loading) {
        return (
            <main className="main-content">
                <p>Loading your orders...</p>
            </main>
        );
    }

    return (
        <main className="main-content">
            <h1>My Orders</h1>

            {error && (
                <p className="form-message error">
                    {error}
                </p>
            )}

            {!error && orders.length === 0 && (
                <p>You haven't placed any orders yet.</p>
            )}

            {!error && orders.map((order) => (
                <div className="order-card" key={order.id}>

                    <div className="order-heading">
                        <h2>Order #{order.id}</h2>
                        <span>{order.status}</span>
                    </div>

                    <p>
                        Order Date:{' '}
                        {new Date(order.createdAt).toLocaleString('en-IN')}
                    </p>

                    {order.items?.map((item) => (
                        <div
                            className="order-item"
                            key={item.productId}
                        >
                            <span>
                                {item.productName} × {item.quantity}
                            </span>

                            <span>
                                ₹{Number(item.subtotal).toLocaleString('en-IN')}
                            </span>
                        </div>
                    ))}

                    <h3>
                        Total: ₹
                        {Number(order.totalAmount).toLocaleString('en-IN')}
                    </h3>

                    {/* Navigate to the selected order's details */}
                    <Link
                        to={`/orders/${order.id}`}
                        className="view-order-link"
                    >
                        View Details →
                    </Link>

                </div>
            ))}
        </main>
    );
}

export default OrdersPage;