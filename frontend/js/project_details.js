
// ========================================
// 1. Get Selected Project
// ========================================

const selectedProject = JSON.parse(
    sessionStorage.getItem("selectedProject")
);

const urlParams = new URLSearchParams(window.location.search);
const projectId = urlParams.get("id");

if (
    !selectedProject ||
    String(selectedProject.projectId) !== String(projectId)
) {
    alert("Project information not found.");
    window.location.href = "projects.html";
}


// ========================================
// 2. Display Project Header
// ========================================

document.getElementById("projectKey").textContent =
    selectedProject.projectKey;

document.getElementById("projectStatus").textContent =
    selectedProject.projectStatus;

document.getElementById("projectName").textContent =
    selectedProject.projectName;

document.getElementById("projectDescription").textContent =
    selectedProject.projectDescription || "No description provided.";

document.getElementById("projectCreatedAt").innerHTML = `
    <i class="bi bi-calendar3"></i>
    Created: ${selectedProject.createdAt
        ? new Date(selectedProject.createdAt).toLocaleDateString("en-GB", {
            day: "2-digit",
            month: "short",
            year: "numeric"
        })
        : "N/A"
    }
`;


// ========================================
// 3. DOM Elements
// ========================================

const reportBugBtn = document.getElementById("reportBugBtn");
const completeProjectBtn = document.getElementById("completeProjectBtn");
const projectStatusElement = document.getElementById("projectStatus");

const reportBugModalElement = document.getElementById("reportBugModal");
const reportBugForm = document.getElementById("reportBugForm");

const submitBugBtn = document.getElementById("submitBugBtn");

const bugTitleInput = document.getElementById("bugTitle");
const bugDescriptionInput = document.getElementById("bugDescription");
const bugPriorityInput = document.getElementById("bugPriority");
const bugSeverityInput = document.getElementById("bugSeverity");
const bugAssigneeInput = document.getElementById("bugAssignee");

const bugLabelList = document.getElementById("bugLabelList");
const bugLabelInput = document.getElementById("bugLabelInput");
const bugLabelCount = document.getElementById("bugLabelCount");
const addBugLabelBtn = document.getElementById("addBugLabelBtn");
const availableBugLabels = document.getElementById("availableBugLabels");

const membersTableBody = document.getElementById("membersTableBody");


// ========================================
// 4. Report Bug Modal
// ========================================

const reportBugModal = reportBugModalElement
    ? new bootstrap.Modal(reportBugModalElement)
    : null;

let bugLabels = [];
let availableLabels = [];

if (reportBugBtn && reportBugModal) {

    reportBugBtn.addEventListener("click", function () {
        reportBugModal.show();
    });

}

if (reportBugModalElement) {

    reportBugModalElement.addEventListener("show.bs.modal", function () {

        loadAvailableLabels();
        loadProjectMembersForAssignee();

    });

}


// ========================================
// 5. Project Status Management
// ========================================

function getProjectStatus() {

    return projectStatusElement
        ? projectStatusElement.textContent.trim().toUpperCase()
        : "";

}


// Show Complete button only for Project Manager
function updateProjectStatusUI(isManager = false) {

    const isActive = getProjectStatus() === "ACTIVE";

    if (completeProjectBtn) {

        completeProjectBtn.style.display =
            isManager && isActive ? "inline-block" : "none";

    }

}


// Complete Project API
if (completeProjectBtn) {

    completeProjectBtn.addEventListener("click", async function () {

        if (getProjectStatus() !== "ACTIVE") {
            return;
        }

        const confirmed = confirm(
            "Are you sure you want to complete this project?"
        );

        if (!confirmed) return;

        try {

            completeProjectBtn.disabled = true;

            completeProjectBtn.innerHTML = `
                <span class="spinner-border spinner-border-sm"></span>
                Completing...
            `;

            await authenticatedRequest(
                `/projects/${projectId}/deactivate`,
                {
                    method: "PATCH"
                }
            );

            // Update displayed status
            projectStatusElement.textContent = "COMPLETED";

            projectStatusElement.classList.remove("badge-active");
            projectStatusElement.classList.add("badge-completed");

            // Update sessionStorage
            selectedProject.projectStatus = "COMPLETED";

            sessionStorage.setItem(
                "selectedProject",
                JSON.stringify(selectedProject)
            );

            // Hide Complete button
            updateProjectStatusUI(true);

            alert("Project completed successfully.");

        } catch (error) {

            console.error("Failed to complete project:", error);

            alert(error.message || "Failed to complete project.");

        } finally {

            completeProjectBtn.disabled = false;

            completeProjectBtn.innerHTML = `
                <i class="bi bi-check-circle"></i>
                Mark as Completed
            `;

        }

    });

}


// ========================================
// 6. Load Project Members for Bug Assignee
// ========================================

async function loadProjectMembersForAssignee() {

    try {

        bugAssigneeInput.innerHTML = `
            <option value="">Loading members...</option>
        `;

        const members = await authenticatedRequest(
            `/project-members/project/${projectId}`
        );

        const assignableMembers = members.filter(member =>
            member.active &&
            (
                member.projectRole === "DEVELOPER" ||
                member.projectRole === "QA_TESTER"
            )
        );

        bugAssigneeInput.innerHTML = `
            <option value="">Unassigned</option>
        `;

        if (assignableMembers.length === 0) {

            bugAssigneeInput.innerHTML += `
                <option value="" disabled>
                    No available members
                </option>
            `;

            return;
        }

        assignableMembers.forEach(member => {

            const option = document.createElement("option");

            option.value = member.userId;

            const role = member.projectRole === "DEVELOPER"
                ? "Developer"
                : "QA Tester";

            option.textContent = `${member.username} (${role})`;

            bugAssigneeInput.appendChild(option);

        });

    } catch (error) {

        console.error("Failed to load project members:", error);

        bugAssigneeInput.innerHTML = `
            <option value="">Unassigned</option>
        `;

        alert("Failed to load project members.");

    }

}


// ========================================
// 7. Load Existing Labels
// ========================================

async function loadAvailableLabels() {

    try {

        const labels = await authenticatedRequest("/labels");

        availableLabels = Array.isArray(labels) ? labels : [];

        renderAvailableLabels();

    } catch (error) {

        console.error("Failed to load labels:", error);

        alert("Unable to load available labels.");

    }

}


// ========================================
// 8. Render Existing Label Suggestions
// ========================================

function renderAvailableLabels() {

    if (!availableBugLabels) return;

    availableBugLabels.innerHTML = "";

    availableLabels.forEach(label => {

        const option = document.createElement("option");

        option.value = label.name;

        availableBugLabels.appendChild(option);

    });

}


// ========================================
// 9. Render Selected Bug Labels
// ========================================

function renderBugLabels() {

    if (!bugLabelList || !bugLabelCount) return;

    bugLabelList.innerHTML = "";

    bugLabelCount.textContent = `${bugLabels.length} Labels`;

    bugLabels.forEach((label, index) => {

        const labelTag = document.createElement("span");

        labelTag.className = "bug-label-tag";

        const labelName = document.createElement("span");
        labelName.textContent = label.name;

        const removeButton = document.createElement("button");

        removeButton.type = "button";
        removeButton.className = "remove-label-btn";
        removeButton.dataset.index = index;

        removeButton.setAttribute(
            "aria-label",
            `Remove ${label.name}`
        );

        removeButton.innerHTML = '<i class="bi bi-x"></i>';

        labelTag.appendChild(labelName);
        labelTag.appendChild(removeButton);

        bugLabelList.appendChild(labelTag);

    });

}


// ========================================
// 10. Find Existing Label
// ========================================

function findExistingLabel(labelName) {

    return availableLabels.find(label =>
        label.name.toLowerCase() === labelName.toLowerCase()
    );

}


// ========================================
// 11. Add Selected Label
// ========================================

function selectBugLabel(label) {

    const alreadySelected = bugLabels.some(
        selectedLabel => selectedLabel.id === label.id
    );

    if (alreadySelected) {

        alert("This label has already been selected.");

        return false;

    }

    bugLabels.push({
        id: label.id,
        name: label.name
    });

    renderBugLabels();

    return true;

}


// ========================================
// 12. Create New Label
// ========================================

async function createNewLabel(labelName) {

    try {

        const newLabel = await authenticatedRequest("/labels", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                name: labelName
            })

        });

        availableLabels.push(newLabel);

        renderAvailableLabels();

        return newLabel;

    } catch (error) {

        await loadAvailableLabels();

        const existingLabel = findExistingLabel(labelName);

        if (existingLabel) {
            return existingLabel;
        }

        throw error;

    }

}


// ========================================
// 13. Add Bug Label
// ========================================

async function addBugLabel(labelName) {

    const newLabelName = labelName.trim();

    if (!newLabelName) return;

    if (newLabelName.length > 50) {

        alert("Label name must not exceed 50 characters.");

        return;

    }

    addBugLabelBtn.disabled = true;

    try {

        let label = findExistingLabel(newLabelName);

        if (!label) {
            label = await createNewLabel(newLabelName);
        }

        selectBugLabel(label);

        bugLabelInput.value = "";

        bugLabelInput.focus();

    } catch (error) {

        console.error("Failed to add label:", error);

        alert(error.message || "Unable to add label.");

    } finally {

        addBugLabelBtn.disabled = false;

    }

}


// ========================================
// 14. Add Label Button Event
// ========================================

if (addBugLabelBtn) {

    addBugLabelBtn.addEventListener("click", function () {

        addBugLabel(bugLabelInput.value);

    });

}


// ========================================
// 15. Enter Key Event
// ========================================

if (bugLabelInput) {

    bugLabelInput.addEventListener("keydown", function (event) {

        if (event.key === "Enter") {

            event.preventDefault();

            addBugLabel(bugLabelInput.value);

        }

    });

}


// ========================================
// 16. Remove Selected Label
// ========================================

function removeBugLabel(index) {

    if (index < 0 || index >= bugLabels.length) {
        return;
    }

    bugLabels.splice(index, 1);

    renderBugLabels();

}


// ========================================
// 17. Remove Label Event
// ========================================

if (bugLabelList) {

    bugLabelList.addEventListener("click", function (event) {

        const removeButton = event.target.closest(".remove-label-btn");

        if (!removeButton) return;

        const index = Number(removeButton.dataset.index);

        removeBugLabel(index);

    });

}


// ========================================
// 18. Submit Bug
// ========================================

if (reportBugForm) {

    reportBugForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const title = bugTitleInput.value.trim();
        const description = bugDescriptionInput.value.trim();

        if (!title) {

            alert("Bug title is required.");

            bugTitleInput.focus();

            return;

        }

        const bugData = {

            title: title,

            description: description,

            priority: bugPriorityInput.value,

            severity: bugSeverityInput.value,

            projectId: Number(projectId),

            assigneeId: bugAssigneeInput.value
                ? Number(bugAssigneeInput.value)
                : null,

            labelIds: bugLabels.map(label => label.id)

        };

        submitBugBtn.disabled = true;

        submitBugBtn.innerHTML = `
            <span class="spinner-border spinner-border-sm"></span>
            Submitting...
        `;

        try {

            const response = await authenticatedRequest("/bugs", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(bugData)

            });

            console.log("Created Bug:", response);

            alert("Bug reported successfully!");

            reportBugModal.hide();

            await loadProjectBugs();
            await loadProjectStats();

        } catch (error) {

            console.error("Failed to create bug:", error);

            alert(error.message || "Failed to report bug.");

        } finally {

            submitBugBtn.disabled = false;

            submitBugBtn.innerHTML = `
                <i class="bi bi-plus-lg"></i>
                Submit Bug
            `;

        }

    });

}


// ========================================
// 19. Reset Form When Modal Is Closed
// ========================================

if (reportBugModalElement) {

    reportBugModalElement.addEventListener("hidden.bs.modal", function () {

        reportBugForm.reset();

        bugLabels = [];

        renderBugLabels();

        bugLabelInput.value = "";

    });

}


// ========================================
// 20. Load Project Members
// ========================================

async function loadProjectMembers() {

    try {

        membersTableBody.innerHTML = `
            <tr>
                <td colspan="5" class="members-loading">
                    <span class="spinner-border spinner-border-sm"></span>
                    Loading team members...
                </td>
            </tr>
        `;

        const members = await authenticatedRequest(
            `/project-members/project/${projectId}`
        );

        renderProjectMembers(members);

    } catch (error) {

        console.error("Error loading project members:", error);

        membersTableBody.innerHTML = `
            <tr>
                <td colspan="5" class="members-empty">
                    <i class="bi bi-exclamation-circle"></i>
                    Failed to load team members.
                </td>
            </tr>
        `;

    }

}


// ========================================
// 21. Render Project Members
// ========================================

function renderProjectMembers(members) {

    const currentUser = getCurrentUser();

    if (!Array.isArray(members) || members.length === 0) {

        updateProjectStatusUI(false);

        membersTableBody.innerHTML = `
            <tr>
                <td colspan="5" class="members-empty">
                    <i class="bi bi-people"></i>
                    No team members found.
                </td>
            </tr>
        `;

        return;

    }

    // Check current user's Project Manager permission
    const isManager = currentUser && members.some(member =>
        Number(member.userId) === Number(currentUser.userId) &&
        member.projectRole === "PROJECT_MANAGER"
    );

    // Show Complete button only for Project Manager
    updateProjectStatusUI(isManager);

    // Project Manager always appears first
    const sortedMembers = [...members].sort((a, b) => {

        if (a.projectRole === "PROJECT_MANAGER") return -1;

        if (b.projectRole === "PROJECT_MANAGER") return 1;

        return 0;

    });

    const roleInfo = {

        PROJECT_MANAGER: {
            label: "Project Manager",
            className: "role-manager"
        },

        DEVELOPER: {
            label: "Developer",
            className: "role-dev"
        },

        QA_TESTER: {
            label: "QA Tester",
            className: "role-tester"
        }

    };

    membersTableBody.innerHTML = sortedMembers.map(member => {

        const username = escapeHTML(member.username || "Unknown User");

        const email = escapeHTML(member.email || "No email");

        const role = member.projectRole || "UNKNOWN";

        const initials = getMemberInitials(username);

        const currentRole = roleInfo[role] || {
            label: role,
            className: ""
        };

        const joinedDate = member.createdAt
            ? new Date(member.createdAt).toLocaleDateString("en-GB", {
                day: "2-digit",
                month: "short",
                year: "numeric"
            })
            : "-";

        // Do not show actions for Project Manager row
        const isManagerRow = role === "PROJECT_MANAGER";

        const actionsHTML = isManager && !isManagerRow
            ? `
                <div class="member-actions">

                    <button
                        type="button"
                        class="member-action-btn"
                        data-action="toggle-menu"
                        data-member-id="${member.id}"
                        title="More actions"
                    >
                        <i class="bi bi-three-dots-vertical"></i>
                    </button>

                    <div
                        class="member-action-menu"
                        id="memberMenu-${member.id}"
                    >

                        <button
                            type="button"
                            data-action="change-role"
                            data-member-id="${member.id}"
                        >
                            <i class="bi bi-person-gear"></i>
                            Change Role
                        </button>

                        <button
                            type="button"
                            class="delete-action"
                            data-action="remove-member"
                            data-member-id="${member.id}"
                        >
                            <i class="bi bi-person-x"></i>
                            Remove Member
                        </button>

                    </div>

                </div>
            `
            : `<span class="text-muted">—</span>`;

        return `
            <tr>

                <td>
                    <div class="member-info">

                        <div class="avatar">
                            ${member.profileImage
                ? `<img
                                    src="${API_BASE_URL.replace('/api', '')}${member.profileImage}"
                                    alt="${username}"
                                    class="member-avatar-img"
                                >`
                : initials
            }
                        </div>

                        <div>
                            <div class="member-name">${username}</div>
                        </div>

                    </div>
                </td>

                <td>
                    <span class="member-email">
                        ${email}
                    </span>
                </td>

                <td>
                    <span class="role-badge ${currentRole.className}">
                        ${currentRole.label}
                    </span>
                </td>

                <td>
                    <span class="member-joined-date">
                        ${joinedDate}
                    </span>
                </td>

                <td>
                    ${actionsHTML}
                </td>

            </tr>
        `;

    }).join("");

}


// ========================================
// 22. Escape HTML
// ========================================

function escapeHTML(value) {

    return String(value).replace(/[&<>"']/g, character => {

        const entities = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        };

        return entities[character];

    });

}


// ========================================
// 23. Get Member Initials
// ========================================

function getMemberInitials(name) {

    return String(name || "U")
        .trim()
        .split(/\s+/)
        .map(word => word.charAt(0))
        .join("")
        .substring(0, 2)
        .toUpperCase();

}


// ========================================
// 24. Initialize Team Members
// ========================================

loadProjectMembers();


// ========================================
// 25. Project Statistics
// ========================================

async function loadProjectStats() {

    try {

        const [bugs, members] = await Promise.all([

            authenticatedRequest(`/bugs/project/${projectId}`),

            authenticatedRequest(`/project-members/project/${projectId}`)

        ]);

        if (!Array.isArray(bugs) || !Array.isArray(members)) {
            throw new Error("Invalid statistics response.");
        }

        const totalBugs = bugs.length;

        const openBugs = bugs.filter(bug =>
            bug.status === "OPEN" ||
            bug.status === "IN_PROGRESS"
        ).length;

        const closedBugs = bugs.filter(bug =>
            bug.status === "CLOSED"
        ).length;
        const teamMembers = members.length;

        document.getElementById("totalBugs").textContent = totalBugs;

        document.getElementById("openBugs").textContent = openBugs;

        document.getElementById("closedBugs").textContent = closedBugs;

        document.getElementById("teamMembers").textContent = teamMembers;

    } catch (error) {

        console.error("Failed to load project statistics:", error);

    }

}

loadProjectStats();


// ========================================
// 26. Add Member Modal
// ========================================

const addMemberModal = document.getElementById("addMemberModal");
const addMemberBtn = document.getElementById("addMemberBtn");

const closeAddMemberModal = document.getElementById("closeAddMemberModal");
const cancelAddMember = document.getElementById("cancelAddMember");

const memberSearchInput = document.getElementById("memberSearchInput");
const memberSearchResults = document.getElementById("memberSearchResults");

const selectedMemberContainer = document.getElementById("selectedMemberContainer");

const newMemberRole = document.getElementById("newMemberRole");
const confirmAddMember = document.getElementById("confirmAddMember");

let selectedMember = null;
let memberSearchTimer = null;
let currentSearchUsers = [];


// Open Modal
function openAddMemberModal() {

    addMemberModal.classList.add("show");

    resetAddMemberForm();

    memberSearchInput.focus();

}


// Close Modal
function closeMemberModal() {

    addMemberModal.classList.remove("show");

    resetAddMemberForm();

}


// Reset Form
function resetAddMemberForm() {

    selectedMember = null;

    memberSearchInput.value = "";

    memberSearchResults.innerHTML = `
        <p class="search-hint">
            Enter a username or email to find users.
        </p>
    `;

    selectedMemberContainer.innerHTML = `
        <span class="text-muted">No user selected</span>
    `;

    newMemberRole.value = "DEVELOPER";

    confirmAddMember.disabled = true;

}


// Button Events
if (addMemberBtn) {

    addMemberBtn.addEventListener("click", openAddMemberModal);

}

if (closeAddMemberModal) {

    closeAddMemberModal.addEventListener("click", closeMemberModal);

}

if (cancelAddMember) {

    cancelAddMember.addEventListener("click", closeMemberModal);

}


// Close when clicking outside modal
if (addMemberModal) {

    addMemberModal.addEventListener("click", function (event) {

        if (event.target === addMemberModal) {
            closeMemberModal();
        }

    });

}


// ========================================
// 27. Search Users
// ========================================

if (memberSearchInput) {

    memberSearchInput.addEventListener("input", function () {

        clearTimeout(memberSearchTimer);

        const keyword = this.value.trim();

        selectedMember = null;

        selectedMemberContainer.innerHTML = `
            <span class="text-muted">No user selected</span>
        `;

        confirmAddMember.disabled = true;

        if (keyword.length < 2) {

            memberSearchResults.innerHTML = `
                <p class="search-hint">
                    Enter at least 2 characters.
                </p>
            `;

            return;

        }

        memberSearchResults.innerHTML = `
            <p class="search-hint">Searching users...</p>
        `;

        memberSearchTimer = setTimeout(() => {
            searchUsers(keyword);
        }, 400);

    });

}


// Call Search API
async function searchUsers(keyword) {

    try {

        const users = await authenticatedRequest(
            `/users/search?keyword=${encodeURIComponent(keyword)}`
        );

        if (memberSearchInput.value.trim() !== keyword) {
            return;
        }

        currentSearchUsers = Array.isArray(users) ? users : [];

        renderUserSearchResults(currentSearchUsers);

    } catch (error) {

        console.error("User search error:", error);

        memberSearchResults.innerHTML = `
            <p class="search-hint">
                Failed to search users.
            </p>
        `;

    }

}


// ========================================
// 28. Render Search Results
// ========================================

function renderUserSearchResults(users) {

    if (!Array.isArray(users) || users.length === 0) {

        memberSearchResults.innerHTML = `
            <p class="search-hint">
                No users found.
            </p>
        `;

        return;

    }

    memberSearchResults.innerHTML = users.map(user => {

        const username = escapeHTML(user.username || "Unknown User");

        const fullName = escapeHTML(
            user.fullName || user.username || "Unknown User"
        );

        const email = escapeHTML(user.email || "");

        const initials = getMemberInitials(fullName);

        return `
            <button
                type="button"
                class="search-result-item"
                data-user-id="${Number(user.id)}"
            >

                <div class="avatar">
                    ${initials}
                </div>

                <div class="search-result-info">
                    <strong>${fullName}</strong>
                    <span>@${username} · ${email}</span>
                </div>

                <i class="bi bi-plus-circle"></i>

            </button>
        `;

    }).join("");

}


// ========================================
// 29. Select User
// ========================================

if (memberSearchResults) {

    memberSearchResults.addEventListener("click", function (event) {

        const button = event.target.closest(".search-result-item");

        if (!button) return;

        const userId = Number(button.dataset.userId);

        selectMember(userId);

    });

}


function selectMember(userId) {

    const user = currentSearchUsers.find(
        item => Number(item.id) === userId
    );

    if (!user) return;

    selectedMember = user;

    const fullName = escapeHTML(user.fullName || user.username);

    const username = escapeHTML(user.username || "");

    const email = escapeHTML(user.email || "");

    selectedMemberContainer.innerHTML = `
        <div class="selected-member-info">

            <div class="avatar">
                ${getMemberInitials(user.fullName || user.username)}
            </div>

            <div>
                <strong>${fullName}</strong>
                <span>@${username} · ${email}</span>
            </div>

        </div>
    `;

    confirmAddMember.disabled = false;

}


// ========================================
// 30. Add Member API
// ========================================

if (confirmAddMember) {

    confirmAddMember.addEventListener("click", async function () {

        if (!selectedMember) {

            alert("Please select a user.");

            return;

        }

        const requestData = {

            projectId: Number(projectId),

            userId: Number(selectedMember.id),

            projectRole: newMemberRole.value

        };

        try {

            confirmAddMember.disabled = true;

            confirmAddMember.innerHTML = `
                <span class="spinner-border spinner-border-sm"></span>
                Adding...
            `;

            await authenticatedRequest("/project-members", {

                method: "POST",

                body: JSON.stringify(requestData)

            });

            alert("Member added successfully.");

            closeMemberModal();

            await loadProjectMembers();

            await loadProjectStats();

        } catch (error) {

            console.error("Add member error:", error);

            alert(error.message || "Failed to add member.");

        } finally {

            confirmAddMember.innerHTML = `
                <i class="bi bi-plus-lg"></i>
                Add Member
            `;

            confirmAddMember.disabled = !selectedMember;

        }

    });

}


// ========================================
// 31. Member Actions Events
// ========================================

if (membersTableBody) {

    membersTableBody.addEventListener("click", async function (event) {

        const actionButton = event.target.closest("[data-action]");

        if (!actionButton) return;

        const action = actionButton.dataset.action;

        const memberId = Number(actionButton.dataset.memberId);

        // Toggle Three-dot Menu
        if (action === "toggle-menu") {

            const currentMenu = document.getElementById(
                `memberMenu-${memberId}`
            );

            if (!currentMenu) return;

            document.querySelectorAll(".member-action-menu")
                .forEach(menu => {

                    if (menu !== currentMenu) {
                        menu.classList.remove("show");
                    }

                });

            currentMenu.classList.toggle("show");

            return;

        }

        // Close menu
        document.querySelectorAll(".member-action-menu")
            .forEach(menu => menu.classList.remove("show"));

        // Change Role
        if (action === "change-role") {

            await changeMemberRole(memberId);

        }

        // Remove Member
        if (action === "remove-member") {

            await removeProjectMember(memberId);

        }

    });

}


// ========================================
// 32. Change Member Role
// ========================================

async function changeMemberRole(memberId) {

    const newRole = prompt(
        "Enter new role:\n1. DEVELOPER\n2. QA_TESTER"
    );

    if (newRole === null) return;

    const selectedRole = newRole.trim().toUpperCase();

    if (!["DEVELOPER", "QA_TESTER"].includes(selectedRole)) {

        alert("Please enter DEVELOPER or QA_TESTER.");

        return;

    }

    try {

        await authenticatedRequest(
            `/project-members/${memberId}/role`,
            {
                method: "PATCH",
                body: JSON.stringify({
                    projectRole: selectedRole
                })
            }
        );

        alert("Member role updated successfully.");

        await loadProjectMembers();

    } catch (error) {

        console.error("Change role error:", error);

        alert(error.message || "Failed to update member role.");

    }

}


// ========================================
// 33. Remove Project Member
// ========================================

async function removeProjectMember(memberId) {

    const confirmed = confirm(
        "Are you sure you want to remove this member from the project?"
    );

    if (!confirmed) return;

    try {

        await authenticatedRequest(
            `/project-members/${memberId}`,
            {
                method: "DELETE"
            }
        );

        alert("Member removed successfully.");

        await loadProjectMembers();

        await loadProjectStats();

    } catch (error) {

        console.error("Remove member error:", error);

        alert(error.message || "Failed to remove member.");

    }

}


// ========================================
// 34. Project Bugs
// ========================================

// Load Project Bugs
async function loadProjectBugs() {

    const tableBody = document.getElementById("projectBugsTableBody");

    const bugCount = document.getElementById("projectBugCount");

    try {

        const bugs = await authenticatedRequest(
            `/bugs/project/${projectId}`
        );

        console.log("Project ID:", projectId);
        console.log("Bugs API Response:", bugs);

        if (Array.isArray(bugs)) {
            console.log("First Bug:", bugs[0]);
            console.log("Bug Active Values:", bugs.map(bug => bug.active));
        }

        renderProjectBugs(bugs);

    } catch (error) {

        console.error("Failed to load project bugs:", error);

        tableBody.innerHTML = `
            <tr>
                <td colspan="5" class="text-center">
                    Failed to load bugs.
                </td>
            </tr>
        `;

        bugCount.textContent = "0 Issues";

    }

}


// ========================================
// 35. Render Project Bugs
// ========================================

function renderProjectBugs(bugs) {

    const tableBody = document.getElementById("projectBugsTableBody");

    const bugCount = document.getElementById("projectBugCount");

    if (!Array.isArray(bugs)) {
        bugs = [];
    }

    // Update Bug Count
    bugCount.textContent = `${bugs.length} Issues`;

    // Empty State
    if (bugs.length === 0) {

        tableBody.innerHTML = `
            <tr>
                <td colspan="5" class="text-center">
                    No bugs found in this project.
                </td>
            </tr>
        `;

        return;

    }

    const statusClasses = {

        OPEN: "status-open",

        IN_PROGRESS: "status-progress",

        RESOLVED: "status-resolved",

        CLOSED: "status-closed"

    };

    const severityClasses = {

        MINOR: "severity-low",

        MODERATE: "severity-medium",

        MAJOR: "severity-high",

        CRITICAL: "severity-critical"

    };

    tableBody.innerHTML = bugs

        .filter(bug => bug.active)

        .map(bug => {

            const bugId = bug.id;

            const issueNumber = bug.issueNumber
                ? `${bug.projectKey}-${String(bug.issueNumber).padStart(3, "0")}`
                : `${bug.projectKey}-${bugId}`;

            const title = escapeHTML(bug.title || "Untitled Bug");

            const severity = bug.severity || "MINOR";

            const status = bug.status || "OPEN";

            const severityClass =
                severityClasses[severity] || "severity-low";

            const statusClass =
                statusClasses[status] || "status-open";

            const assignee = escapeHTML(
                bug.assigneeName ||
                bug.assigneeUsername ||
                "Unassigned"
            );

            return `
                <tr>

                    <td>
                        <a
                            href="bug-details.html?id=${bugId}"
                            class="bug-id"
                            data-bug-id="${bugId}"
                        >
                            ${escapeHTML(issueNumber)}
                        </a>
                    </td>

                    <td class="bug-title">
                        ${title}
                    </td>

                    <td>
                        <span class="pill ${severityClass}">
                            ${severity}
                        </span>
                    </td>

                    <td>
                        <span class="pill ${statusClass}">
                            ${status.replace("_", " ")}
                        </span>
                    </td>

                    <td>
                        <span class="assignee">
                            <i class="bi bi-person-circle"></i>
                            ${assignee}
                        </span>
                    </td>

                </tr>
            `;

        }).join("");

}


// ========================================
// 36. Initialize Project Bugs
// ========================================

loadProjectBugs();
