/**
 * ============================================================
 * CENTRALIZED API LAYER — All backend communication
 * ============================================================
 */

const BASE_URL = '/AirlineBooking/api';

// ---- Flight Endpoints ----

async function fetchFlights(params = {}) {
    const query = new URLSearchParams(params).toString();
    const url = query ? `${BASE_URL}/flights?${query}` : `${BASE_URL}/flights`;
    return apiGet(url);
}

async function searchFlights(source, destination) {
    return apiGet(`${BASE_URL}/flights?source=${encodeURIComponent(source)}&destination=${encodeURIComponent(destination)}`);
}

async function fetchAvailableFlights() {
    return apiGet(`${BASE_URL}/flights?available=true`);
}

async function sortFlightsByPrice() {
    return apiGet(`${BASE_URL}/flights?sort=price`);
}

async function fetchFlightById(id) {
    return apiGet(`${BASE_URL}/flights/${encodeURIComponent(id)}`);
}

// ---- Booking Endpoints ----

async function createBooking(data) {
    return apiPost(`${BASE_URL}/bookings`, data);
}

async function cancelBooking(id) {
    return apiPut(`${BASE_URL}/bookings/${encodeURIComponent(id)}/cancel`);
}

async function fetchBookingById(id) {
    return apiGet(`${BASE_URL}/bookings/${encodeURIComponent(id)}`);
}

async function fetchPassengerBookings(passengerId) {
    return apiGet(`${BASE_URL}/bookings?passengerId=${encodeURIComponent(passengerId)}`);
}

async function fetchConfirmedBookings() {
    return apiGet(`${BASE_URL}/bookings?status=CONFIRMED`);
}

// ---- Passenger Endpoints ----

async function registerPassenger(data) {
    return apiPost(`${BASE_URL}/passengers`, data);
}

async function fetchPassengerById(id) {
    return apiGet(`${BASE_URL}/passengers/${encodeURIComponent(id)}`);
}

// ---- Revenue Endpoints ----

async function fetchRevenue() {
    return apiGet(`${BASE_URL}/revenue`);
}

// ============================================================
// Internal HTTP Helpers
// ============================================================

async function apiGet(url) {
    try {
        const response = await fetch(url, {
            method: 'GET',
            headers: { 'Accept': 'application/json' }
        });
        const json = await response.json();
        handleError(response, json);
        return json.data;
    } catch (error) {
        console.error('API GET Error:', url, error);
        throw error;
    }
}

async function apiPost(url, data) {
    try {
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(data)
        });
        const json = await response.json();
        handleError(response, json);
        return json.data;
    } catch (error) {
        console.error('API POST Error:', url, error);
        throw error;
    }
}

async function apiPut(url, data = {}) {
    try {
        const response = await fetch(url, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(data)
        });
        const json = await response.json();
        handleError(response, json);
        return json.data;
    } catch (error) {
        console.error('API PUT Error:', url, error);
        throw error;
    }
}

function handleError(response, json) {
    if (!response.ok || json.status === 'error') {
        const message = json.message || `HTTP ${response.status}: ${response.statusText}`;
        const error = new Error(message);
        error.status = response.status;
        error.serverMessage = json.message;
        throw error;
    }
}

// ============================================================
// Utility: Navbar active link helper
// ============================================================
function setActiveNavLink() {
    const currentPage = window.location.pathname.split('/').pop() || 'index.html';
    document.querySelectorAll('.nav-links a').forEach(link => {
        const href = link.getAttribute('href');
        if (href && href.includes(currentPage)) {
            link.classList.add('active');
        }
    });
}

// ============================================================
// Utility: Mobile hamburger toggle
// ============================================================
function initNavToggle() {
    const toggle = document.getElementById('nav-toggle');
    const links = document.getElementById('nav-links');
    if (toggle && links) {
        toggle.addEventListener('click', () => {
            toggle.classList.toggle('open');
            links.classList.toggle('open');
        });
    }
}

// ============================================================
// Utility: Format helpers
// ============================================================
function formatCurrency(amount) {
    return '₹' + Number(amount).toLocaleString('en-IN', { minimumFractionDigits: 0, maximumFractionDigits: 0 });
}

function formatDateTime(isoString) {
    if (!isoString) return '—';
    const d = new Date(isoString);
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) +
           ' ' + d.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit', hour12: true });
}

function formatTime(isoString) {
    if (!isoString) return '—';
    const d = new Date(isoString);
    return d.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit', hour12: true });
}

function formatDuration(departure, arrival) {
    if (!departure || !arrival) return '—';
    const dep = new Date(departure);
    const arr = new Date(arrival);
    const diff = Math.abs(arr - dep);
    const hours = Math.floor(diff / 3600000);
    const mins = Math.floor((diff % 3600000) / 60000);
    return `${hours}h ${mins}m`;
}

function animateCountUp(element, target, duration = 1500, prefix = '', suffix = '') {
    let start = 0;
    const step = target / (duration / 16);
    function update() {
        start += step;
        if (start >= target) {
            element.textContent = prefix + Math.round(target).toLocaleString('en-IN') + suffix;
            return;
        }
        element.textContent = prefix + Math.round(start).toLocaleString('en-IN') + suffix;
        requestAnimationFrame(update);
    }
    update();
}

function showAlert(container, type, message) {
    const alert = document.createElement('div');
    alert.className = `alert alert-${type}`;
    alert.textContent = message;
    container.prepend(alert);
    setTimeout(() => alert.remove(), 5000);
}

// ============================================================
// Init common elements on every page
// ============================================================
document.addEventListener('DOMContentLoaded', () => {
    setActiveNavLink();
    initNavToggle();
});
