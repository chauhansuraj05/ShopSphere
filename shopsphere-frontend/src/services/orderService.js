
const API_BASE_URL = 'http://localhost:8082/api';

// Read backend response and handle errors.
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

// Create a customer order.
export async function createOrder(
    orderRequest,
    accessToken,
    tokenType = 'Bearer'
) {

    const response = await fetch(
        `${API_BASE_URL}/orders`,
        {
            method: 'POST',

            headers: {
                'Content-Type': 'application/json',
                Authorization: `${tokenType} ${accessToken}`
            },

            body: JSON.stringify(orderRequest)
        }
    );

    return handleResponse(response);
}

// Retrieve all orders belonging to a customer.
export async function getCustomerOrders(
    customerId,
    accessToken,
    tokenType = 'Bearer'
) {

    const response = await fetch(
        `${API_BASE_URL}/orders/customer/${customerId}`,
        {
            method: 'GET',

            headers: {
                Authorization: `${tokenType} ${accessToken}`
            }
        }
    );

    return handleResponse(response);
}

// Retrieve a particular order.
export async function getOrderById(
    orderId,
    accessToken,
    tokenType = 'Bearer'
) {

    const response = await fetch(
        `${API_BASE_URL}/orders/${orderId}`,
        {
            method: 'GET',

            headers: {
                Authorization: `${tokenType} ${accessToken}`
            }
        }
    );

    return handleResponse(response);
}
