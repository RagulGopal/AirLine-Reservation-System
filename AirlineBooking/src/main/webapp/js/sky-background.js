/**
 * ============================================================
 * SKY BACKGROUND ENGINE + THEME TOGGLE
 *
 * Creates:
 *  - Animated sky background (fixed, behind all content)
 *  - Flying airplane with contrail
 *  - Stars + moon (dark mode) / Clouds + sun (light mode)
 *  - Distant second airplane
 *  - Shooting stars periodically (dark mode)
 *  - Theme toggle button in navbar
 *
 * Theme is persisted in localStorage.
 * ============================================================
 */
(function () {
    'use strict';

    const PLANE_SVG = '<svg viewBox="0 0 100 100" fill="currentColor"><path d="M95 50L70 35V45H20L10 40V48H5V52H10V60L20 55H70V65L95 50Z"/></svg>';

    // ----------------------------------------------------------
    // 1. THEME MANAGEMENT
    // ----------------------------------------------------------
    const STORAGE_KEY = 'skygold-theme';

    function getPreferredTheme() {
        const saved = localStorage.getItem(STORAGE_KEY);
        if (saved) return saved;
        // Default to dark
        return 'dark';
    }

    function setTheme(theme) {
        document.documentElement.setAttribute('data-theme', theme);
        localStorage.setItem(STORAGE_KEY, theme);
        updateToggleIcon(theme);
    }

    function toggleTheme() {
        const current = document.documentElement.getAttribute('data-theme') || 'dark';
        const next = current === 'dark' ? 'light' : 'dark';
        setTheme(next);
    }

    function updateToggleIcon(theme) {
        // Icons update automatically via CSS, but we can update aria labels
        const btn = document.getElementById('theme-toggle');
        if (btn) {
            btn.setAttribute('aria-label', theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode');
            btn.title = theme === 'dark' ? 'Switch to morning sky ☀️' : 'Switch to night sky 🌙';
        }
    }

    // Apply theme immediately (before DOM renders) to prevent flash
    (function applyThemeEarly() {
        const theme = getPreferredTheme();
        document.documentElement.setAttribute('data-theme', theme);
    })();

    // ----------------------------------------------------------
    // 2. BUILD SKY BACKGROUND
    // ----------------------------------------------------------
    function createSkyBackground() {
        // Don't duplicate
        if (document.querySelector('.sky-bg')) return;

        const sky = document.createElement('div');
        sky.className = 'sky-bg';
        sky.id = 'sky-background';

        // -- Stars (for dark mode) --
        for (let i = 0; i < 80; i++) {
            const star = document.createElement('div');
            star.className = 'sky-star';
            star.style.left = Math.random() * 100 + '%';
            star.style.top = Math.random() * 70 + '%'; // Upper 70%
            const size = 1 + Math.random() * 3;
            star.style.width = size + 'px';
            star.style.height = size + 'px';
            star.style.animationDelay = (Math.random() * 5).toFixed(2) + 's';
            star.style.animationDuration = (2 + Math.random() * 4).toFixed(2) + 's';
            sky.appendChild(star);
        }

        // -- Moon (dark theme) --
        const moon = document.createElement('div');
        moon.className = 'sky-moon';
        sky.appendChild(moon);

        // -- Sun (light theme) --
        const sun = document.createElement('div');
        sun.className = 'sky-sun';
        sky.appendChild(sun);

        // -- Clouds (light theme) --
        for (let i = 1; i <= 5; i++) {
            const cloud = document.createElement('div');
            cloud.className = `sky-cloud cloud-${i}`;
            sky.appendChild(cloud);
        }

        // -- Main Flying Plane --
        const plane = document.createElement('div');
        plane.className = 'sky-plane';
        plane.innerHTML = PLANE_SVG;
        sky.appendChild(plane);

        // -- Contrail --
        const contrail = document.createElement('div');
        contrail.className = 'sky-contrail';
        sky.appendChild(contrail);

        // -- Distant Plane --
        const distantPlane = document.createElement('div');
        distantPlane.className = 'sky-plane-distant';
        distantPlane.innerHTML = PLANE_SVG;
        sky.appendChild(distantPlane);

        // -- Horizon Glow --
        const horizon = document.createElement('div');
        horizon.className = 'sky-horizon';
        sky.appendChild(horizon);

        // -- Shooting Star Container --
        const shootingStar = document.createElement('div');
        shootingStar.className = 'sky-shooting-star';
        shootingStar.id = 'shooting-star';
        sky.appendChild(shootingStar);

        // Insert as first child of body
        document.body.insertBefore(sky, document.body.firstChild);
    }

    // ----------------------------------------------------------
    // 3. SHOOTING STARS (dark mode periodic effect)
    // ----------------------------------------------------------
    function triggerShootingStar() {
        const theme = document.documentElement.getAttribute('data-theme');
        if (theme === 'light') return; // No shooting stars in daytime

        const star = document.getElementById('shooting-star');
        if (!star) return;

        // Random position in upper portion
        star.style.left = (10 + Math.random() * 50) + '%';
        star.style.top = (5 + Math.random() * 25) + '%';
        star.classList.remove('animate');

        // Force reflow
        void star.offsetWidth;
        star.classList.add('animate');

        // Remove animation class after it completes
        setTimeout(() => star.classList.remove('animate'), 1600);
    }

    // Schedule shooting stars every 8-15 seconds
    function scheduleShootingStars() {
        const interval = 8000 + Math.random() * 7000;
        setTimeout(() => {
            triggerShootingStar();
            scheduleShootingStars();
        }, interval);
    }

    // ----------------------------------------------------------
    // 4. INJECT THEME TOGGLE INTO NAVBAR
    // ----------------------------------------------------------
    function injectThemeToggle() {
        // Find the navbar
        const navbar = document.querySelector('.navbar');
        if (!navbar) return;

        // Don't duplicate
        if (document.getElementById('theme-toggle')) return;

        const btn = document.createElement('button');
        btn.id = 'theme-toggle';
        btn.className = 'theme-toggle-btn';
        btn.type = 'button';

        btn.innerHTML = `
            <span class="toggle-icon icon-sun" aria-hidden="true">☀️</span>
            <span class="toggle-icon icon-moon" aria-hidden="true">🌙</span>
        `;

        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            toggleTheme();
        });

        navbar.appendChild(btn);

        // Set initial state
        updateToggleIcon(getPreferredTheme());
    }

    // ----------------------------------------------------------
    // 5. INITIALIZE
    // ----------------------------------------------------------
    function init() {
        setTheme(getPreferredTheme());
        createSkyBackground();
        injectThemeToggle();
        scheduleShootingStars();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }

})();
