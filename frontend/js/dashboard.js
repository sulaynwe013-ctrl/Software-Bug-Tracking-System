
// ========================================
// 1. Load Dashboard Summary
// ========================================

async function loadDashboardSummary() {

    try {

        const summary = await authenticatedRequest("/dashboard/summary");

        // Total Projects
        const totalProjects = document.getElementById("totalProjects");
        if (totalProjects) {
            totalProjects.textContent = summary.totalProjects;
        }

        // Total Bugs
        const totalBugs = document.getElementById("totalBugs");
        if (totalBugs) {
            totalBugs.textContent = summary.totalBugs;
        }

        // Open Bugs
        const openBugs = document.getElementById("openBugs");
        if (openBugs) {
            openBugs.textContent = summary.openBugs;
        }

        // Resolved Bugs
        const resolvedBugs = document.getElementById("resolvedBugs");
        if (resolvedBugs) {
            resolvedBugs.textContent = summary.resolvedBugs;
        }

    } catch (error) {

        console.error("Dashboard Summary Error:", error);

    }
}

loadDashboardSummary();


// ========================================
// 2. Escape HTML (Prevent XSS)
// ========================================

function escapeHTML(value) {

    return String(value ?? "").replace(/[&<>"']/g, character => {

        const entities = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        };

        return entities[character];
    });
}


// ========================================
// 3. Load Recent Projects and Recent Bugs
// ========================================

async function loadDashboardRecent() {

    const projectsTable = document.getElementById("recentProjectsTable");
    const bugsTable = document.getElementById("recentBugsTable");

    if (!projectsTable || !bugsTable) return;

    try {

        const data = await authenticatedRequest("/dashboard/recent");

        // ------------------------------------
        // Recent Projects
        // ------------------------------------

        if (data.recentProjects && data.recentProjects.length > 0) {

            projectsTable.innerHTML = data.recentProjects.map(project => `
                <tr>
                    <td>
                        <strong>${escapeHTML(project.projectName)}</strong>
                    </td>

                    <td>
                        ${escapeHTML(project.projectDescription || "No description")}
                    </td>

                    <td>
         <span class="badge ${project.projectStatus === "ACTIVE"
                    ? "bg-success"
                    : "bg-secondary"
                }">
    ${escapeHTML(project.projectStatus || "UNKNOWN")}
</span>
                    </td>
                </tr>
            `).join("");

        } else {

            projectsTable.innerHTML = `
                <tr>
                    <td colspan="3" class="text-center text-muted py-3">
                        No recent projects found.
                    </td>
                </tr>
            `;
        }


        // ------------------------------------
        // Recent Bugs
        // ------------------------------------

        if (data.recentBugs && data.recentBugs.length > 0) {

            bugsTable.innerHTML = data.recentBugs.map(bug => {

                // Severity Badge
                const severityClass = {
                    MINOR: "bg-secondary",
                    MODERATE: "bg-info text-dark",
                    MAJOR: "bg-warning text-dark",
                    CRITICAL: "bg-danger"
                };

                // Priority Badge
                const priorityClass = {
                    LOW: "bg-secondary",
                    MEDIUM: "bg-info text-dark",
                    HIGH: "bg-warning text-dark",
                    CRITICAL: "bg-danger"
                };

                // Status Badge
                const statusClass = {
                    OPEN: "bg-primary",
                    IN_PROGRESS: "bg-warning text-dark",
                    RESOLVED: "bg-success",
                    CLOSED: "bg-secondary"
                };

                // Updated Date
                const updatedDate = bug.updatedAt
                    ? new Date(bug.updatedAt).toLocaleDateString()
                    : "-";

                return `
                    <tr>
                        <!-- Bug ID -->
                        <td>
                            <a href="bug-details.html?id=${encodeURIComponent(bug.id)}"
                               class="bug-id">
                                ${escapeHTML(bug.issueNumber || `#${bug.id}`)}
                            </a>
                        </td>

                        <!-- Bug Title -->
                        <td>
                            <strong>${escapeHTML(bug.title)}</strong>
                        </td>

                        <!-- Project -->
                        <td>
                            ${escapeHTML(bug.projectName || "-")}
                        </td>

                        <!-- Severity -->
                        <td>
                            <span class="badge ${severityClass[bug.severity] || "bg-secondary"}">
                                ${escapeHTML(bug.severity || "-")}
                            </span>
                        </td>

                        <!-- Priority -->
                        <td>
                            <span class="badge ${priorityClass[bug.priority] || "bg-secondary"}">
                                ${escapeHTML(bug.priority || "-")}
                            </span>
                        </td>

                        <!-- Assignee -->
                        <td>
                            ${escapeHTML(bug.assigneeName || "Unassigned")}
                        </td>

                        <!-- Updated -->
                        <td>
                            ${escapeHTML(updatedDate)}
                        </td>

                        <!-- Status -->
                        <td>
                            <span class="badge ${statusClass[bug.status] || "bg-secondary"}">
                                ${escapeHTML(bug.status || "-").replace("_", " ")}
                            </span>
                        </td>
                    </tr>
                `;

            }).join("");

        } else {

            bugsTable.innerHTML = `
                <tr>
                    <td colspan="8" class="text-center text-muted py-3">
                        No recent bugs found.
                    </td>
                </tr>
            `;
        }
    } catch (error) {

        console.error("Dashboard Recent Data Error:", error);

        projectsTable.innerHTML = `
            <tr>
                <td colspan="3" class="text-center text-danger py-3">
                    Unable to load recent projects.
                </td>
            </tr>
        `;

        bugsTable.innerHTML = `
            <tr>
                <td colspan="4" class="text-center text-danger py-3">
                    Unable to load recent bugs.
                </td>
            </tr>
        `;
    }
}

// Load Recent Data
loadDashboardRecent();


