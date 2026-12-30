
document.addEventListener("DOMContentLoaded", () => {

    // =====================================
    // DOM ELEMENTS
    // =====================================

    const profileLoading = document.getElementById("profileLoading");
    const viewProfileContent = document.getElementById("viewProfileContent");
    const profileMessage = document.getElementById("profileMessage");

    const avatarFallback = document.getElementById("avatarFallback");
    const profileImage = document.getElementById("profileImage");

    const displayFullName = document.getElementById("displayFullName");
    const displayUsername = document.getElementById("displayUsername");
    const displayEmail = document.getElementById("displayEmail");

    const usernameValue = document.getElementById("usernameValue");
    const fullNameValue = document.getElementById("fullNameValue");
    const emailValue = document.getElementById("emailValue");

    const bioContent = document.getElementById("bioContent");

    const skillsContainer = document.getElementById("skillsContainer");
    const skillCount = document.getElementById("skillCount");

    const projectCount = document.getElementById("projectCount");
    const projectContributionsList = document.getElementById("projectContributionsList");
    const projectEmptyState = document.getElementById("projectEmptyState");

    // =====================================
    // GET USER ID FROM URL
    // =====================================

    const urlParams = new URLSearchParams(window.location.search);
    const userId = urlParams.get("id");

    const DEFAULT_AVATAR = "images/user.png";

    // =====================================
    // HELPER FUNCTIONS
    // =====================================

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

    function showMessage(message, type = "danger") {
        profileMessage.className = `alert alert-${type}`;
        profileMessage.textContent = message;
        profileMessage.classList.remove("d-none");
    }

    function hideMessage() {
        profileMessage.classList.add("d-none");
    }

    function getImageUrl(image) {

        if (!image || !String(image).trim()) {
            return DEFAULT_AVATAR;
        }

        const imagePath = String(image).trim();

        // Already an absolute URL
        if (imagePath.startsWith("http://") ||
            imagePath.startsWith("https://")) {
            return imagePath;
        }

        // Use Spring Boot backend URL
        const backendUrl = API_BASE_URL.replace("/api", "");

        return `${backendUrl}${imagePath.startsWith("/") ? "" : "/"}${imagePath}`;
    }

    function setProfileImage(image) {

        const imageUrl = getImageUrl(image);

        profileImage.onload = () => {
            profileImage.hidden = false;
            avatarFallback.hidden = true;
        };

        profileImage.onerror = () => {
            profileImage.hidden = true;
            avatarFallback.hidden = false;
            profileImage.onerror = null;
            profileImage.src = DEFAULT_AVATAR;
        };

        profileImage.src = imageUrl;
    }

    function setText(element, value, fallback = "-") {
        element.textContent =
            value !== null && value !== undefined && String(value).trim()
                ? value
                : fallback;
    }

    function showSectionError(container, message) {
        container.innerHTML = `
            <div class="text-muted small py-2">
                <i class="bi bi-exclamation-circle me-1"></i>
                ${escapeHTML(message)}
            </div>
        `;
    }

    // =====================================
    // LOAD PROFILE INFORMATION
    // =====================================

    async function loadProfile() {

        const profile = await authenticatedRequest(
            `/profile/users/${encodeURIComponent(userId)}`
        );

        const fullName = profile.fullName || profile.username || "Unknown User";
        const username = profile.username || "username";
        const email = profile.email || "No email available";

        setText(displayFullName, fullName, "Unknown User");
        setText(displayUsername, `@${username}`);
        setText(displayEmail, email);

        setText(usernameValue, username);
        setText(fullNameValue, fullName);
        setText(emailValue, email);

        avatarFallback.textContent =
            String(fullName).charAt(0).toUpperCase();

        setProfileImage(profile.profileImage);

        const bio = profile.bio;

        if (bio && String(bio).trim()) {

            bioContent.innerHTML = "";

            const bioParagraph = document.createElement("p");
            bioParagraph.textContent = bio;

            bioContent.appendChild(bioParagraph);

        } else {

            bioContent.innerHTML = `
                <p class="view-bio-placeholder">
                    This member hasn't added a personal bio yet.
                </p>
            `;
        }
    }

    // =====================================
    // LOAD USER SKILLS
    // =====================================

    async function loadSkills() {

        try {

            const skills = await authenticatedRequest(
                `/skills/user/${encodeURIComponent(userId)}`
            );

            if (!Array.isArray(skills)) {
                throw new Error("Invalid skills response.");
            }

            skillCount.textContent =
                `${skills.length} ${skills.length === 1 ? "Skill" : "Skills"}`;

            if (skills.length === 0) {

                skillsContainer.innerHTML = `
                    <p class="text-muted small mb-0">
                        This member hasn't added any skills yet.
                    </p>
                `;

                return;
            }

            skillsContainer.innerHTML = skills.map(skill => {

                const skillName = escapeHTML(skill.skillName || "Unnamed Skill");

                return `
                    <span class="view-skill-item">
                        <i class="bi bi-code-slash"></i>
                        ${skillName}
                    </span>
                `;

            }).join("");

        } catch (error) {

            console.error("Load user skills error:", error);

            skillCount.textContent = "Unavailable";

            showSectionError(
                skillsContainer,
                "Unable to load this member's skills."
            );
        }
    }

    // =====================================
    // LOAD PROJECT CONTRIBUTIONS
    // =====================================

    function getProjectStatus(project) {

        const status = String(
            project.projectStatus ||
            project.status ||
            project.project?.status ||
            ""
        ).toUpperCase();

        if (project.active === false) {
            return {
                label: "Past Member",
                className: "past"
            };
        }

        if (status === "COMPLETED") {
            return {
                label: "Completed",
                className: "completed"
            };
        }

        if (status === "ACTIVE") {
            return {
                label: "Active",
                className: "active"
            };
        }

        return {
            label: status || "Unknown",
            className: "past"
        };
    }

    function createProjectCard(project) {

        const projectName =
            project.projectName ||
            project.name ||
            project.project?.projectName ||
            project.project?.name ||
            "Untitled Project";

        const projectKey =
            project.projectKey ||
            project.key ||
            project.project?.projectKey ||
            project.project?.key ||
            "";

        const projectDescription =
            project.projectDescription ||
            project.description ||
            project.project?.description ||
            "";

        const projectRole =
            project.projectRole ||
            project.role ||
            "";

        const status = getProjectStatus(project);

        const openBugs =
            project.openBugs ?? project.openBugCount;

        const resolvedBugs =
            project.resolvedBugs ?? project.resolvedBugCount;

        return `
            <div class="view-project-card">

                <div class="view-project-card-header">

                    <div>
                        <div class="view-project-name">
                            ${escapeHTML(projectName)}
                        </div>

                        ${projectKey ? `
                            <span class="view-project-key">
                                ${escapeHTML(projectKey)}
                            </span>
                        ` : ""}

                    </div>

                    <span class="view-project-status ${status.className}">
                        ${escapeHTML(status.label)}
                    </span>

                </div>

                ${projectDescription ? `
                    <p class="view-project-description">
                        ${escapeHTML(projectDescription)}
                    </p>
                ` : ""}

                <div class="view-project-meta">

                    ${projectRole ? `
                        <span class="view-project-tag">
                            <i class="bi bi-person-badge"></i>
                            ${escapeHTML(projectRole.replaceAll("_", " "))}
                        </span>
                    ` : ""}


                </div>

            </div>
        `;
    }

    async function loadProjectContributions() {

        try {

            const projects = await authenticatedRequest(
                `/project-members/user/${encodeURIComponent(userId)}`
            );

            if (!Array.isArray(projects)) {
                throw new Error("Invalid project contributions response.");
            }

            // The endpoint returns membership records.
            // Count each project only once.
            const uniqueProjects = Array.from(
                new Map(
                    projects.map(project => [
                        project.projectId ??
                        project.project?.id ??
                        project.projectName ??
                        project.id,
                        project
                    ])
                ).values()
            );

            projectCount.textContent = uniqueProjects.length;

            if (uniqueProjects.length === 0) {

                projectContributionsList.innerHTML = "";
                projectEmptyState.hidden = false;

                return;
            }

            projectEmptyState.hidden = true;

            projectContributionsList.innerHTML = uniqueProjects
                .map(createProjectCard)
                .join("");

        } catch (error) {

            console.error("Load project contributions error:", error);

            projectCount.textContent = "—";
            projectEmptyState.hidden = true;

            showSectionError(
                projectContributionsList,
                "Unable to load project contributions."
            );
        }
    }

    // =====================================
    // SIDEBAR ACTIVE SECTION
    // =====================================

    const sidebarLinks = document.querySelectorAll(".view-sidebar-link");

    sidebarLinks.forEach(link => {

        link.addEventListener("click", () => {

            sidebarLinks.forEach(item => {
                item.classList.remove("active");
            });

            link.classList.add("active");
        });
    });

    // =====================================
    // INITIALIZE PAGE
    // =====================================

    async function initializePage() {

        if (!userId || !/^\d+$/.test(userId)) {

            profileLoading.hidden = true;
            showMessage("Invalid user ID. Please return to the Members page.");
            return;
        }

        try {

            hideMessage();

            // Profile is required before displaying the page.
            await loadProfile();

            viewProfileContent.hidden = false;
            profileLoading.hidden = true;

            // Load optional sections independently.
            await Promise.allSettled([
                loadSkills(),
                loadProjectContributions()
            ]);

        } catch (error) {

            console.error("Load profile error:", error);

            profileLoading.hidden = true;

            showMessage(
                error.message || "Unable to load this member's profile."
            );
        }
    }

    initializePage();

});
