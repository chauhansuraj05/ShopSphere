
const AUTH_API_URL = 'http://localhost:8082/api';

// Read JSON or text responses and handle backend errors.
async function handleResponse(response) {

    const contentType = response.headers.get('content-type') || '';

    let data = null;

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
                data?.title ||
                `Request failed with status ${response.status}`;

        throw new Error(message);
    }

    return data;
}

// Common function for sending API requests.
async function apiRequest(endpoint, options = {}) {

    const response = await fetch(`${AUTH_API_URL}${endpoint}`, {

        ...options,

        headers: {
            ...(options.body
                ? { 'Content-Type': 'application/json' }
                : {}),

            ...options.headers
        }
    });

    return handleResponse(response);
}

// Register a new customer.
export function registerUser(userData) {

    return apiRequest('/auth/register', {
        method: 'POST',
        body: JSON.stringify(userData)
    });
}

// Login existing customer.
export function loginUser(credentials) {

    return apiRequest('/auth/login', {
        method: 'POST',
        body: JSON.stringify(credentials)
    });
}

// Retrieve current authenticated customer.
export function getCurrentUser(accessToken, tokenType = 'Bearer') {

    return apiRequest('/auth/me', {
        method: 'GET',

        headers: {
            Authorization: `${tokenType} ${accessToken}`
        }
    });
}

// Obtain new tokens using the refresh token.
export function refreshAuthTokens(refreshToken) {

    return apiRequest('/auth/refresh', {
        method: 'POST',
        body: JSON.stringify({ refreshToken })
    });
}

// Logout using the existing refresh token.
export function logoutUser(
    refreshToken,
    accessToken,
    tokenType = 'Bearer'
) {

    return apiRequest('/auth/logout', {
        method: 'POST',

        headers: {
            Authorization: `${tokenType} ${accessToken}`
        },

        body: JSON.stringify({ refreshToken })
    });
}
