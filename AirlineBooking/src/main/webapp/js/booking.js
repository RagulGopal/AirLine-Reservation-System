/**
 * ============================================================
 * BOOKING PAGE — 3-step booking wizard
 * ============================================================
 */

document.addEventListener('DOMContentLoaded', () => {
    let currentStep = 1;
    let selectedFlight = null;
    let selectedSeat = null;
    let registeredPassenger = null;

    const stepEls = document.querySelectorAll('.step');
    const stepLines = document.querySelectorAll('.step-line');
    const step1 = document.getElementById('step-1');
    const step2 = document.getElementById('step-2');
    const step3 = document.getElementById('step-3');
    const flightInfoCard = document.getElementById('flight-info-card');
    const passengerForm = document.getElementById('passenger-form');
    const seatMapContainer = document.getElementById('seat-map-container');
    const confirmSection = document.getElementById('confirm-section');
    const confirmBtn = document.getElementById('confirm-booking-btn');
    const alertContainer = document.getElementById('booking-alerts');

    // ---- Load Flight Info ----
    loadFlightInfo();

    async function loadFlightInfo() {
        const stored = localStorage.getItem('selectedFlight');
        const params = new URLSearchParams(window.location.search);
        const flightId = params.get('flightId');

        if (stored) {
            selectedFlight = JSON.parse(stored);
            renderFlightInfo(selectedFlight);
        } else if (flightId) {
            try {
                selectedFlight = await fetchFlightById(flightId);
                renderFlightInfo(selectedFlight);
            } catch (e) {
                showAlert(alertContainer, 'danger', 'Flight not found: ' + e.message);
            }
        } else {
            showAlert(alertContainer, 'warning', 'No flight selected. Please choose a flight from the flights page.');
        }
    }

    function renderFlightInfo(flight) {
        flightInfoCard.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:1rem">
                <div>
                    <div style="font-size:0.75rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Route</div>
                    <div style="font-size:1.5rem;font-weight:800">${flight.source} <span style="color:var(--accent)">✈</span> ${flight.destination}</div>
                </div>
                <div style="text-align:center">
                    <div style="font-size:0.75rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Flight</div>
                    <div style="font-size:1.1rem;font-weight:700">${flight.flightNumber}</div>
                </div>
                <div style="text-align:center">
                    <div style="font-size:0.75rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Duration</div>
                    <div style="font-size:1.1rem;font-weight:600">${formatDuration(flight.departureTime, flight.arrivalTime)}</div>
                </div>
                <div style="text-align:center">
                    <div style="font-size:0.75rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Seats Left</div>
                    <div style="font-size:1.1rem;font-weight:600;color:${flight.availableSeats < 10 ? 'var(--danger)' : 'var(--success)'}">${flight.availableSeats}</div>
                </div>
                <div style="text-align:right">
                    <div style="font-size:0.75rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Price</div>
                    <div style="font-size:1.75rem;font-weight:800;color:var(--accent)">${formatCurrency(flight.price)}</div>
                </div>
            </div>
        `;
    }

    // ---- Step Navigation ----
    function goToStep(step) {
        currentStep = step;
        [step1, step2, step3].forEach(el => el.classList.add('hidden'));
        stepEls.forEach((el, i) => {
            el.classList.remove('active', 'completed');
            if (i + 1 < step) el.classList.add('completed');
            if (i + 1 === step) el.classList.add('active');
        });
        stepLines.forEach((el, i) => {
            el.classList.toggle('completed', i + 1 < step);
        });

        if (step === 1) step1.classList.remove('hidden');
        if (step === 2) { step2.classList.remove('hidden'); renderSeatMap(); }
        if (step === 3) { step3.classList.remove('hidden'); renderConfirmation(); }
    }

    // ---- Step 1: Passenger Form ----
    passengerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('passenger-name').value.trim();
        const email = document.getElementById('passenger-email').value.trim();
        const phone = document.getElementById('passenger-phone').value.trim();
        const autoGen = document.getElementById('passenger-auto-id');
        let passengerId = document.getElementById('passenger-id-input').value.trim();

        // Client validation
        if (!name || !email || !phone) {
            showAlert(alertContainer, 'danger', 'All fields are required');
            return;
        }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            showAlert(alertContainer, 'danger', 'Invalid email format');
            return;
        }
        if (!/^\d{10}$/.test(phone)) {
            showAlert(alertContainer, 'danger', 'Phone must be 10 digits');
            return;
        }

        try {
            const data = { name, email, phone };
            if (passengerId) data.passengerId = passengerId;
            registeredPassenger = await registerPassenger(data);
            goToStep(2);
        } catch (err) {
            showAlert(alertContainer, 'danger', 'Failed to register: ' + err.message);
        }
    });

    // ---- Step 2: Seat Map ----
    function renderSeatMap() {
        if (!selectedFlight) return;
        const totalRows = Math.ceil(selectedFlight.totalSeats / 6);
        const occupied = selectedFlight.totalSeats - selectedFlight.availableSeats;
        selectedSeat = null;

        let html = '<div class="seat-map">';
        // Column headers
        html += '<div class="seat-row"><div class="seat seat-aisle" style="width:40px;font-weight:700"></div>';
        ['A','B','C','','D','E','F'].forEach(col => {
            if (col === '') {
                html += '<div class="seat seat-aisle" style="font-weight:700;color:var(--text-dim)"></div>';
            } else {
                html += `<div class="seat seat-aisle" style="font-weight:700;color:var(--text-dim)">${col}</div>`;
            }
        });
        html += '</div>';

        for (let r = 1; r <= totalRows; r++) {
            const isBusinessClass = r <= 9;
            if (r === 1) html += '<div style="width:100%;text-align:center;font-size:0.7rem;color:var(--accent);padding:0.5rem 0;text-transform:uppercase;letter-spacing:2px">Business Class</div>';
            if (r === 10) html += '<div style="width:100%;text-align:center;font-size:0.7rem;color:var(--text-muted);padding:0.5rem 0;text-transform:uppercase;letter-spacing:2px;border-top:1px dashed var(--glass-border);margin-top:0.5rem;padding-top:1rem">Economy Class</div>';

            html += `<div class="seat-row"><div class="seat seat-aisle" style="font-weight:600;color:var(--text-dim);width:40px">${r}</div>`;

            ['A','B','C','D','E','F'].forEach((col, ci) => {
                if (ci === 3) html += '<div class="seat seat-aisle"></div>';
                const seatNum = r + col;
                const seatIndex = (r - 1) * 6 + ci;
                const isOccupied = seatIndex < occupied;

                if (isOccupied) {
                    html += `<div class="seat seat-occupied" title="Occupied">${seatNum}</div>`;
                } else {
                    html += `<div class="seat" data-seat="${seatNum}" title="Select ${seatNum}">${seatNum}</div>`;
                }
            });
            html += '</div>';
        }

        html += `
            <div class="seat-legend">
                <div class="seat-legend-item">
                    <div class="seat-legend-box" style="background:var(--surface);border:1px solid var(--glass-border)"></div>
                    Available
                </div>
                <div class="seat-legend-item">
                    <div class="seat-legend-box" style="background:var(--accent)"></div>
                    Selected
                </div>
                <div class="seat-legend-item">
                    <div class="seat-legend-box" style="background:var(--primary-light);opacity:0.5"></div>
                    Occupied
                </div>
            </div>
        `;
        html += '</div>';
        html += '<div style="text-align:center;margin-top:1.5rem"><button class="btn btn-primary btn-lg" id="seat-next-btn" disabled>Continue to Review</button></div>';

        seatMapContainer.innerHTML = html;

        // Seat selection handlers
        seatMapContainer.querySelectorAll('.seat[data-seat]').forEach(seat => {
            seat.addEventListener('click', () => {
                seatMapContainer.querySelectorAll('.seat-selected').forEach(s => s.classList.remove('seat-selected'));
                seat.classList.add('seat-selected');
                selectedSeat = seat.dataset.seat;
                document.getElementById('seat-next-btn').disabled = false;
            });
        });

        document.getElementById('seat-next-btn').addEventListener('click', () => {
            if (selectedSeat) goToStep(3);
        });
    }

    // ---- Step 3: Confirm & Pay ----
    function renderConfirmation() {
        confirmSection.innerHTML = `
            <div class="boarding-pass" style="margin-bottom:1.5rem">
                <div class="boarding-pass-header">
                    <div>
                        <div style="font-size:1.5rem;font-weight:800;color:var(--accent)">SkyGold Airlines</div>
                        <div style="font-size:0.8rem;color:var(--text-muted)">Boarding Pass Preview</div>
                    </div>
                    <div style="text-align:right">
                        <div style="font-size:1.25rem;font-weight:700">${selectedFlight.flightNumber}</div>
                    </div>
                </div>
                <div class="boarding-pass-details">
                    <div class="boarding-pass-field">
                        <div class="label">Passenger</div>
                        <div class="value">${registeredPassenger.name}</div>
                    </div>
                    <div class="boarding-pass-field">
                        <div class="label">From</div>
                        <div class="value">${selectedFlight.source}</div>
                    </div>
                    <div class="boarding-pass-field">
                        <div class="label">To</div>
                        <div class="value">${selectedFlight.destination}</div>
                    </div>
                    <div class="boarding-pass-field">
                        <div class="label">Departure</div>
                        <div class="value">${formatDateTime(selectedFlight.departureTime)}</div>
                    </div>
                    <div class="boarding-pass-field">
                        <div class="label">Seat</div>
                        <div class="value" style="font-size:1.5rem;color:var(--accent)">${selectedSeat}</div>
                    </div>
                    <div class="boarding-pass-field">
                        <div class="label">Total Price</div>
                        <div class="value" style="color:var(--accent)">${formatCurrency(selectedFlight.price)}</div>
                    </div>
                </div>
            </div>
        `;
    }

    confirmBtn.addEventListener('click', async () => {
        if (!selectedFlight || !registeredPassenger || !selectedSeat) return;
        confirmBtn.disabled = true;
        confirmBtn.innerHTML = '<span class="spinner"></span> Processing...';

        try {
            const booking = await createBooking({
                flightId: selectedFlight.flightId,
                passengerId: registeredPassenger.passengerId,
                seatNumber: selectedSeat
            });

            // Show success modal
            const overlay = document.createElement('div');
            overlay.className = 'modal-overlay';
            overlay.innerHTML = `
                <div class="modal-content">
                    <button class="modal-close" id="modal-close-btn">✕</button>
                    <div style="text-align:center;margin-bottom:1.5rem">
                        <div style="font-size:3rem;margin-bottom:0.5rem">✅</div>
                        <h2 style="color:var(--success);font-size:1.5rem">Booking Confirmed!</h2>
                    </div>
                    <div class="boarding-pass">
                        <div class="boarding-pass-header">
                            <div>
                                <div style="font-size:1.25rem;font-weight:800;color:var(--accent)">SkyGold Airlines</div>
                            </div>
                            <div style="text-align:right">
                                <div style="font-size:0.7rem;color:var(--text-muted)">Booking ID</div>
                                <div style="font-weight:700;color:var(--accent)">${booking.bookingId}</div>
                            </div>
                        </div>
                        <div class="boarding-pass-details">
                            <div class="boarding-pass-field">
                                <div class="label">Passenger</div>
                                <div class="value">${registeredPassenger.name}</div>
                            </div>
                            <div class="boarding-pass-field">
                                <div class="label">Flight</div>
                                <div class="value">${selectedFlight.flightNumber}</div>
                            </div>
                            <div class="boarding-pass-field">
                                <div class="label">Route</div>
                                <div class="value">${selectedFlight.source} → ${selectedFlight.destination}</div>
                            </div>
                            <div class="boarding-pass-field">
                                <div class="label">Seat</div>
                                <div class="value" style="font-size:1.5rem;color:var(--accent)">${booking.seatNumber}</div>
                            </div>
                            <div class="boarding-pass-field">
                                <div class="label">Status</div>
                                <div class="value"><span class="status-badge confirmed">${booking.bookingStatus}</span></div>
                            </div>
                            <div class="boarding-pass-field">
                                <div class="label">Amount</div>
                                <div class="value" style="color:var(--accent)">${formatCurrency(booking.totalPrice)}</div>
                            </div>
                        </div>
                    </div>
                    <div style="display:flex;gap:1rem;margin-top:1.5rem;justify-content:center;flex-wrap:wrap">
                        <button class="btn btn-outline" id="print-pass-btn">🖨 Print</button>
                        <a href="my-bookings.html" class="btn btn-primary">View My Bookings</a>
                    </div>
                </div>
            `;
            document.body.appendChild(overlay);

            document.getElementById('modal-close-btn').addEventListener('click', () => overlay.remove());
            document.getElementById('print-pass-btn').addEventListener('click', () => window.print());
            overlay.addEventListener('click', (e) => { if (e.target === overlay) overlay.remove(); });

            localStorage.removeItem('selectedFlight');

        } catch (err) {
            confirmBtn.disabled = false;
            confirmBtn.textContent = 'Confirm Booking';

            if (err.status === 409) {
                showAlert(alertContainer, 'danger', '✈ Flight is full! ' + err.message);
                // Show alternate flights
                try {
                    const alternates = await searchFlights(selectedFlight.source, selectedFlight.destination);
                    const available = alternates.filter(f => f.availableSeats > 0 && f.flightId !== selectedFlight.flightId);
                    if (available.length > 0) {
                        let altHtml = '<div class="glass-card" style="margin-top:1rem"><h3 style="margin-bottom:1rem;color:var(--accent)">Alternate Flights</h3>';
                        available.forEach(f => {
                            altHtml += `<div style="display:flex;justify-content:space-between;align-items:center;padding:0.75rem 0;border-bottom:1px solid var(--glass-border)">
                                <span>${f.flightNumber} — ${f.source} ✈ ${f.destination}</span>
                                <span style="color:var(--success)">${f.availableSeats} seats</span>
                                <span class="price-cell">${formatCurrency(f.price)}</span>
                            </div>`;
                        });
                        altHtml += '</div>';
                        alertContainer.insertAdjacentHTML('beforeend', altHtml);
                    }
                } catch (e) { /* silently ignore */ }
            } else {
                showAlert(alertContainer, 'danger', 'Booking failed: ' + err.message);
            }
        }
    });

    // Initialize at step 1
    goToStep(1);
});
