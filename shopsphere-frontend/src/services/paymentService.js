
const PAYMENT_API_URL = 'http://localhost:8082/api';

// Handle backend responses and errors.
async function handleResponse(response) {

    const contentType =
        response.headers.get('content-type') || '';

    let data;

    if (contentType.includes('application/json')) {
        data = await response.json();
    } else {
        data = await response.text();
    }

    if (!response.ok) {

        const message =
            typeof data === 'string'
                ? data
                : data?.message ||
                data?.detail ||
                data?.error ||
                `Request failed: ${response.status}`;

        throw new Error(message);
    }

    return data;
}

// Common function for Payment Service API requests.
async function apiRequest(endpoint, options = {}) {

    const response = await fetch(
        `${PAYMENT_API_URL}${endpoint}`,
        {
            ...options,

            headers: {
                ...(options.body
                    ? { 'Content-Type': 'application/json' }
                    : {}),

                ...options.headers
            }
        }
    );

    return handleResponse(response);
}

// Create a payment for an existing order.
export function createPayment(
    paymentRequest,
    accessToken,
    tokenType = 'Bearer'
) {

    return apiRequest('/payments', {
        method: 'POST',

        headers: {
            Authorization: `${tokenType} ${accessToken}`
        },

        body: JSON.stringify(paymentRequest)
    });
}

// Retrieve Razorpay checkout details.
export function getCheckoutDetails(
    paymentId,
    accessToken,
    tokenType = 'Bearer'
) {

    return apiRequest(`/payments/${paymentId}/checkout`, {
        method: 'GET',

        headers: {
            Authorization: `${tokenType} ${accessToken}`
        }
    });
}

// Verify Razorpay payment signature.
export function verifyPayment(
    verificationRequest,
    accessToken,
    tokenType = 'Bearer'
) {

    return apiRequest('/payments/verify', {
        method: 'POST',

        headers: {
            Authorization: `${tokenType} ${accessToken}`
        },

        body: JSON.stringify(verificationRequest)
    });
}

// Retrieve payment details.
export function getPaymentById(
    paymentId,
    accessToken,
    tokenType = 'Bearer'
) {

    return apiRequest(`/payments/${paymentId}`, {
        method: 'GET',

        headers: {
            Authorization: `${tokenType} ${accessToken}`
        }
    });
}
