/**
 * REVENUE PAGE — Admin dashboard with charts and stats
 */
document.addEventListener('DOMContentLoaded', () => {
    const pinOverlay = document.getElementById('pin-overlay');
    const dashboard = document.getElementById('revenue-dashboard');
    const pinInputs = document.querySelectorAll('.pin-input');
    const pinError = document.getElementById('pin-error');
    const PIN = '1234';

    // PIN input auto-focus
    pinInputs.forEach((input, i) => {
        input.addEventListener('input', () => {
            if (input.value.length === 1 && i < pinInputs.length - 1) pinInputs[i+1].focus();
            checkPin();
        });
        input.addEventListener('keydown', (e) => {
            if (e.key === 'Backspace' && !input.value && i > 0) pinInputs[i-1].focus();
        });
    });

    function checkPin() {
        const entered = Array.from(pinInputs).map(i=>i.value).join('');
        if (entered.length === 4) {
            if (entered === PIN) {
                pinOverlay.classList.add('hidden');
                dashboard.classList.remove('hidden');
                loadDashboard();
                setInterval(loadDashboard, 30000);
            } else {
                pinError.textContent = 'Wrong PIN. Try again.';
                pinError.classList.remove('hidden');
                pinInputs.forEach(i => { i.value = ''; i.classList.add('invalid'); });
                pinInputs[0].focus();
                setTimeout(() => pinInputs.forEach(i => i.classList.remove('invalid')), 1000);
            }
        }
    }

    async function loadDashboard() {
        try {
            const stats = await fetchRevenue();
            // KPI Cards
            const el = (id) => document.getElementById(id);
            animateCountUp(el('kpi-revenue'), stats.totalRevenue, 1500, '₹');
            animateCountUp(el('kpi-confirmed'), stats.confirmedCount);
            animateCountUp(el('kpi-cancelled'), stats.cancelledCount);
            const avg = stats.confirmedCount > 0 ? stats.totalRevenue / stats.confirmedCount : 0;
            animateCountUp(el('kpi-avg'), avg, 1500, '₹');

            // Bar chart
            drawBarChart(stats.revenueByRoute || []);
            // Pie chart
            drawPieChart(stats.confirmedCount, stats.cancelledCount);
            // Table
            await loadConfirmedTable();
        } catch(e) {
            showAlert(document.getElementById('revenue-alerts'), 'danger', e.message);
        }
    }

    function drawBarChart(routes) {
        const canvas = document.getElementById('bar-chart');
        if (!canvas) return;
        const ctx = canvas.getContext('2d');
        const dpr = window.devicePixelRatio || 1;
        canvas.width = canvas.offsetWidth * dpr;
        canvas.height = 350 * dpr;
        ctx.scale(dpr, dpr);
        const w = canvas.offsetWidth, h = 350;
        ctx.clearRect(0, 0, w, h);

        if (!routes.length) { ctx.fillStyle = '#8A9BBF'; ctx.font = '14px Inter'; ctx.fillText('No revenue data', w/2-50, h/2); return; }

        const max = Math.max(...routes.map(r => r.routeRevenue));
        const barW = Math.min(60, (w - 80) / routes.length - 10);
        const startX = 60;
        const barArea = h - 80;

        routes.forEach((r, i) => {
            const barH = max > 0 ? (r.routeRevenue / max) * barArea : 0;
            const x = startX + i * (barW + 10);
            const y = h - 40 - barH;

            // Bar gradient
            const grad = ctx.createLinearGradient(x, y, x, h - 40);
            grad.addColorStop(0, '#C9A84C');
            grad.addColorStop(1, '#8B7330');
            ctx.fillStyle = grad;
            ctx.beginPath();
            ctx.roundRect(x, y, barW, barH, [4, 4, 0, 0]);
            ctx.fill();

            // Value
            ctx.fillStyle = '#F0F4FF';
            ctx.font = '10px Inter';
            ctx.textAlign = 'center';
            ctx.fillText('₹' + Math.round(r.routeRevenue).toLocaleString(), x + barW/2, y - 8);

            // Label
            ctx.fillStyle = '#8A9BBF';
            ctx.font = '9px Inter';
            ctx.fillText(r.route || (r.source+'→'+r.destination), x + barW/2, h - 20);
        });
    }

    function drawPieChart(confirmed, cancelled) {
        const canvas = document.getElementById('pie-chart');
        if (!canvas) return;
        const ctx = canvas.getContext('2d');
        const dpr = window.devicePixelRatio || 1;
        const size = Math.min(canvas.offsetWidth, 300);
        canvas.width = size * dpr;
        canvas.height = size * dpr;
        ctx.scale(dpr, dpr);
        ctx.clearRect(0, 0, size, size);

        const total = confirmed + cancelled;
        if (total === 0) { ctx.fillStyle = '#8A9BBF'; ctx.font = '14px Inter'; ctx.textAlign = 'center'; ctx.fillText('No data', size/2, size/2); return; }

        const cx = size/2, cy = size/2, r = size/2 - 30;
        const slices = [
            { value: confirmed, color: '#22C55E', label: 'Confirmed' },
            { value: cancelled, color: '#EF4444', label: 'Cancelled' }
        ];

        let startAngle = -Math.PI / 2;
        slices.forEach(s => {
            const angle = (s.value / total) * Math.PI * 2;
            ctx.beginPath();
            ctx.moveTo(cx, cy);
            ctx.arc(cx, cy, r, startAngle, startAngle + angle);
            ctx.closePath();
            ctx.fillStyle = s.color;
            ctx.fill();

            // Label
            const mid = startAngle + angle / 2;
            const lx = cx + (r * 0.65) * Math.cos(mid);
            const ly = cy + (r * 0.65) * Math.sin(mid);
            ctx.fillStyle = '#fff';
            ctx.font = 'bold 12px Inter';
            ctx.textAlign = 'center';
            const pct = Math.round((s.value/total)*100);
            if (pct > 5) ctx.fillText(pct + '%', lx, ly);

            startAngle += angle;
        });

        // Center hole (donut)
        ctx.beginPath();
        ctx.arc(cx, cy, r * 0.5, 0, Math.PI * 2);
        ctx.fillStyle = '#1E2D45';
        ctx.fill();

        // Legend
        ctx.font = '11px Inter';
        slices.forEach((s, i) => {
            const ly = size - 10;
            const lx = cx - 50 + i * 100;
            ctx.fillStyle = s.color;
            ctx.fillRect(lx - 15, ly - 8, 10, 10);
            ctx.fillStyle = '#F0F4FF';
            ctx.fillText(s.label, lx + 10, ly);
        });
    }

    async function loadConfirmedTable() {
        try {
            const bookings = await fetchConfirmedBookings();
            const tbody = document.getElementById('confirmed-table-body');
            if (!tbody) return;
            tbody.innerHTML = '';
            bookings.forEach(b => {
                const row = document.createElement('tr');
                row.innerHTML = `<td style="color:var(--accent);font-weight:600">${b.bookingId}</td><td>${b.flightId}</td><td>${b.passengerId}</td><td>${b.seatNumber||'—'}</td><td>${formatDateTime(b.bookingDate)}</td><td class="price-cell">${formatCurrency(b.totalPrice)}</td>`;
                tbody.appendChild(row);
            });
        } catch(e) { console.error(e); }
    }
});
