// Spring Boot Backend Base URL
const API_BASE_URL = "http://localhost:8080/api";


// Common API Request Function
async function apiRequest(endpoint, options = {}) {

    const headers = {
        ...options.headers
    };

    // FormData must not use application/json Content-Type.
    // Browser will automatically set multipart/form-data boundary.
    if (!(options.body instanceof FormData) && !headers["Content-Type"]) {
        headers["Content-Type"] = "application/json";
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers
    });

    if (!response.ok) {
        const errorMessage = await response.text();

        throw new Error(
            errorMessage || `Request failed: ${response.status}`
        );
    }

    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get("content-type");

    if (contentType && contentType.includes("application/json")) {
        return await response.json();
    }

    return await response.text();
}



// ==============================
// AUTHENTICATION FUNCTIONS
// ==============================

// Save Login Information
function saveAuthData(data) {

    localStorage.setItem("accessToken", data.accessToken);

    localStorage.setItem("authUser", JSON.stringify({
        userId: data.userId,
        username: data.username,
        email: data.email,
        fullName: data.fullName,
        role: data.role
    }));

    if (data.expiresIn) {
        localStorage.setItem(
            "tokenExpiresAt",
            String(Date.now() + Number(data.expiresIn) * 1000)
        );
    }
}


// Get JWT Token
function getToken() {
    return localStorage.getItem("accessToken");
}


// Get Logged-in User
function getCurrentUser() {
    const user = localStorage.getItem("authUser");
    return user ? JSON.parse(user) : null;
}


// Logout
function logout() {

    localStorage.removeItem("accessToken");
    localStorage.removeItem("authUser");
    localStorage.removeItem("tokenExpiresAt");

    window.location.href = "login.html";
}


// Check Authentication
function requireLogin() {

    const token = getToken();

    const expiresAt = Number(
        localStorage.getItem("tokenExpiresAt")
    );

    if (!token || (expiresAt && Date.now() >= expiresAt)) {
        logout();
        return false;
    }

    return true;
}


// Authenticated API Request
async function authenticatedRequest(endpoint, options = {}) {

    const token = getToken();

    if (!token) {
        throw new Error("Please login first.");
    }

    return apiRequest(endpoint, {
        ...options,
        headers: {
            ...options.headers,
            Authorization: `Bearer ${token}`
        }
    });
}