
// ========================================
// BUG DETAILS PAGE
// ========================================

// Require login before loading the page
if (!requireLogin()) {
    // User will be redirected to login.html
} else {

    document.addEventListener("DOMContentLoaded", () => {

        // ========================================
        // DOM ELEMENTS
        // ========================================

        const bugIssueNumber = document.getElementById("bugIssueNumber");
        const bugTitle = document.getElementById("bugTitle");
        const bugStatus = document.getElementById("bugStatus");
        const bugProject = document.getElementById("bugProject");
        const bugDescription = document.getElementById("bugDescription");

        const bugPriority = document.getElementById("bugPriority");
        const bugSeverity = document.getElementById("bugSeverity");
        const bugStatusInfo = document.getElementById("bugStatusInfo");

        const bugCreatedDate = document.getElementById("bugCreatedDate");
        const bugUpdatedDate = document.getElementById("bugUpdatedDate");

        const bugReporter = document.getElementById("bugReporter");
        const bugAssignee = document.getElementById("bugAssignee");

        // Profile Images
        const reporterAvatar = document.getElementById("reporterAvatar");
        const assigneeAvatar = document.getElementById("assigneeAvatar");

        const currentBugStatus = document.getElementById("currentBugStatus");
        const newBugStatus = document.getElementById("newBugStatus");

        const updateBugStatusForm =
            document.getElementById("updateBugStatusForm");

        const updateBugStatusBtn =
            document.getElementById("updateBugStatusBtn");

        const statusUpdateMessage =
            document.getElementById("statusUpdateMessage");


        // ========================================
        // COMMENT ELEMENTS
        // ========================================

        const bugComments = document.getElementById("bugComments");
        const commentForm = document.getElementById("commentForm");
        const commentInput = document.getElementById("commentInput");

        // ========================================
        // ATTACHMENT ELEMENTS
        // ========================================

        const bugAttachments =
            document.getElementById("bugAttachments");

        const attachmentForm =
            document.getElementById("attachmentForm");

        const attachmentInput =
            document.getElementById("attachmentInput");

        const uploadAttachmentBtn =
            document.getElementById("uploadAttachmentBtn");

        const attachmentMessage =
            document.getElementById("attachmentMessage");


        // Edit Comment Modal Elements
        const editCommentModalElement =
            document.getElementById("editCommentModal");

        const editCommentForm =
            document.getElementById("editCommentForm");

        const editCommentInput =
            document.getElementById("editCommentInput");

        const editCommentMessage =
            document.getElementById("editCommentMessage");

        const saveCommentBtn =
            document.getElementById("saveCommentBtn");


        // Delete Comment Modal Elements
        const deleteCommentModalElement =
            document.getElementById("deleteCommentModal");

        const confirmDeleteCommentBtn =
            document.getElementById("confirmDeleteCommentBtn");

        const deleteCommentMessage =
            document.getElementById("deleteCommentMessage");


        // Bootstrap Modal Instances
        const editCommentModal =
            editCommentModalElement && typeof bootstrap !== "undefined"
                ? new bootstrap.Modal(editCommentModalElement)
                : null;

        const deleteCommentModal =
            deleteCommentModalElement && typeof bootstrap !== "undefined"
                ? new bootstrap.Modal(deleteCommentModalElement)
                : null;


        // Selected Comment ID
        let selectedCommentId = null;


        // ========================================
        // GET BUG ID FROM URL
        // ========================================

        const urlParams = new URLSearchParams(window.location.search);
        const bugId = urlParams.get("id");

        let currentProjectId = null;

        if (!bugId) {
            alert("Bug ID is missing.");
            window.location.href = "bugs.html";
            return;
        }


        // ========================================
        // CURRENT USER
        // ========================================

        function getCurrentUserId() {

            try {

                const authUser = JSON.parse(
                    localStorage.getItem("authUser") || "{}"
                );

                return authUser.id
                    ?? authUser.userId
                    ?? authUser.user_id
                    ?? null;

            } catch (error) {

                console.error("Unable to read current user:", error);
                return null;
            }
        }

        const currentUserId = getCurrentUserId();


        // ========================================
        // SET PROFILE IMAGE
        // ========================================

        function setProfileImage(imageElement, imagePath) {

            const defaultImage = "images/user.png";

            if (!imageElement) {
                return;
            }

            if (!imagePath) {
                imageElement.src = defaultImage;
                return;
            }

            const serverBaseUrl = API_BASE_URL.replace(/\/api\/?$/, "");

            imageElement.src = `${serverBaseUrl}${imagePath}`;

            imageElement.onerror = function () {
                this.onerror = null;
                this.src = defaultImage;
            };
        }


        // ========================================
        // FORMAT DATE
        // ========================================

        function formatDate(dateValue) {

            if (!dateValue) {
                return "-";
            }

            return new Date(dateValue).toLocaleString();
        }


        // ========================================
        // GET NEXT AVAILABLE STATUS
        // ========================================

        function getNextStatus(status) {

            switch (status) {

                case "OPEN":
                    return "IN_PROGRESS";

                case "IN_PROGRESS":
                    return "RESOLVED";

                case "RESOLVED":
                    return "CLOSED";

                case "CLOSED":
                    return null;

                default:
                    return null;
            }
        }


        // ========================================
        // UPDATE STATUS BADGE
        // ========================================

        function updateStatusBadge(element, status) {

            if (!element) {
                return;
            }

            element.textContent = status || "-";
            element.className = "badge";

            switch (status) {

                case "OPEN":
                    element.classList.add(
                        "bg-warning-subtle",
                        "text-warning"
                    );
                    break;

                case "IN_PROGRESS":
                    element.classList.add(
                        "bg-primary-subtle",
                        "text-primary"
                    );
                    break;

                case "RESOLVED":
                    element.classList.add(
                        "bg-success-subtle",
                        "text-success"
                    );
                    break;

                case "CLOSED":
                    element.classList.add(
                        "bg-secondary-subtle",
                        "text-secondary"
                    );
                    break;
            }
        }


        // ========================================
        // LOAD BUG DETAILS
        // ========================================

        async function loadBugDetails() {

            try {

                const bug = await authenticatedRequest(
                    `/bugs/${bugId}`
                );

                // BUG HEADER

                const issueNumber = bug.issueNumber ?? "";

                bugIssueNumber.textContent = bug.projectKey
                    ? `${bug.projectKey}-${String(issueNumber).padStart(3, "0")}`
                    : `BUG-${String(issueNumber).padStart(3, "0")}`;

                bugTitle.textContent = bug.title || "-";
                bugProject.textContent = bug.projectName || "-";

                bugDescription.textContent =
                    bug.description || "No description available.";


                // BUG INFORMATION

                bugPriority.textContent = bug.priority || "-";
                bugSeverity.textContent = bug.severity || "-";
                bugStatusInfo.textContent = bug.status || "-";

                bugCreatedDate.textContent =
                    formatDate(bug.createdAt);

                bugUpdatedDate.textContent =
                    formatDate(bug.updatedAt);


                // PEOPLE

                bugReporter.textContent =
                    bug.reporterName || "Unknown";

                bugAssignee.textContent =
                    bug.assigneeName || "Unassigned";


                // REPORTER PROFILE IMAGE

                setProfileImage(
                    reporterAvatar,
                    bug.reporterProfileImage
                );


                // ASSIGNEE PROFILE IMAGE

                setProfileImage(
                    assigneeAvatar,
                    bug.assigneeProfileImage
                );


                // CURRENT STATUS

                updateStatusBadge(bugStatus, bug.status);
                updateStatusBadge(currentBugStatus, bug.status);


                // UPDATE STATUS DROPDOWN

                const nextStatus = getNextStatus(bug.status);

                newBugStatus.innerHTML =
                    '<option value="">Select New Status</option>';

                if (nextStatus) {

                    const option = document.createElement("option");

                    option.value = nextStatus;
                    option.textContent =
                        nextStatus.replace("_", " ");

                    newBugStatus.appendChild(option);

                    newBugStatus.disabled = false;
                    updateBugStatusBtn.disabled = false;

                    statusUpdateMessage.textContent = "";

                } else {

                    newBugStatus.disabled = true;
                    updateBugStatusBtn.disabled = true;

                    statusUpdateMessage.textContent =
                        "This bug is already closed.";

                    statusUpdateMessage.className =
                        "small mt-3 text-muted";
                }

            } catch (error) {

                console.error("Error loading bug details:", error);

                alert(error.message || "Failed to load bug details.");
            }
        }


        // ========================================
        // LOAD BUG COMMENTS
        // ========================================

        async function loadBugComments() {

            if (!bugComments) {
                return;
            }

            try {

                bugComments.innerHTML =
                    '<div class="text-muted small">Loading comments...</div>';

                const comments = await authenticatedRequest(
                    `/bug-comments/bug/${bugId}`
                );

                bugComments.innerHTML = "";

                if (!comments || comments.length === 0) {

                    bugComments.innerHTML =
                        '<div class="text-muted small">No comments yet.</div>';

                    return;
                }

                comments.forEach(comment => {

                    const commentItem = document.createElement("div");

                    commentItem.className =
                        "bd-comment-item border-bottom py-3";


                    // COMMENT HEADER

                    const header = document.createElement("div");

                    header.className =
                        "d-flex align-items-center justify-content-between mb-2";

                    const userInfo = document.createElement("div");

                    userInfo.className =
                        "d-flex align-items-center gap-2";


                    // PROFILE IMAGE

                    const avatar = document.createElement("img");

                    avatar.alt = "User profile";
                    avatar.className = "rounded-circle";
                    avatar.style.width = "36px";
                    avatar.style.height = "36px";
                    avatar.style.objectFit = "cover";

                    setProfileImage(avatar, comment.profileImage);


                    // USERNAME AND DATE

                    const userDetails = document.createElement("div");

                    const username = document.createElement("div");

                    username.className = "fw-semibold small";
                    username.textContent =
                        comment.username || "Unknown User";

                    const date = document.createElement("div");

                    date.className = "text-muted small";
                    date.textContent = formatDate(comment.createdAt);

                    userDetails.appendChild(username);
                    userDetails.appendChild(date);

                    userInfo.appendChild(avatar);
                    userInfo.appendChild(userDetails);

                    header.appendChild(userInfo);


                    // COMMENT ACTIONS
                    // Only the comment owner can edit or delete.

                    if (
                        currentUserId !== null &&
                        String(comment.userId) === String(currentUserId)
                    ) {

                        const actions = document.createElement("div");

                        actions.className = "d-flex gap-2";


                        // EDIT BUTTON

                        const editButton = document.createElement("button");

                        editButton.type = "button";
                        editButton.className =
                            "btn btn-sm btn-outline-primary";

                        editButton.innerHTML =
                            '<i class="bi bi-pencil-square me-1"></i>Edit';

                        editButton.addEventListener("click", () => {
                            editComment(comment);
                        });


                        // DELETE BUTTON

                        const deleteButton = document.createElement("button");

                        deleteButton.type = "button";
                        deleteButton.className =
                            "btn btn-sm btn-outline-danger";

                        deleteButton.innerHTML =
                            '<i class="bi bi-trash me-1"></i>Delete';

                        deleteButton.addEventListener("click", () => {
                            deleteComment(comment.id);
                        });


                        actions.appendChild(editButton);
                        actions.appendChild(deleteButton);

                        header.appendChild(actions);
                    }


                    // COMMENT CONTENT

                    const content = document.createElement("p");

                    content.className = "mb-0 small";
                    content.style.whiteSpace = "pre-wrap";
                    content.textContent = comment.content || "";

                    commentItem.appendChild(header);
                    commentItem.appendChild(content);


                    // UPDATED LABEL

                    if (
                        comment.updatedAt &&
                        comment.createdAt &&
                        new Date(comment.updatedAt).getTime() >
                        new Date(comment.createdAt).getTime()
                    ) {

                        const editedLabel = document.createElement("span");

                        editedLabel.className =
                            "text-muted small d-block mt-1";

                        editedLabel.textContent = "Edited";

                        commentItem.appendChild(editedLabel);
                    }

                    bugComments.appendChild(commentItem);
                });

            } catch (error) {

                console.error("Error loading comments:", error);

                bugComments.innerHTML =
                    '<div class="text-danger small">Failed to load comments.</div>';
            }
        }


        // ========================================
        // CREATE COMMENT
        // ========================================

        if (commentForm) {

            commentForm.addEventListener("submit", async (event) => {

                event.preventDefault();

                const content = commentInput.value.trim();

                if (!content) {
                    alert("Please enter a comment.");
                    return;
                }

                const submitButton =
                    commentForm.querySelector('button[type="submit"]');

                const originalButtonHTML = submitButton
                    ? submitButton.innerHTML
                    : "";

                try {

                    if (submitButton) {

                        submitButton.disabled = true;

                        submitButton.innerHTML = `
                            <span class="spinner-border spinner-border-sm me-2"></span>
                            Posting...
                        `;
                    }

                    await authenticatedRequest(
                        `/bug-comments/bug/${bugId}`,
                        {
                            method: "POST",
                            body: JSON.stringify({
                                content: content
                            })
                        }
                    );

                    commentInput.value = "";

                    await loadBugComments();

                } catch (error) {

                    console.error("Error creating comment:", error);

                    alert(error.message || "Failed to post comment.");

                } finally {

                    if (submitButton) {

                        submitButton.disabled = false;
                        submitButton.innerHTML = originalButtonHTML;
                    }
                }

            });
        }



        // ========================================
        // FORMAT FILE SIZE
        // ========================================

        function formatFileSize(bytes) {

            if (bytes === null || bytes === undefined) {
                return "-";
            }

            if (bytes < 1024) {
                return `${bytes} B`;
            }

            if (bytes < 1024 * 1024) {
                return `${(bytes / 1024).toFixed(1)} KB`;
            }

            return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
        }


        // ========================================
        // GET FILE ICON
        // ========================================

        function getFileIcon(contentType, fileName) {

            if (contentType && contentType.startsWith("image/")) {
                return "bi-file-earmark-image";
            }

            if (contentType === "application/pdf") {
                return "bi-file-earmark-pdf";
            }

            if (contentType && contentType.includes("word")) {
                return "bi-file-earmark-word";
            }

            if (contentType && contentType.includes("spreadsheet")) {
                return "bi-file-earmark-excel";
            }

            if (contentType && contentType.includes("zip")) {
                return "bi-file-earmark-zip";
            }

            const extension = fileName
                ? fileName.split(".").pop().toLowerCase()
                : "";

            if (["png", "jpg", "jpeg", "gif", "webp"].includes(extension)) {
                return "bi-file-earmark-image";
            }

            return "bi-file-earmark";
        }


        // ========================================
        // LOAD BUG ATTACHMENTS
        // ========================================

        async function loadBugAttachments() {

            if (!bugAttachments) {
                return;
            }

            try {

                bugAttachments.innerHTML = `
            <div class="text-muted small">
                Loading attachments...
            </div>
        `;

                const attachments = await authenticatedRequest(
                    `/bug-attachments/bug/${bugId}`
                );

                bugAttachments.innerHTML = "";

                if (!attachments || attachments.length === 0) {

                    bugAttachments.innerHTML = `
                <div class="text-muted small d-flex align-items-center gap-2">
                    <i class="bi bi-inbox"></i>
                    <span>No attachments available.</span>
                </div>
            `;

                    return;
                }

                attachments.forEach(attachment => {

                    const item = document.createElement("div");

                    item.className =
                        "d-flex align-items-center justify-content-between gap-3 border-bottom py-3 flex-wrap";

                    // File Information

                    const fileInfo = document.createElement("div");

                    fileInfo.className =
                        "d-flex align-items-center gap-3";

                    const fileIcon = document.createElement("i");

                    fileIcon.className =
                        `bi ${getFileIcon(attachment.contentType, attachment.fileName)} fs-3 text-primary`;

                    const details = document.createElement("div");

                    const fileName = document.createElement("div");

                    fileName.className = "fw-semibold small";

                    fileName.textContent = attachment.fileName || "Unnamed file";

                    const metadata = document.createElement("div");

                    metadata.className = "text-muted small";

                    metadata.textContent =
                        `${formatFileSize(attachment.fileSizeBytes)} · ` +
                        `${attachment.username || "Unknown User"} · ` +
                        `${formatDate(attachment.uploadedAt)}`;

                    details.appendChild(fileName);
                    details.appendChild(metadata);

                    fileInfo.appendChild(fileIcon);
                    fileInfo.appendChild(details);

                    // Attachment Actions

                    const actions = document.createElement("div");

                    actions.className = "d-flex gap-2";

                    // Download Button

                    const downloadButton = document.createElement("button");

                    downloadButton.type = "button";

                    downloadButton.className =
                        "btn btn-sm btn-outline-primary";

                    downloadButton.innerHTML =
                        '<i class="bi bi-download"></i>';

                    downloadButton.title = "Download";

                    downloadButton.addEventListener("click", () => {
                        downloadAttachment(attachment);
                    });

                    actions.appendChild(downloadButton);

                    // Delete Button - Only Attachment Owner

                    if (
                        currentUserId !== null &&
                        String(attachment.uploadedById) === String(currentUserId)
                    ) {

                        const deleteButton = document.createElement("button");

                        deleteButton.type = "button";

                        deleteButton.className =
                            "btn btn-sm btn-outline-danger";

                        deleteButton.innerHTML =
                            '<i class="bi bi-trash"></i>';

                        deleteButton.title = "Delete";

                        deleteButton.addEventListener("click", () => {
                            deleteAttachment(attachment.id);
                        });

                        actions.appendChild(deleteButton);
                    }

                    item.appendChild(fileInfo);
                    item.appendChild(actions);

                    bugAttachments.appendChild(item);
                });

            } catch (error) {

                console.error("Error loading attachments:", error);

                bugAttachments.innerHTML = `
            <div class="text-danger small">
                Failed to load attachments.
            </div>
        `;
            }
        }


        // ========================================
        // UPLOAD ATTACHMENT
        // ========================================

        if (attachmentForm) {

            attachmentForm.addEventListener("submit", async (event) => {

                event.preventDefault();

                const file = attachmentInput.files[0];

                if (!file) {

                    attachmentMessage.textContent =
                        "Please select a file.";

                    attachmentMessage.className =
                        "small mt-2 text-danger";

                    return;
                }

                // Frontend file size validation: 10 MB

                const maxFileSize = 10 * 1024 * 1024;

                if (file.size > maxFileSize) {

                    attachmentMessage.textContent =
                        "File size must not exceed 10 MB.";

                    attachmentMessage.className =
                        "small mt-2 text-danger";

                    return;
                }

                const formData = new FormData();

                formData.append("file", file);

                try {

                    uploadAttachmentBtn.disabled = true;

                    uploadAttachmentBtn.innerHTML = `
                <span class="spinner-border spinner-border-sm me-2"></span>
                Uploading...
            `;

                    attachmentMessage.textContent = "";

                    await authenticatedRequest(
                        `/bug-attachments/bug/${bugId}`,
                        {
                            method: "POST",
                            body: formData
                        }
                    );

                    attachmentForm.reset();

                    attachmentMessage.textContent =
                        "Attachment uploaded successfully!";

                    attachmentMessage.className =
                        "small mt-2 text-success";

                    await loadBugAttachments();

                } catch (error) {

                    console.error("Error uploading attachment:", error);

                    attachmentMessage.textContent =
                        error.message || "Failed to upload attachment.";

                    attachmentMessage.className =
                        "small mt-2 text-danger";

                } finally {

                    uploadAttachmentBtn.disabled = false;

                    uploadAttachmentBtn.innerHTML = `
                <i class="bi bi-cloud-upload me-1"></i>
                Upload
            `;
                }

            });
        }


        // ========================================
        // DOWNLOAD ATTACHMENT
        // ========================================

        async function downloadAttachment(attachment) {

            try {

                const token = getToken();

                const response = await fetch(
                    `${API_BASE_URL}/bug-attachments/${attachment.id}/download`,
                    {
                        method: "GET",
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    }
                );

                if (!response.ok) {

                    const errorMessage = await response.text();

                    throw new Error(
                        errorMessage || "Failed to download attachment."
                    );
                }

                const blob = await response.blob();

                const downloadUrl = window.URL.createObjectURL(blob);

                const link = document.createElement("a");

                link.href = downloadUrl;
                link.download = attachment.fileName || "attachment";

                document.body.appendChild(link);

                link.click();

                link.remove();

                window.URL.revokeObjectURL(downloadUrl);

            } catch (error) {

                console.error("Error downloading attachment:", error);

                alert(error.message || "Failed to download attachment.");
            }
        }


        // ========================================
        // DELETE ATTACHMENT
        // ========================================

        async function deleteAttachment(attachmentId) {

            if (!confirm("Are you sure you want to delete this attachment?")) {
                return;
            }

            try {

                await authenticatedRequest(
                    `/bug-attachments/${attachmentId}`,
                    {
                        method: "DELETE"
                    }
                );

                await loadBugAttachments();

                attachmentMessage.textContent =
                    "Attachment deleted successfully.";

                attachmentMessage.className =
                    "small mt-2 text-success";

            } catch (error) {

                console.error("Error deleting attachment:", error);

                attachmentMessage.textContent =
                    error.message || "Failed to delete attachment.";

                attachmentMessage.className =
                    "small mt-2 text-danger";
            }
        }


        // ========================================
        // OPEN EDIT COMMENT MODAL
        // ========================================

        function editComment(comment) {

            if (!editCommentModal) {

                console.error("Edit Comment Modal is not available.");
                return;
            }

            selectedCommentId = comment.id;

            editCommentInput.value = comment.content || "";

            editCommentMessage.textContent = "";
            editCommentMessage.className = "small mt-2";

            saveCommentBtn.disabled = false;

            saveCommentBtn.innerHTML = `
                <i class="bi bi-check-circle me-1"></i>
                Save Changes
            `;

            editCommentModal.show();
        }


        // ========================================
        // UPDATE COMMENT
        // ========================================

        if (editCommentForm) {

            editCommentForm.addEventListener("submit", async (event) => {

                event.preventDefault();

                const newContent = editCommentInput.value.trim();

                if (!newContent) {

                    editCommentMessage.textContent =
                        "Comment cannot be empty.";

                    editCommentMessage.className =
                        "small mt-2 text-danger";

                    return;
                }

                if (!selectedCommentId) {
                    return;
                }

                try {

                    saveCommentBtn.disabled = true;

                    saveCommentBtn.innerHTML = `
                        <span class="spinner-border spinner-border-sm me-2"></span>
                        Saving...
                    `;

                    editCommentMessage.textContent = "";

                    await authenticatedRequest(
                        `/bug-comments/${selectedCommentId}`,
                        {
                            method: "PUT",
                            body: JSON.stringify({
                                content: newContent
                            })
                        }
                    );

                    editCommentModal.hide();

                    selectedCommentId = null;

                    await loadBugComments();

                } catch (error) {

                    console.error("Error updating comment:", error);

                    editCommentMessage.textContent =
                        error.message || "Failed to update comment.";

                    editCommentMessage.className =
                        "small mt-2 text-danger";

                } finally {

                    saveCommentBtn.disabled = false;

                    saveCommentBtn.innerHTML = `
                        <i class="bi bi-check-circle me-1"></i>
                        Save Changes
                    `;
                }

            });
        }


        // ========================================
        // OPEN DELETE COMMENT MODAL
        // ========================================

        function deleteComment(commentId) {

            if (!deleteCommentModal) {

                console.error("Delete Comment Modal is not available.");
                return;
            }

            selectedCommentId = commentId;

            deleteCommentMessage.textContent = "";
            deleteCommentMessage.className = "small mt-2";

            confirmDeleteCommentBtn.disabled = false;

            confirmDeleteCommentBtn.innerHTML = `
                <i class="bi bi-trash me-1"></i>
                Delete
            `;

            deleteCommentModal.show();
        }


        // ========================================
        // CONFIRM DELETE COMMENT
        // ========================================

        if (confirmDeleteCommentBtn) {

            confirmDeleteCommentBtn.addEventListener("click", async () => {

                if (!selectedCommentId) {
                    return;
                }

                try {

                    confirmDeleteCommentBtn.disabled = true;

                    confirmDeleteCommentBtn.innerHTML = `
                        <span class="spinner-border spinner-border-sm me-2"></span>
                        Deleting...
                    `;

                    deleteCommentMessage.textContent = "";

                    await authenticatedRequest(
                        `/bug-comments/${selectedCommentId}`,
                        {
                            method: "DELETE"
                        }
                    );

                    deleteCommentModal.hide();

                    selectedCommentId = null;

                    await loadBugComments();

                } catch (error) {

                    console.error("Error deleting comment:", error);

                    deleteCommentMessage.textContent =
                        error.message || "Failed to delete comment.";

                    deleteCommentMessage.className =
                        "small mt-2 text-danger";

                } finally {

                    confirmDeleteCommentBtn.disabled = false;

                    confirmDeleteCommentBtn.innerHTML = `
                        <i class="bi bi-trash me-1"></i>
                        Delete
                    `;
                }

            });
        }


        // ========================================
        // RESET MODAL STATE WHEN CLOSED
        // ========================================

        if (editCommentModalElement) {

            editCommentModalElement.addEventListener("hidden.bs.modal", () => {

                selectedCommentId = null;

                editCommentForm.reset();

                editCommentMessage.textContent = "";
                editCommentMessage.className = "small mt-2";
            });
        }

        if (deleteCommentModalElement) {

            deleteCommentModalElement.addEventListener("hidden.bs.modal", () => {

                selectedCommentId = null;

                deleteCommentMessage.textContent = "";
                deleteCommentMessage.className = "small mt-2";
            });
        }


        // ========================================
        // UPDATE BUG STATUS
        // ========================================

        updateBugStatusForm.addEventListener("submit", async (event) => {

            event.preventDefault();

            const selectedStatus = newBugStatus.value;

            if (!selectedStatus) {

                statusUpdateMessage.textContent =
                    "Please select a new status.";

                statusUpdateMessage.className =
                    "small mt-3 text-danger";

                return;
            }

            try {

                updateBugStatusBtn.disabled = true;

                updateBugStatusBtn.innerHTML = `
                    <span class="spinner-border spinner-border-sm me-2"></span>
                    Updating...
                `;

                statusUpdateMessage.textContent = "";

                await authenticatedRequest(
                    `/bugs/${bugId}/status`,
                    {
                        method: "PATCH",
                        body: JSON.stringify({
                            status: selectedStatus
                        })
                    }
                );

                statusUpdateMessage.textContent =
                    "Bug status updated successfully!";

                statusUpdateMessage.className =
                    "small mt-3 text-success";

                await loadBugDetails();

                newBugStatus.value = "";

            } catch (error) {

                console.error("Error updating bug status:", error);

                statusUpdateMessage.textContent =
                    error.message || "Failed to update bug status.";

                statusUpdateMessage.className =
                    "small mt-3 text-danger";

            } finally {

                updateBugStatusBtn.innerHTML = `
                    <i class="bi bi-check-circle me-1"></i>
                    Update Status
                `;

                if (newBugStatus.disabled) {
                    updateBugStatusBtn.disabled = true;
                } else {
                    updateBugStatusBtn.disabled = false;
                }
            }

        });

        // ========================================
        // DELETE BUG
        // ========================================

        const deleteBugBtn = document.getElementById("deleteBugBtn");

        if (deleteBugBtn) {

            deleteBugBtn.addEventListener("click", async () => {

                if (!bugId) {
                    alert("Bug ID not found.");
                    return;
                }

                const confirmed = confirm(
                    "Are you sure you want to delete this bug?"
                );

                if (!confirmed) {
                    return;
                }

                try {

                    deleteBugBtn.disabled = true;

                    deleteBugBtn.innerHTML = `
                <span class="spinner-border spinner-border-sm me-1"></span>
                Deleting...
            `;

                    // Call DELETE API
                    await authenticatedRequest(
                        `/bugs/${bugId}`,
                        {
                            method: "DELETE"
                        }
                    );

                    alert("Bug deleted successfully!");

                    // Redirect to the original Project Details page
                    if (currentProjectId) {

                        window.location.href =
                            `project_details.html?id=${currentProjectId}`;

                    } else {

                        window.location.href = "projects.html";
                    }

                } catch (error) {

                    console.error("Delete bug error:", error);

                    alert(
                        error.message ||
                        "Something went wrong while deleting the bug."
                    );

                    deleteBugBtn.disabled = false;

                    deleteBugBtn.innerHTML = `
                <i class="bi bi-trash me-1"></i>
                Delete
            `;
                }
            });
        }

        // ========================================
        // INITIALIZE PAGE
        // ========================================

        loadBugDetails();
        loadBugComments();
        loadBugAttachments();


    });

}
//Render Bug Lanel 
function renderBugLabels(labels) {
    const container = document.getElementById("bugLabels");

    if (!container) return;

    container.innerHTML = "";

    if (!labels || labels.length === 0) {
        return;
    }

    labels.forEach(label => {
        const badge = document.createElement("span");

        badge.className = "bd-label-badge";
        badge.textContent = label.labelName;

        container.appendChild(badge);
    });
}