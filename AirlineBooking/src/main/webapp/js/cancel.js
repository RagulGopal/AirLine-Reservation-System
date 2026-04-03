/**
 * ============================================================
 * CANCEL PAGE — Find and cancel bookings
 * ============================================================
 */

document.addEventListener('DOMContentLoaded', () => {
    const searchInput = document.getElementById('cancel-booking-id');
    const searchBtn = document.getElementById('cancel-search-btn');
    const bookingCard = document.getElementById('cancel-booking-card');
    const confirmSection = document.getElementById('cancel-confirm-section');
    const alertContainer = document.getElementById('cancel-alerts');

    let currentBooking = null;

    searchBtn.addEventListener('click', async () => {
        const bookingId = searchInput.value.trim();
        if (!bookingId) {
            showAlert(alertContainer, 'warning', 'Please enter a Booking ID');
            return;
        }

        searchBtn.disabled = true;
        searchBtn.innerHTML = '<span class="spinner"></span> Searching...';

        try {
            currentBooking = await fetchBookingById(bookingId);
            renderBookingCard(currentBooking);
        } catch (err) {
            bookingCard.classList.add('hidden');
            confirmSection.classList.add('hidden');
            showAlert(alertContainer, 'danger', err.message || 'Booking not found');
        } finally {
            searchBtn.disabled = false;
            searchBtn.textContent = 'Find Booking';
        }
    });

    searchInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') searchBtn.click();
    });

    function renderBookingCard(booking) {
        const statusClass = booking.bookingStatus.toLowerCase();
        bookingCard.innerHTML = `
            <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:1.5rem">
                <div>
                    <div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Booking ID</div>
                    <div style="font-weight:700;color:var(--accent);font-size:1.1rem">${booking.bookingId}</div>
                </div>
                <div>
                    <div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Flight</div>
                    <div style="font-weight:600">${booking.flightId}</div>
                </div>
                <div>
                    <div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Passenger</div>
                    <div style="font-weight:600">${booking.passengerId}</div>
                </div>
                <div>
                    <div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Seat</div>
                    <div style="font-weight:700;font-size:1.25rem">${booking.seatNumber || '—'}</div>
                </div>
                <div>
                    <div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Date</div>
                    <div style="font-weight:500">${formatDateTime(booking.bookingDate)}</div>
                </div>
                <div>
                    <div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Status</div>
                    <div><span class="status-badge ${statusClass}">${booking.bookingStatus}</span></div>
                </div>
                <div>
                    <div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Amount</div>
                    <div style="font-weight:700;color:var(--accent)">${formatCurrency(booking.totalPrice)}</div>
                </div>
            </div>
        `;
        bookingCard.classList.remove('hidden');

        if (booking.bookingStatus === 'CONFIRMED') {
            confirmSection.innerHTML = `
                <div class="alert alert-warning">
                    ⚠ This action cannot be undone. Your seat will be released and a refund will be initiated.
                </div>
                <div style="display:flex;gap:1rem">
                    <button class="btn btn-danger" id="yes-cancel-btn">Yes, Cancel Booking</button>
                    <button class="btn btn-outline" id="go-back-btn">Go Back</button>
                </div>
            `;
            confirmSection.classList.remove('hidden');

            document.getElementById('yes-cancel-btn').addEventListener('click', async () => {
                const btn = document.getElementById('yes-cancel-btn');
                btn.disabled = true;
                btn.innerHTML = '<span class="spinner"></span> Cancelling...';
                try {
                    await cancelBooking(booking.bookingId);
                    confirmSection.classList.add('hidden');
                    showAlert(alertContainer, 'success', `✅ Booking ${booking.bookingId} has been cancelled. Refund of ${formatCurrency(booking.totalPrice)} will be processed within 5-7 business days.`);
                    // Re-render with updated status
                    currentBooking.bookingStatus = 'CANCELLED';
                    renderBookingCard(currentBooking);
                } catch (err) {
                    btn.disabled = false;
                    btn.textContent = 'Yes, Cancel Booking';
                    showAlert(alertContainer, 'danger', 'Cancellation failed: ' + err.message);
                }
            });

            document.getElementById('go-back-btn').addEventListener('click', () => {
                confirmSection.classList.add('hidden');
            });
        } else {
            confirmSection.innerHTML = `<div class="alert alert-info">This booking is already <strong>${booking.bookingStatus}</strong> and cannot be cancelled.</div>`;
            confirmSection.classList.remove('hidden');
        }
    }
});
