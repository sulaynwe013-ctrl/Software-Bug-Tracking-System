
document.addEventListener("DOMContentLoaded", () => {

    // ================================
    // DOM ELEMENTS
    // ================================

    const totalCollaborators = document.getElementById("totalCollaborators");
    const collaboratorsContainer = document.getElementById("collaboratorsContainer");

    const memberSearch = document.getElementById("memberSearch");
    const clearMemberSearch = document.getElementById("clearMemberSearch");

    const searchResultsSection = document.getElementById("searchResultsSection");
    const searchResultsContainer = document.getElementById("searchResultsContainer");
    const searchResultCount = document.getElementById("searchResultCount");

    let searchTimeout = null;
    let currentSearchRequest = 0;

    const DEFAULT_AVATAR = "images/user.png";

    // ================================
    // HELPER FUNCTIONS
    // ================================

    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, char => {
            const entities = {
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#39;"
            };

            return entities[char];
        });
    }

    function getProfileImage(profileImage) {
        return profileImage && profileImage.trim()
            ? escapeHTML(profileImage)
            : DEFAULT_AVATAR;
    }

    function getUserId(user) {
        // Collaborator response uses userId.
        // User search response uses id.
        return user.userId ?? user.id;
    }

    function getFullName(user) {
        return user.fullName || user.username || "Unknown User";
    }

    function createMemberCard(user) {

        const userId = getUserId(user);

        if (!userId) {
            return "";
        }

        const fullName = escapeHTML(getFullName(user));
        const username = escapeHTML(user.username || "No username");
        const email = escapeHTML(user.email || "No email available");
        const profileImage = getProfileImage(user.profileImage);

        return `
            <div class="member-card">

                <img
                    src="${profileImage}"
                    alt="${fullName}"
                    class="member-avatar"
                    onerror="this.onerror=null; this.src='${DEFAULT_AVATAR}'"
                >

                <div class="member-info">
                    <div class="member-name">${fullName}</div>
                    <span class="member-username">@${username}</span>
                    <span class="member-email">${email}</span>
                </div>

                <a
                    href="view-profile.html?id=${encodeURIComponent(userId)}"
                    class="member-profile-btn"
                >
                    <i class="bi bi-person-lines-fill"></i>
                    View Profile
                </a>

            </div>
        `;
    }

    function showEmptyState(container, icon, message) {
        container.innerHTML = `
            <div class="members-empty-state">
                <i class="bi ${icon}"></i>
                <p>${escapeHTML(message)}</p>
            </div>
        `;
    }

    function showErrorState(container, message, retryFunction) {

        container.innerHTML = `
            <div class="members-error-state">
                <i class="bi bi-exclamation-circle"></i>
                <p>${escapeHTML(message)}</p>
                <button type="button" class="members-retry-btn">
                    Try Again
                </button>
            </div>
        `;

        container.querySelector(".members-retry-btn")
            .addEventListener("click", retryFunction);
    }

    // ================================
    // LOAD COLLABORATORS
    // ================================

    async function loadCollaborators() {

        collaboratorsContainer.innerHTML = `
            <div class="members-loading">
                <div class="spinner-border text-primary" role="status"></div>
                <p>Loading collaborators...</p>
            </div>
        `;

        try {

            const collaborators = await authenticatedRequest(
                "/project-members/collaborators"
            );

            if (!Array.isArray(collaborators)) {
                throw new Error("Invalid collaborators response.");
            }

            // The backend query returns DISTINCT collaborators.
            // Therefore, each user is counted only once.
            totalCollaborators.textContent = collaborators.length;

            if (collaborators.length === 0) {

                showEmptyState(
                    collaboratorsContainer,
                    "bi-people",
                    "You haven't collaborated with anyone yet."
                );

                return;
            }

            collaboratorsContainer.innerHTML = collaborators
                .map(createMemberCard)
                .filter(Boolean)
                .join("");

            if (!collaboratorsContainer.innerHTML.trim()) {
                showEmptyState(
                    collaboratorsContainer,
                    "bi-people",
                    "No collaborator information is available."
                );
            }

        } catch (error) {

            console.error("Load collaborators error:", error);

            totalCollaborators.textContent = "—";

            showErrorState(
                collaboratorsContainer,
                error.message || "Unable to load collaborators.",
                loadCollaborators
            );
        }
    }

    // ================================
    // SEARCH USERS
    // ================================

    async function searchUsers(keyword) {

        const requestNumber = ++currentSearchRequest;

        if (!keyword.trim()) {

            searchResultsSection.classList.add("d-none");
            searchResultsContainer.innerHTML = "";
            searchResultCount.textContent = "0 users";

            return;
        }

        searchResultsSection.classList.remove("d-none");

        searchResultsContainer.innerHTML = `
            <div class="members-loading">
                <div class="spinner-border text-primary" role="status"></div>
                <p>Searching users...</p>
            </div>
        `;

        try {

            const users = await authenticatedRequest(
                `/users/search?keyword=${encodeURIComponent(keyword.trim())}`
            );

            // Ignore an older search response if a newer search has started.
            if (requestNumber !== currentSearchRequest) {
                return;
            }

            if (!Array.isArray(users)) {
                throw new Error("Invalid search response.");
            }

            searchResultCount.textContent =
                `${users.length} ${users.length === 1 ? "user" : "users"}`;

            if (users.length === 0) {

                showEmptyState(
                    searchResultsContainer,
                    "bi-search",
                    "No users found. Try another username or email."
                );

                return;
            }

            searchResultsContainer.innerHTML = users
                .map(createMemberCard)
                .filter(Boolean)
                .join("");

            if (!searchResultsContainer.innerHTML.trim()) {
                showEmptyState(
                    searchResultsContainer,
                    "bi-search",
                    "No user information is available."
                );
            }

        } catch (error) {

            if (requestNumber !== currentSearchRequest) {
                return;
            }

            console.error("Search users error:", error);

            searchResultCount.textContent = "Search failed";

            showErrorState(
                searchResultsContainer,
                error.message || "Unable to search users.",
                () => searchUsers(keyword)
            );
        }
    }

    // ================================
    // SEARCH INPUT EVENT
    // ================================

    memberSearch.addEventListener("input", () => {

        const keyword = memberSearch.value.trim();

        clearMemberSearch.classList.toggle("d-none", !keyword);

        clearTimeout(searchTimeout);

        if (!keyword) {

            currentSearchRequest++;

            searchResultsSection.classList.add("d-none");
            searchResultsContainer.innerHTML = "";
            searchResultCount.textContent = "0 users";

            return;
        }

        searchTimeout = setTimeout(() => {
            searchUsers(keyword);
        }, 400);
    });

    // ================================
    // CLEAR SEARCH
    // ================================

    clearMemberSearch.addEventListener("click", () => {

        memberSearch.value = "";

        clearMemberSearch.classList.add("d-none");

        clearTimeout(searchTimeout);

        currentSearchRequest++;

        searchResultsSection.classList.add("d-none");
        searchResultsContainer.innerHTML = "";
        searchResultCount.textContent = "0 users";

        memberSearch.focus();
    });

    // ================================
    // INITIALIZE PAGE
    // ================================

    loadCollaborators();

});
