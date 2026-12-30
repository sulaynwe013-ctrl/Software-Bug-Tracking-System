
document.addEventListener("DOMContentLoaded", () => {

    // ------------------------------------
    // 1. Load Current Account Information
    // ------------------------------------

    const usernameElement = document.getElementById("settingsUsername");
    const emailElement = document.getElementById("settingsEmail");

    function loadAccountInformation() {

        if (typeof getCurrentUser !== "function") {

            if (usernameElement) {
                usernameElement.textContent = "Unavailable";
            }

            if (emailElement) {
                emailElement.textContent = "Unavailable";
            }

            return;
        }

        const currentUser = getCurrentUser();

        if (!currentUser) {

            if (usernameElement) {
                usernameElement.textContent = "-";
            }

            if (emailElement) {
                emailElement.textContent = "-";
            }

            return;
        }

        if (usernameElement) {
            usernameElement.textContent = currentUser.username || "-";
        }

        if (emailElement) {
            emailElement.textContent = currentUser.email || "-";
        }
    }

    loadAccountInformation();


    // ------------------------------------
    // 2. Theme Selection
    // ------------------------------------

    const lightThemeBtn = document.getElementById("lightThemeBtn");
    const darkThemeBtn = document.getElementById("darkThemeBtn");
    const themeToggle = document.getElementById("themeToggle");

    /*
     * Detect the currently applied theme.
     */

    function getCurrentTheme() {

        const root = document.documentElement;
        const body = document.body;

        const themeAttribute =
            root.getAttribute("data-theme") ||
            body.getAttribute("data-theme") ||
            root.getAttribute("data-bs-theme") ||
            body.getAttribute("data-bs-theme");

        if (themeAttribute) {

            if (themeAttribute.toLowerCase().includes("dark")) {
                return "dark";
            }

            if (themeAttribute.toLowerCase().includes("light")) {
                return "light";
            }
        }

        if (
            root.classList.contains("dark-mode") ||
            body.classList.contains("dark-mode") ||
            root.classList.contains("dark-theme") ||
            body.classList.contains("dark-theme")
        ) {
            return "dark";
        }

        if (
            root.classList.contains("light-mode") ||
            body.classList.contains("light-mode") ||
            root.classList.contains("light-theme") ||
            body.classList.contains("light-theme")
        ) {
            return "light";
        }

        // Check the existing theme toggle icon.
        const themeIcon = document.getElementById("themeIcon");

        if (themeIcon) {

            if (themeIcon.classList.contains("bi-sun")) {
                return "dark";
            }

            if (themeIcon.classList.contains("bi-moon-stars")) {
                return "light";
            }
        }

        return "light";
    }


    function updateThemeButtons() {

        if (!lightThemeBtn || !darkThemeBtn) {
            return;
        }

        const currentTheme = getCurrentTheme();

        lightThemeBtn.classList.toggle(
            "active",
            currentTheme === "light"
        );

        darkThemeBtn.classList.toggle(
            "active",
            currentTheme === "dark"
        );
    }


    function selectTheme(selectedTheme) {

        const currentTheme = getCurrentTheme();

        // Do not toggle if the requested theme is already active.
        if (currentTheme === selectedTheme) {
            updateThemeButtons();
            return;
        }

        /*
         * Reuse the existing theme toggle from app.js.
         */

        if (themeToggle) {

            themeToggle.click();

            window.setTimeout(updateThemeButtons, 100);

        } else {

            console.warn("Theme toggle button was not found.");

        }
    }


    if (lightThemeBtn) {
        lightThemeBtn.addEventListener("click", () => {
            selectTheme("light");
        });
    }

    if (darkThemeBtn) {
        darkThemeBtn.addEventListener("click", () => {
            selectTheme("dark");
        });
    }

    // Set the initial selected theme.
    updateThemeButtons();


    // ------------------------------------
    // 3. Settings Section Navigation
    // ------------------------------------

    const navigationLinks = document.querySelectorAll(".settings-nav-item");

    const settingsSections = document.querySelectorAll(
        ".settings-card[id]"
    );


    function setActiveNavigation(sectionId) {

        navigationLinks.forEach(link => {

            const targetId = link.getAttribute("href").substring(1);

            link.classList.toggle(
                "active",
                targetId === sectionId
            );

        });
    }


    // Update active navigation when clicked.
    navigationLinks.forEach(link => {

        link.addEventListener("click", () => {

            const sectionId = link.getAttribute("href").substring(1);

            setActiveNavigation(sectionId);

        });

    });


    // Update active navigation while scrolling.
    if ("IntersectionObserver" in window) {

        const observer = new IntersectionObserver(entries => {

            const visibleSections = entries
                .filter(entry => entry.isIntersecting)
                .sort((a, b) =>
                    b.intersectionRatio - a.intersectionRatio
                );

            if (visibleSections.length > 0) {

                setActiveNavigation(
                    visibleSections[0].target.id
                );

            }

        }, {
            root: null,
            rootMargin: "-100px 0px -55% 0px",
            threshold: [0, 0.2, 0.5]
        });

        settingsSections.forEach(section => {
            observer.observe(section);
        });

    }


    // ========================================
    // 4. CHANGE PASSWORD
    // ========================================

    const changePasswordBtn = document.getElementById("changePasswordBtn");

    const changePasswordForm = document.getElementById("changePasswordForm");

    const passwordModalElement = document.getElementById(
        "changePasswordModal"
    );

    const currentPassword = document.getElementById("currentPassword");

    const newPassword = document.getElementById("newPassword");

    const confirmNewPassword = document.getElementById(
        "confirmNewPassword"
    );

    const passwordMessage = document.getElementById("passwordMessage");

    const updatePasswordBtn = document.getElementById("updatePasswordBtn");


    if (
        changePasswordBtn &&
        changePasswordForm &&
        passwordModalElement &&
        currentPassword &&
        newPassword &&
        confirmNewPassword &&
        passwordMessage &&
        updatePasswordBtn
    ) {

        // Initialize Bootstrap Modal.
        const passwordModal = bootstrap.Modal.getOrCreateInstance(
            passwordModalElement
        );


        // ------------------------------------
        // Open Change Password Modal
        // ------------------------------------

        changePasswordBtn.addEventListener("click", () => {

            changePasswordForm.reset();

            passwordMessage.className = "alert d-none mb-0";
            passwordMessage.textContent = "";

            passwordModal.show();

        });


        // ------------------------------------
        // Show Success / Error Message
        // ------------------------------------

        function showPasswordMessage(message, type) {

            passwordMessage.className = `alert alert-${type} mb-0`;

            passwordMessage.textContent = message;

        }


        // ------------------------------------
        // Submit Change Password
        // ------------------------------------

        changePasswordForm.addEventListener("submit", async (event) => {

            event.preventDefault();

            const current = currentPassword.value;

            const newPass = newPassword.value;

            const confirmPass = confirmNewPassword.value;

            // Hide previous message.
            passwordMessage.className = "alert d-none mb-0";

            passwordMessage.textContent = "";


            // Frontend validation.
            if (!current || !newPass || !confirmPass) {

                showPasswordMessage(
                    "Please fill in all password fields.",
                    "danger"
                );

                return;
            }


            if (newPass !== confirmPass) {

                showPasswordMessage(
                    "New password and confirmation do not match.",
                    "danger"
                );

                return;
            }


            if (current === newPass) {

                showPasswordMessage(
                    "New password must be different from current password.",
                    "danger"
                );

                return;
            }


            // Prevent multiple submissions.
            updatePasswordBtn.disabled = true;

            updatePasswordBtn.textContent = "Updating...";


            try {

                const response = await authenticatedRequest(
                    "/auth/change-password",
                    {
                        method: "PATCH",

                        body: JSON.stringify({
                            currentPassword: current,
                            newPassword: newPass,
                            confirmNewPassword: confirmPass
                        })
                    }
                );


                // Show success message.
                showPasswordMessage(
                    response.message || "Password changed successfully!",
                    "success"
                );


                // Clear password fields.
                changePasswordForm.reset();


                // Close modal after success.
                window.setTimeout(() => {

                    passwordModal.hide();

                }, 1200);


            } catch (error) {

                console.error("Change password error:", error);

                showPasswordMessage(
                    error.message ||
                    "Failed to change password. Please try again.",
                    "danger"
                );

            } finally {

                updatePasswordBtn.disabled = false;

                updatePasswordBtn.textContent = "Update Password";

            }

        });


        // Clear form and message when modal is closed.
        passwordModalElement.addEventListener("hidden.bs.modal", () => {

            changePasswordForm.reset();

            passwordMessage.className = "alert d-none mb-0";

            passwordMessage.textContent = "";

        });

    }

});
