document.addEventListener("DOMContentLoaded", () => {

    // Check authentication
    if (!requireLogin()) return;

    const currentUser = getCurrentUser();

    if (!currentUser || !currentUser.userId) {
        console.error("Unable to identify logged-in user.");
        return;
    }

    // DOM Elements
    const assignedContainer = document.getElementById("assignedBugsContainer");
    const createdContainer = document.getElementById("createdBugsContainer");
    const recentContainer = document.getElementById("recentBugsContainer");

    const assignedCount = document.getElementById("assignedBugCount");
    const createdCount = document.getElementById("createdBugCount");
    const recentCount = document.getElementById("recentBugCount");

    const searchInput = document.getElementById("bugSearch");
    const statusFilter = document.getElementById("bugStatusFilter");
    const priorityFilter = document.getElementById("bugPriorityFilter");
    const resetButton = document.getElementById("resetBugFilters");

    let allBugs = [];

    // ==============================
    // LOAD ALL BUGS
    // ==============================

    async function loadBugs() {

        try {

            const bugs = await authenticatedRequest("/bugs");

            allBugs = Array.isArray(bugs) ? bugs : [];

            renderBugs();

        } catch (error) {

            console.error("Failed to load bugs:", error);

            showError(assignedContainer, "Unable to load assigned bugs.");
            showError(createdContainer, "Unable to load created bugs.");
            showError(recentContainer, "Unable to load recently updated bugs.");

        }
    }


    // ==============================
    // FILTER BUGS
    // ==============================

    function getFilteredBugs() {

        const keyword = searchInput.value.trim().toLowerCase();
        const selectedStatus = statusFilter.value;
        const selectedPriority = priorityFilter.value;

        return allBugs.filter(bug => {

            const issueKey = `${bug.projectKey || ""}-${bug.issueNumber || ""}`;

            const searchText = [
                bug.title,
                bug.description,
                issueKey,
                bug.projectName,
                bug.projectKey
            ].join(" ").toLowerCase();

            const matchesSearch = !keyword || searchText.includes(keyword);

            const matchesStatus =
                selectedStatus === "ALL" ||
                bug.status === selectedStatus;

            const matchesPriority =
                selectedPriority === "ALL" ||
                bug.priority === selectedPriority;

            return matchesSearch && matchesStatus && matchesPriority;
        });
    }


    // ==============================
    // RENDER ALL SECTIONS
    // ==============================

    function renderBugs() {

        const filteredBugs = getFilteredBugs();

        const userId = Number(currentUser.userId);

        // Assigned to Me
        const assignedBugs = filteredBugs.filter(
            bug => Number(bug.assigneeId) === userId
        );

        // Created by Me
        const createdBugs = filteredBugs.filter(
            bug => Number(bug.reporterId) === userId
        );

        // Recently Updated (Latest 5 Bugs Only)
        const recentlyUpdatedBugs = [...filteredBugs]
            .sort((a, b) => {
                return new Date(b.updatedAt || b.createdAt || 0) -
                    new Date(a.updatedAt || a.createdAt || 0);
            })
            .slice(0, 5);

        renderBugList(
            assignedContainer,
            assignedBugs,
            "No bugs are currently assigned to you."
        );

        renderBugList(
            createdContainer,
            createdBugs,
            "You haven't reported any bugs yet."
        );

        renderBugList(
            recentContainer,
            recentlyUpdatedBugs,
            "No recently updated bugs found."
        );

        assignedCount.textContent = assignedBugs.length;
        createdCount.textContent = createdBugs.length;
        recentCount.textContent = recentlyUpdatedBugs.length;
    }


    // ==============================
    // RENDER BUG LIST
    // ==============================

    function renderBugList(container, bugs, emptyMessage) {

        if (!bugs.length) {

            container.innerHTML = `
                <div class="bugs-empty-state">
                    <i class="bi bi-inbox"></i>
                    <p>${emptyMessage}</p>
                </div>
            `;

            return;
        }

        container.innerHTML = bugs.map(bug => createBugCard(bug)).join("");

    }


    // ==============================
    // CREATE BUG CARD
    // ==============================

    function createBugCard(bug) {

        const issueKey = `${bug.projectKey || "BUG"}-${bug.issueNumber || bug.id}`;

        const statusClass = getStatusClass(bug.status);
        const priorityClass = getPriorityClass(bug.priority);

        const updatedDate = formatDate(bug.updatedAt || bug.createdAt);

        return `
            <div class="bug-item"
                 data-bug-id="${bug.id}"
                 onclick="openBugDetails(${bug.id})">

                <div class="bug-item-main">

                    <div class="bug-item-icon">
                        <i class="bi bi-bug"></i>
                    </div>

                    <div class="bug-item-info">

                        <div class="bug-item-title-row">
                            <span class="bug-issue-key">${escapeHTML(issueKey)}</span>
                            <h6>${escapeHTML(bug.title || "Untitled Bug")}</h6>
                        </div>

                        <div class="bug-item-meta">

                            <span>
                                <i class="bi bi-folder2"></i>
                                ${escapeHTML(bug.projectName || "Unknown Project")}
                            </span>

                            <span>
                                <i class="bi bi-person"></i>
                                ${escapeHTML(bug.assigneeName || "Unassigned")}
                            </span>

                            <span>
                                <i class="bi bi-clock"></i>
                                Updated ${updatedDate}
                            </span>

                        </div>

                    </div>

                </div>

                <div class="bug-item-badges">

                    <span class="bug-status-badge ${statusClass}">
                        ${formatLabel(bug.status)}
                    </span>

                    <span class="bug-priority-badge ${priorityClass}">
                        ${formatLabel(bug.priority)}
                    </span>

                    <i class="bi bi-chevron-right bug-item-arrow"></i>

                </div>

            </div>
        `;
    }


    // ==============================
    // STATUS CLASS
    // ==============================

    function getStatusClass(status) {

        const classes = {
            OPEN: "status-open",
            IN_PROGRESS: "status-progress",
            RESOLVED: "status-resolved",
            CLOSED: "status-closed"
        };

        return classes[status] || "";
    }


    // ==============================
    // PRIORITY CLASS
    // ==============================

    function getPriorityClass(priority) {

        const classes = {
            LOW: "priority-low",
            MEDIUM: "priority-medium",
            HIGH: "priority-high",
            CRITICAL: "priority-critical"
        };

        return classes[priority] || "";
    }


    // ==============================
    // FORMAT LABEL
    // ==============================

    function formatLabel(value) {

        if (!value) return "N/A";

        return value
            .toLowerCase()
            .replace(/_/g, " ")
            .replace(/\b\w/g, char => char.toUpperCase());
    }


    // ==============================
    // FORMAT DATE
    // ==============================

    function formatDate(dateValue) {

        if (!dateValue) return "Unknown";

        const date = new Date(dateValue);

        if (isNaN(date.getTime())) return "Unknown";

        return date.toLocaleDateString("en-US", {
            month: "short",
            day: "numeric",
            year: "numeric"
        });
    }


    // ==============================
    // ESCAPE HTML
    // ==============================

    function escapeHTML(value) {

        return String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[char]);
    }


    // ==============================
    // ERROR STATE
    // ==============================

    function showError(container, message) {

        container.innerHTML = `
            <div class="bugs-empty-state bugs-error-state">
                <i class="bi bi-exclamation-circle"></i>
                <p>${message}</p>
            </div>
        `;
    }


    // ==============================
    // SEARCH AND FILTER EVENTS
    // ==============================

    searchInput.addEventListener("input", renderBugs);

    statusFilter.addEventListener("change", renderBugs);

    priorityFilter.addEventListener("change", renderBugs);

    resetButton.addEventListener("click", () => {

        searchInput.value = "";
        statusFilter.value = "ALL";
        priorityFilter.value = "ALL";

        renderBugs();
    });


    // ==============================
    // INITIALIZE
    // ==============================

    loadBugs();

});


// ==============================
// OPEN BUG DETAILS
// ==============================

function openBugDetails(bugId) {

    window.location.href = `bug-details.html?id=${bugId}`;
}