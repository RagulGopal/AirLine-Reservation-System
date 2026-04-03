/**
 * ============================================================
 * FLIGHT TRANSITION ANIMATION ENGINE
 * 
 * Provides:
 *  1. Page-load animation — full-screen airplane flyover
 *  2. Exit animation — plane flyover right before navigation
 * ============================================================
 */
(function () {
    'use strict';

    // SVG plane shape reused everywhere
    const PLANE_SVG = `<svg viewBox="0 0 100 100" fill="currentColor"><path d="M95 50L70 35V45H20L10 40V48H5V52H10V60L20 55H70V65L95 50Z"/></svg>`;

    // ----------------------------------------------------------
    // 1. PAGE-LOAD & EXIT ANIMATION
    // ----------------------------------------------------------
    function playTransition(isExit = false) {
        // Remove existing overlay if any
        const existing = document.querySelector('.flight-transition-overlay');
        if (existing) {
            existing.remove();
            document.body.classList.remove('ft-animate-in');
        }

        const overlay = document.createElement('div');
        overlay.className = 'flight-transition-overlay ' + (isExit ? 'is-exit' : 'is-page-load');

        // Plane
        const plane = document.createElement('div');
        plane.className = 'ft-plane';
        plane.innerHTML = PLANE_SVG;
        overlay.appendChild(plane);

        // Trail
        const trail = document.createElement('div');
        trail.className = 'ft-trail';
        overlay.appendChild(trail);

        // Sparkle particles (8 randomly placed)
        for (let i = 0; i < 8; i++) {
            const p = document.createElement('div');
            p.className = 'ft-particle';
            p.style.left = (15 + Math.random() * 70) + '%';
            p.style.top = (35 + Math.random() * 30) + '%';
            p.style.width = (3 + Math.random() * 4) + 'px';
            p.style.height = p.style.width;
            overlay.appendChild(p);
        }

        // Text
        const text = document.createElement('div');
        text.className = 'ft-text';
        text.textContent = isExit ? '✈ PREPARING FOR TAKEOFF...' : '✈ SkyGold Airlines';
        overlay.appendChild(text);

        if (!isExit) {
            document.body.classList.add('ft-animate-in');
        }
        
        document.body.appendChild(overlay);

        // Cleanup after animation completes if not exiting
        if (!isExit) {
            setTimeout(() => {
                overlay.classList.add('is-done');
                overlay.remove();
                document.body.classList.remove('ft-animate-in');
            }, 2200);
        }
    }

    // ----------------------------------------------------------
    // 2. INTERCEPT NAVIGATION FOR EXIT ANIMATION
    // ----------------------------------------------------------
    function interceptNavigation() {
        document.addEventListener('click', (e) => {
            const link = e.target.closest('a[href]');
            if (!link) return;
            
            // Skip non-navigational links
            const href = link.getAttribute('href');
            if (!href || href.startsWith('#') || href.startsWith('javascript:')) return;
            
            // Allow normal behavior for target="_blank"
            if (link.getAttribute('target') === '_blank') return;

            e.preventDefault();
            playTransition(true); // show exit animation
            
            // Navigate after a short flight delay
            setTimeout(() => {
                window.location.href = href;
            }, 800);
        });

        // Also intercept form submissions if they cause full page reload
        document.addEventListener('submit', (e) => {
            // Some forms are ajax. Only intercept if no evt.preventDefault was called by other scripts
            // It's safer to only intercept generic non-AJAX forms, but this app uses AJAX heavily (e.g. index.html search)
            // So we won't globally intercept forms, specific page scripts can trigger it.
        });
    }

    // Expose a method to manually trigger departure (for AJAX redirects like in index.html)
    window.triggerFlightDeparture = function(url) {
        playTransition(true);
        setTimeout(() => {
            window.location.href = url;
        }, 800);
    };

    // ----------------------------------------------------------
    // 3. INIT
    // ----------------------------------------------------------
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', () => {
            playTransition(false);
            interceptNavigation();
        });
    } else {
        playTransition(false);
        interceptNavigation();
    }

})();
