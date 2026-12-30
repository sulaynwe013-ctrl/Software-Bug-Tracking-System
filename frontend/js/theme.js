(function () {
    const STORAGE_KEY = "bt_theme";
    const root = document.documentElement;

    function getPreferredTheme() {
        try {
            const saved = localStorage.getItem(STORAGE_KEY);
            if (saved === "light" || saved === "dark") {
                return saved;
            }
        } catch (_) {
            // Ignore storage access errors (e.g. restricted privacy mode)
        }

        return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches
            ? "dark"
            : "light";
    }

    function applyTheme(theme, persist) {
        const normalized = theme === "dark" ? "dark" : "light";
        root.setAttribute("data-theme", normalized);
        root.setAttribute("data-bs-theme", normalized);

        if (persist) {
            try {
                localStorage.setItem(STORAGE_KEY, normalized);
            } catch (_) {
                // Ignore storage access errors
            }
        }

        syncToggleUI(normalized);
    }

    function syncToggleUI(theme) {
        const btn = document.getElementById("themeToggle");
        const icon = document.getElementById("themeIcon");

        if (icon) {
            icon.className = theme === "dark" ? "bi bi-sun" : "bi bi-moon-stars";
        }
        if (btn) {
            btn.setAttribute("aria-pressed", String(theme === "dark"));
            btn.setAttribute(
                "title",
                theme === "dark" ? "Switch to Light mode" : "Switch to Dark mode"
            );
        }
    }

    // Apply immediately before CSS/content renders to avoid FOUC
    const initialTheme = getPreferredTheme();
    root.setAttribute("data-theme", initialTheme);
    root.setAttribute("data-bs-theme", initialTheme);

    document.addEventListener("DOMContentLoaded", function () {
        const currentTheme = root.getAttribute("data-theme") || initialTheme;
        syncToggleUI(currentTheme);

        const btn = document.getElementById("themeToggle");
        if (btn && !btn.dataset.themeBound) {
            btn.dataset.themeBound = "true";
            btn.addEventListener("click", function () {
                const active = root.getAttribute("data-theme") === "dark" ? "dark" : "light";
                const next = active === "dark" ? "light" : "dark";
                applyTheme(next, true);
            });
        }
    });

    // Follow OS theme changes only if the user hasn't manually saved a preference
    if (window.matchMedia) {
        const mediaQuery = window.matchMedia("(prefers-color-scheme: dark)");
        const handleSystemChange = function (e) {
            try {
                if (localStorage.getItem(STORAGE_KEY)) return;
            } catch (_) {
                return;
            }
            applyTheme(e.matches ? "dark" : "light", false);
        };

        if (mediaQuery.addEventListener) {
            mediaQuery.addEventListener("change", handleSystemChange);
        } else if (mediaQuery.addListener) {
            mediaQuery.addListener(handleSystemChange);
        }
    }

    // Sync across open tabs when user toggles theme in another tab
    window.addEventListener("storage", function (e) {
        if (e.key === STORAGE_KEY && (e.newValue === "light" || e.newValue === "dark")) {
            applyTheme(e.newValue, false);
        }
    });
})();