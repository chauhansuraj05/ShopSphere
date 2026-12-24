import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router';
import { useAuth } from '../context/AuthContext';
import { getOrderById } from '../services/orderService';
import './OrderDetailsPage.css';

function formatCurrency(amount) {
    return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
    }).format(Number(amount ?? 0));
}

function formatDate(dateValue) {
    if (!dateValue) return 'Not available';

    const date = new Date(dateValue);

    if (Number.isNaN(date.getTime())) {
        return 'Not available';
    }

    return date.toLocaleString('en-IN');
}

function OrderDetailsPage() {
    const { orderId } = useParams();
    const { accessToken, isAuthenticated, isLoading: authLoading } = useAuth();

    const [order, setOrder] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        if (authLoading) return;

        if (!isAuthenticated || !accessToken) {
            setError('Please login to view this order.');
            setLoading(false);
            return;
        }

        let isCurrent = true;

        async function loadOrder() {
            try {
                setLoading(true);
                setError('');

                const orderData = await getOrderById(orderId, accessToken);

                if (isCurrent) {
                    setOrder(orderData);
                }
            } catch (err) {
                if (isCurrent) {
                    setError(err.message || 'Unable to load order details.');
                }
            } finally {
                if (isCurrent) {
                    setLoading(false);
                }
            }
        }

        loadOrder();

        return () => {
            isCurrent = false;
        };
    }, [orderId, accessToken, isAuthenticated, authLoading]);

    if (authLoading || loading) {
        return <main className="order-details-page"><p>Loading order details...</p></main>;
    }

    if (error) {
        return (
            <main className="order-details-page">
                <p className="order-error">{error}</p>
                <Link to="/orders">Back to My Orders</Link>
            </main>
        );
    }

    if (!order) {
        return (
            <main className="order-details-page">
                <p>Order not found.</p>
                <Link to="/orders">Back to My Orders</Link>
            </main>
        );
    }

    return (
        <main className="order-details-page">
            <div className="order-details-heading">
                <div>
                    <h1>Order Details</h1>
                    <p>Order #{order.id}</p>
                </div>

                <span className={`order-status status-${String(order.status).toLowerCase()}`}>
          {order.status}
        </span>
            </div>

            <section className="order-information">
                <div>
                    <strong>Order ID</strong>
                    <p>#{order.id}</p>
                </div>

                <div>
                    <strong>Order Date</strong>
                    <p>{formatDate(order.createdAt)}</p>
                </div>

                <div>
                    <strong>Customer ID</strong>
                    <p>{order.customerId}</p>
                </div>

                <div>
                    <strong>Order Status</strong>
                    <p>{order.status}</p>
                </div>
            </section>

            <section className="order-items-section">
                <h2>Ordered Products</h2>

                <div className="order-items-list">
                    {(order.items || []).map((item) => (
                        <article className="order-item" key={item.productId}>
                            <div>
                                <h3>{item.productName}</h3>
                                <p>Product ID: {item.productId}</p>
                                <p>Quantity: {item.quantity}</p>
                            </div>

                            <div className="order-item-pricing">
                                <p>Unit price: {formatCurrency(item.unitPrice)}</p>
                                <strong>{formatCurrency(item.subtotal)}</strong>
                            </div>
                        </article>
                    ))}
                </div>
            </section>

            <section className="order-total">
                <span>Total Amount</span>
                <strong>{formatCurrency(order.totalAmount)}</strong>
            </section>

            <Link className="back-to-orders" to="/orders">
                Back to My Orders
            </Link>
        </main>
    );
}

export default OrderDetailsPage;