/**
 * ============================================================
 * FLIGHTS PAGE — Search, filter, sort, display flights
 * ============================================================
 */

document.addEventListener('DOMContentLoaded', () => {
    const tableBody = document.getElementById('flights-table-body');
    const loadingEl = document.getElementById('flights-loading');
    const emptyEl = document.getElementById('flights-empty');
    const searchForm = document.getElementById('search-form');
    const sourceInput = document.getElementById('search-source');
    const destInput = document.getElementById('search-destination');

    // Pre-fill from URL params
    const params = new URLSearchParams(window.location.search);
    if (params.get('source')) sourceInput.value = params.get('source');
    if (params.get('destination')) destInput.value = params.get('destination');

    // Filter buttons
    document.getElementById('filter-all').addEventListener('click', () => {
        setActiveFilter('filter-all');
        loadFlights(fetchFlights);
    });

    document.getElementById('filter-available').addEventListener('click', () => {
        setActiveFilter('filter-available');
        loadFlights(fetchAvailableFlights);
    });

    document.getElementById('filter-price-asc').addEventListener('click', () => {
        setActiveFilter('filter-price-asc');
        loadFlights(sortFlightsByPrice);
    });

    document.getElementById('filter-price-desc').addEventListener('click', () => {
        setActiveFilter('filter-price-desc');
        loadFlights(async () => {
            const flights = await sortFlightsByPrice();
            return flights.reverse();
        });
    });

    // Search form
    searchForm.addEventListener('submit', (e) => {
        e.preventDefault();
        const src = sourceInput.value.trim();
        const dest = destInput.value.trim();
        if (src && dest) {
            setActiveFilter(null);
            loadFlights(() => searchFlights(src, dest));
        }
    });

    // Initial load
    if (params.get('source') && params.get('destination')) {
        loadFlights(() => searchFlights(params.get('source'), params.get('destination')));
    } else {
        setActiveFilter('filter-all');
        loadFlights(fetchFlights);
    }

    // ---- Load flights and render table ----
    async function loadFlights(fetchFn) {
        showLoading();
        try {
            const flights = await fetchFn();
            renderFlightsTable(flights);
        } catch (error) {
            tableBody.innerHTML = '';
            emptyEl.classList.remove('hidden');
            emptyEl.querySelector('h3').textContent = 'Error loading flights';
            emptyEl.querySelector('p').textContent = error.message;
            console.error(error);
        }
    }

    function showLoading() {
        emptyEl.classList.add('hidden');
        tableBody.innerHTML = '';
        for (let i = 0; i < 5; i++) {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td><div class="skeleton skeleton-text" style="width:60px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:70px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:140px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:100px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:100px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:60px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:80px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:80px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:90px"></div></td>
            `;
            tableBody.appendChild(row);
        }
    }

    function renderFlightsTable(flights) {
        tableBody.innerHTML = '';

        if (!flights || flights.length === 0) {
            emptyEl.classList.remove('hidden');
            return;
        }

        emptyEl.classList.add('hidden');

        flights.forEach(flight => {
            const row = document.createElement('tr');
            const seatPercent = flight.totalSeats > 0 ? (flight.availableSeats / flight.totalSeats) * 100 : 0;
            const seatColor = seatPercent > 50 ? 'var(--success)' : seatPercent > 20 ? 'var(--warning)' : 'var(--danger)';
            const isFull = flight.availableSeats <= 0;

            row.innerHTML = `
                <td style="font-weight:600;color:var(--accent)">${flight.flightId}</td>
                <td>${flight.flightNumber}</td>
                <td>
                    <div class="route-cell">
                        <span>${flight.source}</span>
                        <span class="route-arrow">✈</span>
                        <span>${flight.destination}</span>
                    </div>
                </td>
                <td>${formatDateTime(flight.departureTime)}</td>
                <td>${formatDateTime(flight.arrivalTime)}</td>
                <td>${formatDuration(flight.departureTime, flight.arrivalTime)}</td>
                <td class="price-cell">${formatCurrency(flight.price)}</td>
                <td>
                    <div class="table-seat-bar">
                        <div class="seat-progress">
                            <div class="seat-progress-fill" style="width:${seatPercent}%;background:${seatColor}"></div>
                        </div>
                        <span class="seat-count">${flight.availableSeats}</span>
                    </div>
                </td>
                <td>
                    ${isFull
                        ? '<span class="status-badge full">FULL</span>'
                        : `<button class="btn btn-primary btn-sm book-btn" data-flight='${JSON.stringify(flight)}'>Book Now</button>`
                    }
                </td>
            `;
            tableBody.appendChild(row);
        });

        // Attach booking click handlers
        tableBody.querySelectorAll('.book-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                const flight = JSON.parse(btn.dataset.flight);
                localStorage.setItem('selectedFlight', JSON.stringify(flight));
                window.location.href = `booking.html?flightId=${flight.flightId}`;
            });
        });
    }

    function setActiveFilter(activeId) {
        document.querySelectorAll('.filter-btn').forEach(btn => btn.classList.remove('active'));
        if (activeId) {
            const el = document.getElementById(activeId);
            if (el) el.classList.add('active');
        }
    }
});
