
document.addEventListener("DOMContentLoaded", () => {

    // =====================================
    // AUTHENTICATION
    // =====================================

    if (!requireLogin()) {
        return;
    }


    // =====================================
    // DOM ELEMENTS
    // =====================================

    const totalLabels = document.getElementById("totalLabels");
    const totalLabelAssignments = document.getElementById("totalLabelAssignments");

    const labelSearch = document.getElementById("labelSearch");
    const labelsList = document.getElementById("labelsList");
    const labelsEmptyState = document.getElementById("labelsEmptyState");

    const selectedLabelName = document.getElementById("selectedLabelName");
    const selectedLabelDescription = document.getElementById("selectedLabelDescription");
    const selectedBugCount = document.getElementById("selectedBugCount");

    const bugSearch = document.getElementById("bugSearch");
    const relatedBugsContent = document.getElementById("relatedBugsContent");


    // =====================================
    // VARIABLES
    // =====================================

    let labels = [];
    let selectedLabelId = null;
    let selectedBugs = [];

    // Prevent an older request from replacing a newer selection.
    let selectionRequestId = 0;


    // =====================================
    // HELPER FUNCTIONS
    // =====================================

    function escapeHTML(value) {

        return String(value ?? "").replace(/[&<>"']/g, (char) => {

            const entities = {
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#039;"
            };

            return entities[char];
        });
    }


    function getStatusClass(status) {

        const statusClasses = {
            OPEN: "bg-info-subtle text-info-emphasis",
            IN_PROGRESS: "bg-warning-subtle text-warning-emphasis",
            RESOLVED: "bg-success-subtle text-success-emphasis",
            CLOSED: "bg-secondary-subtle text-secondary-emphasis"
        };

        return statusClasses[status] ||
            "bg-secondary-subtle text-secondary-emphasis";
    }


    function getPriorityClass(priority) {

        const priorityClasses = {
            LOW: "bg-secondary-subtle text-secondary-emphasis",
            MEDIUM: "bg-info-subtle text-info-emphasis",
            HIGH: "bg-warning-subtle text-warning-emphasis",
            CRITICAL: "bg-danger-subtle text-danger-emphasis"
        };

        return priorityClasses[priority] ||
            "bg-secondary-subtle text-secondary-emphasis";
    }


    function showBugMessage(icon, title, message) {

        relatedBugsContent.innerHTML = `
            <div class="related-bugs-empty">
                <i class="bi ${icon}"></i>
                <h6>${escapeHTML(title)}</h6>
                <p>${escapeHTML(message)}</p>
            </div>
        `;
    }


    // =====================================
    // LOAD ALL LABELS
    // =====================================

    async function loadLabels() {

        try {

            labelsList.innerHTML = `
                <div class="labels-loading">
                    <div class="spinner-border spinner-border-sm text-primary"
                         role="status"></div>
                    <span>Loading labels...</span>
                </div>
            `;

            const response = await authenticatedRequest("/labels");

            labels = Array.isArray(response) ? response : [];

            updateSummary();

            renderLabels(labels);

            // Automatically select the first label.
            if (labels.length > 0) {

                selectLabel(labels[0]);

            } else {

                selectedLabelId = null;

                selectedLabelName.textContent = "No labels available";
                selectedLabelDescription.textContent =
                    "There are currently no labels to browse.";

                selectedBugCount.textContent = "0 bugs";
                bugSearch.disabled = true;

                showBugMessage(
                    "bi-tags",
                    "No labels available",
                    "Labels will appear here when they are available."
                );
            }

        } catch (error) {

            console.error("Failed to load labels:", error);

            labelsList.innerHTML = `
                <div class="text-center text-danger py-4">
                    <i class="bi bi-exclamation-circle fs-4"></i>
                    <p class="small mt-2 mb-0">
                        Failed to load labels. Please try again.
                    </p>
                </div>
            `;

            selectedLabelName.textContent = "Unable to load labels";
            selectedLabelDescription.textContent =
                "Please refresh the page and try again.";

            showBugMessage(
                "bi-exclamation-circle",
                "Unable to load labels",
                "Please try again later."
            );
        }
    }


    // =====================================
    // UPDATE SUMMARY
    // =====================================

    function updateSummary() {

        const labelCount = labels.length;

        const assignmentCount = labels.reduce((total, label) => {

            return total + (Number(label.bugCount) || 0);

        }, 0);

        totalLabels.textContent = labelCount;
        totalLabelAssignments.textContent = assignmentCount;
    }


    // =====================================
    // RENDER LABEL LIST
    // =====================================

    function renderLabels(labelList) {

        labelsList.innerHTML = "";

        if (labelList.length === 0) {

            labelsEmptyState.classList.remove("d-none");

            const emptyTitle = labelsEmptyState.querySelector("h5");
            const emptyText = labelsEmptyState.querySelector("p");

            if (labels.length === 0) {

                emptyTitle.textContent = "No labels found";
                emptyText.textContent =
                    "There are currently no labels available.";

            } else {

                emptyTitle.textContent = "No matching labels";
                emptyText.textContent =
                    "Try searching with a different label name.";
            }

            return;
        }

        labelsEmptyState.classList.add("d-none");

        labelList.forEach((label) => {

            const button = document.createElement("button");

            button.type = "button";

            button.className = "label-list-item";

            if (Number(label.id) === Number(selectedLabelId)) {
                button.classList.add("active");
            }

            button.dataset.labelId = label.id;

            button.innerHTML = `
                <span class="label-list-name">
                    <span class="label-name-dot"></span>
                    ${escapeHTML(label.name)}
                </span>

                <span class="label-bug-count">
                    ${Number(label.bugCount) || 0}
                </span>
            `;

            labelsList.appendChild(button);
        });
    }


    // =====================================
    // SELECT LABEL
    // =====================================

    async function selectLabel(label) {

        selectedLabelId = label.id;

        selectedBugs = [];

        const currentRequestId = ++selectionRequestId;

        // Update selected label heading.
        selectedLabelName.textContent = label.name;

        selectedLabelDescription.textContent =
            "Bugs associated with this label.";

        selectedBugCount.textContent =
            `${Number(label.bugCount) || 0} bugs`;

        // Reset bug search.
        bugSearch.value = "";
        bugSearch.disabled = false;

        // Update active label.
        renderLabels(
            labels.filter((item) => {

                return String(item.name ?? "")
                    .toLowerCase()
                    .includes(labelSearch.value.trim().toLowerCase());

            })
        );

        // Show loading.
        relatedBugsContent.innerHTML = `
            <div class="text-center py-5">
                <div class="spinner-border spinner-border-sm text-primary"
                     role="status"></div>

                <p class="text-muted small mt-3 mb-0">
                    Loading related bugs...
                </p>
            </div>
        `;

        const bugIds = Array.isArray(label.bugIds)
            ? label.bugIds
            : [];

        if (bugIds.length === 0) {

            showBugMessage(
                "bi-bug",
                "No related bugs",
                "No bugs are assigned to this label yet."
            );

            return;
        }

        try {

            // Request details for each bug ID.
            const results = await Promise.allSettled(

                bugIds.map((bugId) => {

                    return authenticatedRequest(`/bugs/${bugId}`);

                })

            );

            // Ignore results from an older label selection.
            if (currentRequestId !== selectionRequestId) {
                return;
            }

            const bugs = results
                .filter((result) => result.status === "fulfilled")
                .map((result) => result.value)
                .filter((bug) => bug && bug.active !== false);

            const failedCount = results.length - bugs.length;

            selectedBugs = bugs;

            if (bugs.length === 0) {

                if (failedCount > 0) {

                    showBugMessage(
                        "bi-exclamation-circle",
                        "Unable to load related bugs",
                        "The related bugs could not be loaded. Please try again."
                    );

                } else {

                    showBugMessage(
                        "bi-bug",
                        "No related bugs",
                        "No active bugs are available for this label."
                    );
                }

                selectedBugCount.textContent = "0 bugs";

                return;
            }

            // Display successfully loaded bugs.
            renderRelatedBugs(selectedBugs);

        } catch (error) {

            if (currentRequestId !== selectionRequestId) {
                return;
            }

            console.error("Failed to load related bugs:", error);

            showBugMessage(
                "bi-exclamation-circle",
                "Unable to load bugs",
                "Something went wrong. Please try again."
            );
        }
    }


    // =====================================
    // RENDER RELATED BUGS
    // =====================================

    function renderRelatedBugs(bugs) {

        relatedBugsContent.innerHTML = "";

        selectedBugCount.textContent =
            `${bugs.length} ${bugs.length === 1 ? "bug" : "bugs"}`;

        if (bugs.length === 0) {

            showBugMessage(
                "bi-search",
                "No matching bugs",
                "Try searching with a different keyword."
            );

            return;
        }

        const list = document.createElement("div");

        list.className = "related-bugs-list";

        bugs.forEach((bug) => {

            const bugKey =
                bug.projectKey && bug.issueNumber
                    ? `${bug.projectKey}-${bug.issueNumber}`
                    : `Bug #${bug.id}`;

            const item = document.createElement("div");

            item.className = "related-bug-item";

            item.dataset.bugId = bug.id;

            item.setAttribute("role", "link");
            item.setAttribute("tabindex", "0");

            item.setAttribute(
                "aria-label",
                `View bug ${bug.title}`
            );

            item.innerHTML = `
                <div class="related-bug-icon">
                    <i class="bi bi-bug"></i>
                </div>

                <div class="related-bug-details">

                    <div class="related-bug-top">

                        <strong class="related-bug-title">
                            ${escapeHTML(bug.title)}
                        </strong>

                        <small class="related-bug-key">
                            ${escapeHTML(bugKey)}
                        </small>

                    </div>

                    <div class="related-bug-meta">

                        <span class="badge ${getStatusClass(bug.status)}">
                            ${escapeHTML(bug.status)}
                        </span>

                        <span class="badge ${getPriorityClass(bug.priority)}">
                            ${escapeHTML(bug.priority)}
                        </span>

                        <span class="badge bg-light text-dark border">
                            ${escapeHTML(bug.severity)}
                        </span>

                    </div>

                    <small class="related-bug-project">
                        <i class="bi bi-folder2 me-1"></i>
                        ${escapeHTML(bug.projectName || "Unknown Project")}
                    </small>

                </div>

                <div class="align-self-center text-muted">
                    <i class="bi bi-chevron-right"></i>
                </div>
            `;

            list.appendChild(item);
        });

        relatedBugsContent.appendChild(list);
    }


    // =====================================
    // SEARCH LABELS
    // =====================================

    labelSearch.addEventListener("input", () => {

        const keyword = labelSearch.value.trim().toLowerCase();

        const filteredLabels = labels.filter((label) => {

            return String(label.name ?? "")
                .toLowerCase()
                .includes(keyword);
        });

        renderLabels(filteredLabels);
    });


    // =====================================
    // LABEL LIST CLICK
    // =====================================

    labelsList.addEventListener("click", (event) => {

        const button = event.target.closest(".label-list-item");

        if (!button) {
            return;
        }

        const labelId = Number(button.dataset.labelId);

        const label = labels.find((item) => {

            return Number(item.id) === labelId;

        });

        if (!label) {
            return;
        }

        selectLabel(label);
    });


    // =====================================
    // SEARCH RELATED BUGS
    // =====================================

    bugSearch.addEventListener("input", () => {

        const keyword = bugSearch.value.trim().toLowerCase();

        const filteredBugs = selectedBugs.filter((bug) => {

            const searchableText = [
                bug.title,
                bug.description,
                bug.projectName,
                bug.projectKey,
                bug.issueNumber,
                bug.status,
                bug.priority,
                bug.severity
            ].join(" ").toLowerCase();

            return searchableText.includes(keyword);
        });

        renderRelatedBugs(filteredBugs);
    });


    // =====================================
    // OPEN BUG DETAIL PAGE
    // =====================================

    function openBugDetails(item) {

        const bugId = item.dataset.bugId;

        if (!bugId) {
            return;
        }

        window.location.href =
            `bug-details.html?id=${encodeURIComponent(bugId)}`;
    }


    relatedBugsContent.addEventListener("click", (event) => {

        const item = event.target.closest(".related-bug-item");

        if (!item) {
            return;
        }

        openBugDetails(item);
    });


    relatedBugsContent.addEventListener("keydown", (event) => {

        if (event.key !== "Enter" && event.key !== " ") {
            return;
        }

        const item = event.target.closest(".related-bug-item");

        if (!item) {
            return;
        }

        event.preventDefault();

        openBugDetails(item);
    });


    // =====================================
    // INITIALIZE PAGE
    // =====================================

    loadLabels();

});
