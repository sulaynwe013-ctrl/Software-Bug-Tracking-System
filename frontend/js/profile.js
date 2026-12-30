
// ========================================
// 1. Authentication Check
// ========================================

if (!requireLogin()) {
    throw new Error("Authentication required.");
}


// ========================================
// 2. DOM Elements
// ========================================

const profileImage = document.getElementById("profileImage");
const avatarFallback = document.getElementById("avatarFallback");
const imageInput = document.getElementById("imageInput");
const uploadImageBtn = document.getElementById("uploadImageBtn");
const removeImageBtn = document.getElementById("removeImageBtn");

const bioForm = document.getElementById("bioForm");
const bioInput = document.getElementById("bioInput");
const bioCount = document.getElementById("bioCount");
const saveBioBtn = document.getElementById("saveBioBtn");

const messageBox = document.getElementById("messageBox");

// Skills Elements
const skillForm = document.getElementById("skillForm");
const skillInput = document.getElementById("skillInput");
const addSkillBtn = document.getElementById("addSkillBtn");
const skillsContainer = document.getElementById("skillsContainer");
const skillCount = document.getElementById("skillCount");

let selectedImage = null;
let currentProfile = null;


// ========================================
// 3. Show Success / Error Message
// ========================================

function showMessage(message, type = "success") {
    messageBox.textContent = message;
    messageBox.className = `alert alert-${type}`;

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });

    setTimeout(() => {
        messageBox.classList.add("d-none");
    }, 4000);
}


// ========================================
// 4. Display Profile Information
// ========================================

function displayProfile(profile) {
    currentProfile = profile;

    document.getElementById("displayFullName").textContent =
        profile.fullName || "No name";

    document.getElementById("displayUsername").textContent =
        profile.username ? `@${profile.username}` : "";

    document.getElementById("displayEmail").textContent =
        profile.email || "";

    document.getElementById("usernameValue").textContent =
        profile.username || "-";

    document.getElementById("fullNameValue").textContent =
        profile.fullName || "-";

    document.getElementById("emailValue").textContent =
        profile.email || "-";

    bioInput.value = profile.bio || "";
    updateBioCount();

    // Default avatar initial
    const initial = (profile.fullName || profile.username || "U")
        .charAt(0)
        .toUpperCase();

    avatarFallback.textContent = initial;

    // Display uploaded profile image
    if (profile.profileImage) {
        const imageUrl = new URL(
            profile.profileImage,
            "http://localhost:8080"
        ).href;

        profileImage.src = imageUrl;
        profileImage.hidden = false;
        avatarFallback.hidden = true;
    } else {
        profileImage.removeAttribute("src");
        profileImage.hidden = true;
        avatarFallback.hidden = false;
    }
}


// ========================================
// 5. Load My Profile
// ========================================

console.log("Profile JS loaded");

console.log("Profile Image:", document.getElementById("profileImage"));
console.log("Full Name:", document.getElementById("displayFullName"));
console.log("Username:", document.getElementById("displayUsername"));
console.log("Email:", document.getElementById("displayEmail"));
console.log("Bio Input:", document.getElementById("bioInput"));

async function loadProfile() {
    try {
        console.log("Loading profile...");

        const profile = await authenticatedRequest("/profile/me");

        console.log("Profile API Response:", profile);

        if (!profile) {
            throw new Error("Profile response is empty.");
        }

        displayProfile(profile);

        console.log("Profile displayed successfully.");

    } catch (error) {
        console.error("Load profile error:", error);

        showMessage(
            "Unable to load profile: " + error.message,
            "danger"
        );
    }
}


// ========================================
// 6. Bio Character Counter
// ========================================

function updateBioCount() {
    bioCount.textContent = bioInput.value.length;
}

bioInput.addEventListener("input", updateBioCount);


// ========================================
// 7. Update Bio
// ========================================

bioForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const bio = bioInput.value.trim();

    saveBioBtn.disabled = true;
    saveBioBtn.textContent = "Saving...";

    try {
        const updatedProfile = await authenticatedRequest(
            "/profile/me/bio",
            {
                method: "PATCH",
                body: JSON.stringify({
                    bio: bio
                })
            }
        );

        displayProfile(updatedProfile);

        showMessage("Profile updated successfully!");

    } catch (error) {
        console.error("Update profile error:", error);

        showMessage(
            "Failed to update profile. Please try again.",
            "danger"
        );

    } finally {
        saveBioBtn.disabled = false;
        saveBioBtn.innerHTML =
            '<i class="bi bi-check2"></i> Save Changes';
    }
});


// ========================================
// 8. Select Profile Image
// ========================================

imageInput.addEventListener("change", () => {
    const file = imageInput.files[0];

    if (!file) {
        selectedImage = null;
        uploadImageBtn.disabled = true;
        return;
    }

    const allowedTypes = ["image/jpeg", "image/png"];

    if (!allowedTypes.includes(file.type)) {
        showMessage("Only JPG and PNG images are allowed.", "danger");
        imageInput.value = "";
        selectedImage = null;
        uploadImageBtn.disabled = true;
        return;
    }

    if (file.size > 5 * 1024 * 1024) {
        showMessage("Image size must not exceed 5 MB.", "danger");
        imageInput.value = "";
        selectedImage = null;
        uploadImageBtn.disabled = true;
        return;
    }

    selectedImage = file;
    uploadImageBtn.disabled = false;

    // Preview selected image
    const previewUrl = URL.createObjectURL(file);

    profileImage.src = previewUrl;
    profileImage.hidden = false;
    avatarFallback.hidden = true;
});


// ========================================
// 9. Upload Profile Image
// ========================================

uploadImageBtn.addEventListener("click", async () => {
    if (!selectedImage) {
        showMessage("Please choose an image first.", "warning");
        return;
    }

    const formData = new FormData();
    formData.append("file", selectedImage);

    uploadImageBtn.disabled = true;
    uploadImageBtn.textContent = "Uploading...";

    try {
        // Do not set Content-Type manually.
        // Browser will add the multipart boundary.
        const response = await fetch(
            `${API_BASE_URL}/profile/me/image`,
            {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${getToken()}`
                },
                body: formData
            }
        );

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Image upload failed.");
        }

        const updatedProfile = await response.json();

        displayProfile(updatedProfile);

        selectedImage = null;
        imageInput.value = "";

        showMessage("Profile image uploaded successfully!");

    } catch (error) {
        console.error("Upload image error:", error);

        showMessage(
            "Failed to upload image. Please try again.",
            "danger"
        );

    } finally {
        uploadImageBtn.disabled = true;
        uploadImageBtn.innerHTML = "Upload";
    }
});


// ========================================
// 10. Remove Profile Image
// ========================================

removeImageBtn.addEventListener("click", async () => {
    if (!currentProfile?.profileImage) {
        showMessage("You do not have a profile image.", "warning");
        return;
    }

    const confirmed = confirm(
        "Are you sure you want to remove your profile image?"
    );

    if (!confirmed) return;

    removeImageBtn.disabled = true;
    removeImageBtn.textContent = "Removing...";

    try {
        const updatedProfile = await authenticatedRequest(
            "/profile/me/image",
            {
                method: "DELETE"
            }
        );

        displayProfile(updatedProfile);

        selectedImage = null;
        imageInput.value = "";
        uploadImageBtn.disabled = true;

        showMessage("Profile image removed successfully!");

    } catch (error) {
        console.error("Remove image error:", error);

        showMessage(
            "Failed to remove profile image.",
            "danger"
        );

    } finally {
        removeImageBtn.disabled = false;
        removeImageBtn.innerHTML =
            '<i class="bi bi-trash"></i> Remove';
    }
});



// ========================================
// 1၁. Skills Management
// ========================================

// Load My Skills
async function loadSkills() {
    try {
        skillsContainer.innerHTML =
            '<p class="text-muted">Loading skills...</p>';

        const skills = await authenticatedRequest("/skills/me");

        displaySkills(skills);

    } catch (error) {
        console.error("Load skills error:", error);

        skillsContainer.innerHTML =
            '<p class="text-danger">Unable to load skills.</p>';
    }
}


// Display Skills
function displaySkills(skills) {

    skillsContainer.innerHTML = "";

    skillCount.textContent =
        `${skills.length} ${skills.length === 1 ? "Skill" : "Skills"}`;

    if (!skills || skills.length === 0) {
        skillsContainer.innerHTML = `
            <div class="skills-empty">
                <i class="bi bi-code-slash"></i>
                <h5>No skills added yet</h5>
                <p>Add your skills to showcase your expertise.</p>
            </div>
        `;
        return;
    }

    skills.forEach(skill => {

        const skillItem = document.createElement("div");
        skillItem.className = "skill-item";

        const skillName = document.createElement("span");
        skillName.className = "skill-name";
        skillName.textContent = skill.skillName;

        const deleteBtn = document.createElement("button");
        deleteBtn.type = "button";
        deleteBtn.className = "skill-delete-btn";
        deleteBtn.title = "Remove skill";
        deleteBtn.innerHTML = '<i class="bi bi-x-lg"></i>';

        deleteBtn.addEventListener("click", () => {
            deleteSkill(skill.id, skill.skillName);
        });

        skillItem.appendChild(skillName);
        skillItem.appendChild(deleteBtn);

        skillsContainer.appendChild(skillItem);
    });
}


// Add New Skill
skillForm.addEventListener("submit", async (event) => {

    event.preventDefault();

    const skillName = skillInput.value.trim();

    if (!skillName) {
        showMessage("Please enter a skill name.", "warning");
        return;
    }

    addSkillBtn.disabled = true;
    addSkillBtn.innerHTML =
        '<span class="spinner-border spinner-border-sm"></span> Adding...';

    try {

        await authenticatedRequest("/skills", {
            method: "POST",
            body: JSON.stringify({
                skillName: skillName
            })
        });

        skillInput.value = "";

        await loadSkills();

        showMessage("Skill added successfully!");

    } catch (error) {

        console.error("Add skill error:", error);

        showMessage(
            error.message || "Failed to add skill.",
            "danger"
        );

    } finally {

        addSkillBtn.disabled = false;
        addSkillBtn.innerHTML =
            '<i class="bi bi-plus-lg"></i> Add Skill';
    }
});


// Delete Skill
async function deleteSkill(skillId, skillName) {

    const confirmed = confirm(
        `Are you sure you want to remove "${skillName}"?`
    );

    if (!confirmed) return;

    try {

        await authenticatedRequest(`/skills/${skillId}`, {
            method: "DELETE"
        });

        await loadSkills();

        showMessage("Skill removed successfully!");

    } catch (error) {

        console.error("Delete skill error:", error);

        showMessage(
            error.message || "Failed to remove skill.",
            "danger"
        );
    }
}


// ==========================================
// PROJECT CONTRIBUTIONS
// ==========================================

const projectCount = document.getElementById("projectCount");
const projectList = document.getElementById("projectContributionsList");
const projectEmptyState = document.getElementById("projectEmptyState");

// Load user's collaborated projects
async function loadProjectContributions() {

    try {

        // Fetch projects using JWT authentication
        const projects = await authenticatedRequest(
            "/project-members/my-projects"
        );

        // Update project count
        projectCount.textContent = projects.length;

        // No projects
        if (projects.length === 0) {

            projectList.innerHTML = "";
            projectEmptyState.hidden = false;

            return;
        }

        projectEmptyState.hidden = true;

        // Render project cards
        projectList.innerHTML = projects.map(project => `

            <div class="project-contribution-card">

                <div class="project-card-header">

                    <div class="project-card-icon">
                        <i class="bi bi-kanban"></i>
                    </div>

                    <div>
                        <h4 class="project-card-title">
                            ${escapeHTML(project.projectName)}
                        </h4>
                    </div>

                </div>

                <p class="project-card-description">
                    ${escapeHTML(project.projectDescription || "No description available.")}
                </p>

                <div class="project-card-footer">

                    <span class="project-role-badge">
                        ${escapeHTML(project.projectRole.replaceAll("_", " "))}
                    </span>

                    <small class="text-muted">
                        <i class="bi bi-check-circle"></i>
                        Active
                    </small>

                </div>

            </div>

        `).join("");

    } catch (error) {

        console.error("Project Contributions Error:", error);

        projectList.innerHTML = `
            <p class="text-danger">
                Unable to load project contributions.
            </p>
        `;
    }
}

// Escape API data before inserting into HTML
function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[char]);
}

// Load projects
loadProjectContributions();



// ========================================
// 11.Logout
// ========================================

function handleLogout() {
    const confirmed = confirm("Are you sure you want to logout?");

    if (confirmed) {
        logout();
    }
}

const logoutBtn = document.getElementById("logoutBtn");
const logoutBtnSecondary = document.getElementById("logoutBtnSecondary");

if (logoutBtn) {
    logoutBtn.addEventListener("click", handleLogout);
}

if (logoutBtnSecondary) {
    logoutBtnSecondary.addEventListener("click", handleLogout);
}

// ========================================
// 12. Initialize Profile Page
// ========================================

loadProfile();
loadSkills();