
document.addEventListener("DOMContentLoaded", () => {

    // ========================================
    // 1. DOM Elements
    // ========================================

    const createProjectForm = document.getElementById("createProjectForm");
    const createProjectModal = document.getElementById("createProjectModal");

    const projectNameInput = document.getElementById("projectName");
    const projectKeyInput = document.getElementById("projectKey");
    const projectDescriptionInput = document.getElementById("projectDescription");

    const createProjectError = document.getElementById("createProjectError");
    const saveProjectBtn = document.getElementById("saveProjectBtn");

    const projectsContainer = document.getElementById("projectsContainer");
    const projectSearch = document.getElementById("projectSearch");
    const projectStatusFilter = document.getElementById("projectStatusFilter");
    const resetProjectFilters = document.getElementById("resetProjectFilters");
    const projectCount = document.getElementById("projectCount");


    // Store projects from API
    let myProjects = [];


    // ========================================
    // 2. Create Project
    // ========================================

    if (createProjectForm) {

        createProjectForm.addEventListener("submit", async (event) => {

            event.preventDefault();

            const projectName = projectNameInput.value.trim();
            const projectKey = projectKeyInput.value.trim();
            const description = projectDescriptionInput.value.trim();

            createProjectError.classList.add("d-none");
            createProjectError.textContent = "";

            if (!projectName || !projectKey || !description) {
                showCreateProjectError("Please fill in all required fields.");
                return;
            }

            saveProjectBtn.disabled = true;
            saveProjectBtn.innerHTML = `
                <span class="spinner-border spinner-border-sm me-2"></span>
                Creating...
            `;

            try {

                const project = await authenticatedRequest("/projects", {
                    method: "POST",
                    body: JSON.stringify({
                        projectName,
                        projectKey,
                        description
                    })
                });

                console.log("Project Created Successfully:", project);

                createProjectForm.reset();

                const modalInstance =
                    bootstrap.Modal.getInstance(createProjectModal);

                if (modalInstance) {
                    modalInstance.hide();
                }

                alert("Project created successfully!");

                // Reload project list
                await loadMyProjects();

            } catch (error) {

                console.error("Create Project Error:", error);

                showCreateProjectError(
                    error.message || "Unable to create project."
                );

            } finally {

                saveProjectBtn.disabled = false;
                saveProjectBtn.innerHTML = `
                    <i class="bi bi-plus-lg me-1"></i>
                    Create Project
                `;
            }
        });
    }


    // ========================================
    // 3. Search and Filter Events
    // ========================================

    if (projectSearch) {
        projectSearch.addEventListener("input", applyProjectFilters);
    }

    if (projectStatusFilter) {
        projectStatusFilter.addEventListener("change", applyProjectFilters);
    }

    if (resetProjectFilters) {
        resetProjectFilters.addEventListener("click", () => {

            if (projectSearch) {
                projectSearch.value = "";
            }

            if (projectStatusFilter) {
                projectStatusFilter.value = "ALL";
            }

            applyProjectFilters();
        });
    }

    // ========================================
    // 4. Search and Filter Projects
    // ========================================

    function applyProjectFilters() {

        const searchTerm = projectSearch.value.trim().toLowerCase();
        const selectedStatus = projectStatusFilter.value;

        const filteredProjects = myProjects.filter(project => {

            // Search by project name, key, or description
            const matchesSearch =
                (project.projectName || "").toLowerCase().includes(searchTerm) ||
                (project.projectKey || "").toLowerCase().includes(searchTerm) ||
                (project.projectDescription || "").toLowerCase().includes(searchTerm);

            // Filter by project status
            const matchesStatus =
                selectedStatus === "ALL" ||
                project.projectStatus === selectedStatus;

            return matchesSearch && matchesStatus;
        });

        renderProjects(filteredProjects);

        projectCount.textContent =
            `Showing ${filteredProjects.length} projects`;
    }


    // ========================================
    // 5. Display Create Project Error
    // ========================================

    function showCreateProjectError(message) {

        createProjectError.textContent = message;
        createProjectError.classList.remove("d-none");
    }


    // ========================================
    // 6. Escape HTML
    // ========================================

    function escapeHTML(value) {

        return String(value ?? "").replace(/[&<>"']/g, character => {

            const characters = {
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#039;"
            };

            return characters[character];
        });
    }


    // ========================================
    // 7. Get Profile Image URL
    // ========================================

    function getProfileImageUrl(profileImage) {

        // Default profile image
        const defaultImage = "assets/images/default-profile.png";

        if (
            !profileImage ||
            typeof profileImage !== "string" ||
            !profileImage.trim()
        ) {
            return defaultImage;
        }

        const imagePath = profileImage.trim();

        // If image URL is already absolute
        if (
            imagePath.startsWith("http://") ||
            imagePath.startsWith("https://")
        ) {
            return imagePath;
        }

        // Convert backend image path to full URL
        return `http://localhost:8080${imagePath.startsWith("/") ? "" : "/"}${imagePath}`;
    }


    // ========================================
    // 8. Load Project Members
    // ========================================

    async function loadProjectMembers(projectId) {

        try {

            const members = await authenticatedRequest(
                `/project-members/project/${projectId}`
            );

            // Debug: Check members API response
            console.log(`Project ${projectId} Members:`, members);

            return Array.isArray(members) ? members : [];

        } catch (error) {

            console.error(
                `Failed to load members for project ${projectId}:`,
                error
            );

            return [];
        }
    }


    // ========================================
    // 9. Render Project Cards
    // ========================================

    async function renderProjects(filteredProjects = []) {

        if (!Array.isArray(filteredProjects) || filteredProjects.length === 0) {

            projectsContainer.innerHTML = `
                <div class="project-empty-state">
                    <i class="bi bi-folder2-open"></i>
                    <p>No projects found.</p>
                </div>
            `;

            return;
        }

        projectsContainer.innerHTML = `
            <div class="project-empty-state">
                <div class="spinner-border text-primary" role="status"></div>
                <p>Loading projects...</p>
            </div>
        `;

        // Load members for each project
        const projectsWithMembers = await Promise.all(
            filteredProjects.map(async (project) => {

                const members = await loadProjectMembers(project.projectId);

                return {
                    ...project,
                    members
                };
            })
        );

        projectsContainer.innerHTML = projectsWithMembers.map(project => {

            const status = project.projectStatus || "ACTIVE";

            const memberHtml = project.members.length > 0
                ? project.members.map(member => {

                    const username = escapeHTML(member.username);
                    const imageUrl = getProfileImageUrl(member.profileImage);

                    // Debug: Check profile image information
                    console.log("Member:", member.username);
                    console.log("Profile Image:", member.profileImage);
                    console.log("Image URL:", imageUrl);

                    return `
                        <div class="project-member">

                            <img
                                src="${escapeHTML(imageUrl)}"
                                alt="${username}"
                                title="${username}"
                                class="project-member-avatar"
                                onerror="this.onerror=null; this.src='assets/images/default-profile.png';"
                            >

                        </div>
                    `;
                }).join("")
                : `<span class="text-muted small">No members</span>`;


            return `
    <div class="project-card">

        <!-- Card Header -->
        <div class="project-card-header">

            <span class="project-key">
                ${escapeHTML(project.projectKey)}
            </span>

            <span class="project-status ${status.toLowerCase()}">
                ${escapeHTML(status)}
            </span>

        </div>

        <!-- Project Information -->
        <div class="project-card-body">

            <h5 class="project-name">
                ${escapeHTML(project.projectName)}
            </h5>

            <p class="project-description">
                ${escapeHTML(project.projectDescription || "No description provided.")}
            </p>

            <div class="d-flex justify-content-between mt-3">

                <div class="project-created-date">
                    <p class="created-time">
                        <i class="bi bi-calendar3"></i>
                        Created: ${project.createdAt
                    ? new Date(project.createdAt).toLocaleDateString("en-GB", {
                        day: "2-digit",
                        month: "short",
                        year: "numeric"
                    })
                    : "N/A"}
                    </p>
                </div>

                <div class="project-open-bugs">
                    <strong>${project.openBugs ?? 0}</strong>
                    <span>Open</span>
                </div>

                <div class="project-resolved-bugs">
                    <strong>${project.resolvedBugs ?? 0}</strong>
                    <span>Resolved</span>
                </div>

            </div>

        </div>
        <!-- End Project Information -->

        <!-- Card Footer -->
        <div class="project-card-footer">

            <div class="project-members-section">

                <div class="project-members-list">
                    ${memberHtml}
                </div>

                <span class="project-member-count">
                    ${project.members.length} Members
                </span>

            </div>

            <a
                href="project_details.html?id=${encodeURIComponent(project.projectId)}"
                class="project-details-link"
                data-project-id="${project.projectId}"
            >
                Details
                <i class="bi bi-arrow-right"></i>
            </a>

        </div>
        <!-- End Card Footer -->

    </div>
    <!-- End Project Card -->
`;

        }).join("");
    }
    //Event Listener
    projectsContainer.addEventListener("click", function (event) {

        const detailsLink = event.target.closest(".project-details-link");

        if (!detailsLink) return;

        const projectId = detailsLink.dataset.projectId;

        const selectedProject = myProjects.find(
            project => String(project.projectId) === String(projectId)
        );

        if (!selectedProject) {
            alert("Project information not found.");
            return;
        }

        sessionStorage.setItem(
            "selectedProject",
            JSON.stringify(selectedProject)
        );
    });

    // ========================================
    // 10. Load My Projects
    // ========================================

    async function loadMyProjects() {

        try {

            projectsContainer.innerHTML = `
                <div class="project-empty-state">
                    <div class="spinner-border text-primary" role="status"></div>
                    <p>Loading projects...</p>
                </div>
            `;

            const projects = await authenticatedRequest(
                "/project-members/my-projects"
            );

            myProjects = Array.isArray(projects) ? projects : [];

            console.log("My Projects:", myProjects);

            myProjects.forEach(project => {

                console.log("Project:", project.projectName);
                console.log("Project ID:", project.projectId);
                console.log("Open Bugs:", project.openBugs);
                console.log("Resolved Bugs:", project.resolvedBugs);

            });

            // Apply search and status filters, then render projects
            applyProjectFilters();

        } catch (error) {

            console.error("Load Projects Error:", error);

            projectsContainer.innerHTML = `
                <div class="project-empty-state">
                    <i class="bi bi-exclamation-circle fs-2 text-danger"></i>
                    <p>Unable to load projects.</p>
                    <small>${escapeHTML(error.message)}</small>
                </div>
            `;

            projectCount.textContent = "Showing 0 projects";
        }
    }


    // ========================================
    // 11. Initial Load
    // ========================================

    loadMyProjects();

    window.loadMyProjects = loadMyProjects;


});
