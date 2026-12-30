
document.addEventListener("DOMContentLoaded", () => {

    const menuToggle = document.getElementById("menuToggle");
    const sidebar = document.getElementById("sidebar");
    const pageHeading = document.getElementById("pageHeading");

    // 1. Authentication Check
    if (!requireLogin()) {
        return;
    }

    // 2. Display Logged-in User
    const currentUser = getCurrentUser();
    const userNameElement = document.getElementById("userName");

    if (currentUser && userNameElement) {
        userNameElement.textContent =
            currentUser.fullName || currentUser.username;
    }

    // 3. Load Logged-in User Profile Image
    async function loadHeaderProfileImage() {

        const headerAvatar = document.getElementById("headerAvatar");

        if (!headerAvatar) return;

        try {
            const profile = await authenticatedRequest("/profile/me");

            if (profile.profileImage) {
                headerAvatar.src = new URL(
                    profile.profileImage,
                    "http://localhost:8080"
                ).href;
            } else {
                headerAvatar.src = "images/user.png";
            }

        } catch (error) {
            console.error("Unable to load profile image:", error);
            headerAvatar.src = "images/user.png";
        }
    }

    loadHeaderProfileImage();

    // 4. Open Profile Page
    const profileButton = document.getElementById("profileBtn");

    if (profileButton) {
        profileButton.addEventListener("click", () => {
            window.location.href = "profile.html";
        });
    }

    // 5. Mobile Sidebar Toggle
    if (menuToggle && sidebar) {
        menuToggle.addEventListener("click", () => {
            sidebar.classList.toggle("show");
        });
    }

    // 6. Sidebar Navigation
    const navLinks = document.querySelectorAll(".nav-link");

    navLinks.forEach(link => {
        link.addEventListener("click", event => {

            const href = link.getAttribute("href");
            const pageName = link.dataset.page;

            // Allow actual page navigation
            if (href && href !== "#") {
                return;
            }

            // Prevent default only for pages not implemented yet
            event.preventDefault();

            // Ignore links without a page name
            if (!pageName) return;

            // Update active navigation
            navLinks.forEach(item => {
                item.classList.remove("active");
            });

            link.classList.add("active");

            // Update page heading
            if (pageHeading) {
                pageHeading.textContent = pageName;
            }

            // Close mobile sidebar
            if (sidebar) {
                sidebar.classList.remove("show");
            }

            // Temporary pages
            alert(`${pageName} page will be implemented next.`);
        });
    });

    // 7. View All Links
    document.querySelectorAll(".view-all").forEach(link => {
        link.addEventListener("click", event => {

            const pageName = link.dataset.page;

            if (pageName === "Projects") {
                window.location.href = "projects.html";
                return;
            }

            if (pageName === "Bugs") {
                alert("Bugs page will be implemented next.");
            }
        });
    });

});
