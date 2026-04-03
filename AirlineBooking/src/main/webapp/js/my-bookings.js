/**
 * MY BOOKINGS PAGE — Passenger booking history
 */
document.addEventListener('DOMContentLoaded', () => {
    const lookupForm = document.getElementById('lookup-form');
    const lookupInput = document.getElementById('lookup-passenger-id');
    const passengerCard = document.getElementById('passenger-info-card');
    const bookingsTable = document.getElementById('my-bookings-table-body');
    const tableWrapper = document.getElementById('my-bookings-table-wrapper');
    const summaryFooter = document.getElementById('my-bookings-summary');
    const alertContainer = document.getElementById('my-bookings-alerts');
    const emptyState = document.getElementById('my-bookings-empty');

    lookupForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const pid = lookupInput.value.trim();
        if (!pid) { showAlert(alertContainer, 'warning', 'Enter Passenger ID'); return; }
        await loadData(pid);
    });

    async function loadData(pid) {
        try {
            let passenger;
            try { passenger = await fetchPassengerById(pid); }
            catch (e) { passengerCard.classList.add('hidden'); tableWrapper.classList.add('hidden'); summaryFooter.classList.add('hidden'); showAlert(alertContainer, 'danger', 'Passenger not found'); return; }

            passengerCard.innerHTML = `<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:1.5rem">
                <div><div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Name</div><div style="font-weight:700;font-size:1.1rem">${passenger.name}</div></div>
                <div><div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Email</div><div>${passenger.email}</div></div>
                <div><div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Phone</div><div>${passenger.phone||'—'}</div></div>
                <div><div style="font-size:0.7rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px">Registered</div><div>${formatDateTime(passenger.registeredAt)}</div></div>
            </div>`;
            passengerCard.classList.remove('hidden');

            const bookings = await fetchPassengerBookings(pid);
            if (!bookings||!bookings.length) { tableWrapper.classList.add('hidden'); summaryFooter.classList.add('hidden'); emptyState.classList.remove('hidden'); return; }
            emptyState.classList.add('hidden');
            renderTable(bookings, pid);
            renderSummary(bookings);
        } catch(err) { showAlert(alertContainer,'danger',err.message); }
    }

    function renderTable(bookings, pid) {
        bookingsTable.innerHTML = '';
        bookings.forEach(b => {
            const sc = b.bookingStatus.toLowerCase();
            const row = document.createElement('tr');
            row.innerHTML = `<td style="font-weight:600;color:var(--accent)">${b.bookingId}</td><td>${b.flightId}</td><td>${b.seatNumber||'—'}</td><td><span class="status-badge ${sc}">${b.bookingStatus}</span></td><td>${formatDateTime(b.bookingDate)}</td><td class="price-cell">${formatCurrency(b.totalPrice)}</td><td>${b.bookingStatus==='CONFIRMED'?`<button class="btn btn-danger btn-sm icb" data-id="${b.bookingId}">Cancel</button>`:'—'}</td>`;
            bookingsTable.appendChild(row);
        });
        tableWrapper.classList.remove('hidden');
        bookingsTable.querySelectorAll('.icb').forEach(btn => {
            btn.addEventListener('click', async () => {
                if (!confirm('Cancel booking '+btn.dataset.id+'?')) return;
                btn.disabled=true; btn.innerHTML='<span class="spinner"></span>';
                try { await cancelBooking(btn.dataset.id); showAlert(alertContainer,'success','Cancelled '+btn.dataset.id); await loadData(pid); }
                catch(e) { btn.disabled=false; btn.textContent='Cancel'; showAlert(alertContainer,'danger',e.message); }
            });
        });
    }

    function renderSummary(bookings) {
        const t=bookings.length, a=bookings.filter(b=>b.bookingStatus==='CONFIRMED').length, c=bookings.filter(b=>b.bookingStatus==='CANCELLED').length;
        const spent=bookings.filter(b=>b.bookingStatus==='CONFIRMED').reduce((s,b)=>s+b.totalPrice,0);
        summaryFooter.innerHTML = `<div class="table-footer-stat"><span>Total</span><span class="stat-pill">${t}</span></div><div class="table-footer-stat"><span>Active</span><span class="stat-pill" style="color:var(--success)">${a}</span></div><div class="table-footer-stat"><span>Cancelled</span><span class="stat-pill" style="color:var(--danger)">${c}</span></div><div class="table-footer-stat"><span>Spent</span><span class="stat-pill" style="color:var(--accent)">${formatCurrency(spent)}</span></div>`;
        summaryFooter.classList.remove('hidden');
    }
});
