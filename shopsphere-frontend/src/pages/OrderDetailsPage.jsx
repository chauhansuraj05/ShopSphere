
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router';
import { useAuth } from '../context/AuthContext';

import { getOrderById } from '../services/orderService';

import {
    createPayment,
    getCheckoutDetails,
    verifyPayment
} from '../services/paymentService';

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

// Load Razorpay Checkout script dynamically.
function loadRazorpayScript() {
    return new Promise((resolve) => {
        if (window.Razorpay) {
            resolve(true);
            return;
        }

        const script = document.createElement('script');

        script.src = 'https://checkout.razorpay.com/v1/checkout.js';

        script.onload = () => resolve(true);
        script.onerror = () => resolve(false);

        document.body.appendChild(script);
    });
}

function OrderDetailsPage() {

    const { orderId } = useParams();

    const {
        accessToken,
        tokenType,
        isAuthenticated,
        isLoading: authLoading
    } = useAuth();

    const [order, setOrder] = useState(null);
    const [loading, setLoading] = useState(true);
    const [paying, setPaying] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    const [paymentMethod, setPaymentMethod] = useState('UPI');
    const [paymentApp, setPaymentApp] = useState('GOOGLE_PAY');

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

                const orderData = await getOrderById(
                    orderId,
                    accessToken,
                    tokenType
                );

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

    }, [
        orderId,
        accessToken,
        tokenType,
        isAuthenticated,
        authLoading
    ]);

    // Create payment and open Razorpay Checkout.
    async function handlePayment() {

        try {

            setPaying(true);
            setError('');
            setMessage('');

            if (order.status !== 'CONFIRMED') {
                throw new Error(
                    'Only confirmed orders can be paid.'
                );
            }

            const scriptLoaded = await loadRazorpayScript();

            if (!scriptLoaded) {
                throw new Error(
                    'Unable to load Razorpay Checkout. Check your internet connection.'
                );
            }

            // Step 1: Create payment in ShopSphere.
            const payment = await createPayment(
                {
                    orderId: Number(order.id),
                    method: paymentMethod,
                    paymentApp:
                        paymentMethod === 'UPI'
                            ? paymentApp
                            : null,
                    idempotencyKey: crypto.randomUUID()
                },
                accessToken,
                tokenType
            );

            // Step 2: Retrieve Razorpay checkout details.
            const checkout = await getCheckoutDetails(
                payment.id,
                accessToken,
                tokenType
            );

            // Step 3: Configure Razorpay Checkout.
            const options = {

                key: checkout.razorpayKeyId,

                amount: checkout.amount,

                currency: checkout.currency,

                name: checkout.name,

                description: checkout.description,

                order_id: checkout.razorpayOrderId,

                handler: async function (response) {

                    try {

                        // Step 4: Verify payment on the backend.
                        await verifyPayment(
                            {
                                razorpayOrderId:
                                response.razorpay_order_id,

                                razorpayPaymentId:
                                response.razorpay_payment_id,

                                razorpaySignature:
                                response.razorpay_signature
                            },
                            accessToken,
                            tokenType
                        );

                        // Step 5: Refresh order details.
                        const updatedOrder = await getOrderById(
                            orderId,
                            accessToken,
                            tokenType
                        );

                        setOrder(updatedOrder);

                        setMessage(
                            'Payment successful! Your order is now updated.'
                        );

                    } catch (err) {

                        setError(
                            err.message ||
                            'Payment verification failed.'
                        );
                    }
                },

                modal: {
                    ondismiss: function () {
                        setMessage(
                            'Payment window closed. Your order has not been marked as paid.'
                        );
                    }
                },

                theme: {
                    color: '#2563eb'
                }
            };

            const razorpay = new window.Razorpay(options);

            razorpay.on('payment.failed', function (response) {

                setError(
                    response.error?.description ||
                    'Payment failed. Please try again.'
                );
            });

            razorpay.open();

        } catch (err) {

            setError(
                err.message || 'Unable to start payment.'
            );

        } finally {

            setPaying(false);
        }
    }

    if (authLoading || loading) {
        return (
            <main className="order-details-page">
                <p>Loading order details...</p>
            </main>
        );
    }

    if (error && !order) {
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

            {error && (
                <p className="order-error">{error}</p>
            )}

            {message && (
                <p>{message}</p>
            )}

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

            {order.status === 'CONFIRMED' && (

                <section className="payment-section">

                    <h2>Payment</h2>

                    <label htmlFor="paymentMethod">
                        Payment Method
                    </label>

                    <select
                        id="paymentMethod"
                        value={paymentMethod}
                        onChange={(event) => setPaymentMethod(event.target.value)}
                        disabled={paying}
                    >
                        <option value="UPI">UPI</option>
                        <option value="CARD">Card</option>
                        <option value="NET_BANKING">Net Banking</option>
                    </select>

                    {paymentMethod === 'UPI' && (

                        <>
                            <label htmlFor="paymentApp">
                                UPI Application
                            </label>

                            <select
                                id="paymentApp"
                                value={paymentApp}
                                onChange={(event) => setPaymentApp(event.target.value)}
                                disabled={paying}
                            >
                                <option value="GOOGLE_PAY">Google Pay</option>
                                <option value="PAYTM">Paytm</option>
                                <option value="OTHER_UPI">Other UPI</option>
                            </select>
                        </>

                    )}

                    <button
                        type="button"
                        onClick={handlePayment}
                        disabled={paying}
                    >
                        {paying ? 'Processing...' : 'Pay Now'}
                    </button>

                </section>

            )}

            {order.status === 'PAID' && (
                <p>Payment completed successfully.</p>
            )}

            <Link className="back-to-orders" to="/orders">
                Back to My Orders
            </Link>

        </main>
    );
}

export default OrderDetailsPage;
