document.addEventListener("DOMContentLoaded", () => {

    const notificationBtn = document.getElementById("notificationBtn");
    const notificationDropdown = document.getElementById("notificationDropdown");
    const notificationBadge = document.getElementById("notificationBadge");
    const notificationList = document.getElementById("notificationList");
    const markAllReadBtn = document.getElementById("markAllReadBtn");

    if (!notificationBtn || !notificationDropdown ||
        !notificationBadge || !notificationList || !markAllReadBtn) {
        return;
    }

    let notifications = [];

    // =====================================
    // GET UNREAD COUNT
    // =====================================

    async function loadUnreadCount() {

        try {
            const result = await authenticatedRequest(
                "/notifications/unread-count"
            );

            // Support either a raw number or an object response.
            const count = Number(
                typeof result === "object"
                    ? result.unreadCount ?? result.count ?? 0
                    : result
            );

            notificationBadge.textContent = count > 99 ? "99+" : count;
            notificationBadge.hidden = count <= 0;

        } catch (error) {
            console.error("Failed to load unread count:", error);
        }
    }


    // =====================================
    // LOAD NOTIFICATIONS
    // =====================================

    async function loadNotifications() {

        notificationList.innerHTML =
            `<div class="notification-loading">Loading notifications...</div>`;

        try {
            const result = await authenticatedRequest("/notifications");

            notifications = Array.isArray(result) ? result : [];

            renderNotifications();

            await loadUnreadCount();

        } catch (error) {

            console.error("Failed to load notifications:", error);

            notificationList.innerHTML =
                `<div class="notification-error">
                    Failed to load notifications.
                 </div>`;
        }
    }


    // =====================================
    // RENDER NOTIFICATIONS
    // =====================================

    function renderNotifications() {

        notificationList.innerHTML = "";

        if (notifications.length === 0) {

            notificationList.innerHTML =
                `<div class="notification-empty">
                    <i class="bi bi-bell-slash fs-4 d-block mb-2"></i>
                    No notifications yet.
                 </div>`;

            return;
        }

        notifications.forEach(notification => {

            const isRead = notification.read ?? notification.isRead ?? false;

            const item = document.createElement("div");
            item.className = `notification-item ${!isRead ? "unread" : ""}`;

            const icon = getNotificationIcon(notification.type);

            const iconDiv = document.createElement("div");
            iconDiv.className = "notification-icon";
            iconDiv.innerHTML = `<i class="bi ${icon}"></i>`;

            const content = document.createElement("div");
            content.className = "notification-content";

            const title = document.createElement("div");
            title.className = "notification-title";
            title.textContent = notification.title || "Notification";

            const message = document.createElement("div");
            message.className = "notification-message";
            message.textContent = notification.message || "";

            const time = document.createElement("div");
            time.className = "notification-time";
            time.textContent = formatNotificationTime(notification.createdAt);

            content.append(title, message, time);
            item.append(iconDiv, content);

            if (!isRead) {
                const dot = document.createElement("div");
                dot.className = "notification-dot";
                item.appendChild(dot);
            }

            item.addEventListener("click", () => {
                openNotification(notification);
            });

            notificationList.appendChild(item);
        });
    }


    // =====================================
    // NOTIFICATION ICON
    // =====================================

    function getNotificationIcon(type) {

        const icons = {
            BUG_ASSIGNED: "bi-bug",
            BUG_STATUS_CHANGED: "bi-arrow-repeat",
            BUG_COMMENTED: "bi-chat-dots",
            PROJECT_MEMBER_ADDED: "bi-person-plus",
            PROJECT_ROLE_CHANGED: "bi-person-gear",
            PROJECT_MEMBER_REMOVED: "bi-person-dash"
        };

        return icons[type] || "bi-bell";
    }


    // =====================================
    // FORMAT DATE
    // =====================================

    function formatNotificationTime(dateValue) {

        if (!dateValue) return "";

        const date = new Date(dateValue);

        if (Number.isNaN(date.getTime())) return "";

        return date.toLocaleString();
    }


    // =====================================
    // OPEN NOTIFICATION
    // =====================================

    async function openNotification(notification) {

        const isRead = notification.read ?? notification.isRead ?? false;

        if (!isRead) {

            try {
                await authenticatedRequest(
                    `/notifications/${notification.id}/read`,
                    { method: "PATCH" }
                );

                notification.read = true;

            } catch (error) {
                console.error("Failed to mark notification as read:", error);
            }
        }

        await loadNotifications();

        notificationDropdown.hidden = true;

        if (!notification.referenceId) return;

        if (notification.referenceType === "BUG") {
            window.location.href =
                `bug-details.html?id=${notification.referenceId}`;
        }

        if (notification.referenceType === "PROJECT") {
            window.location.href =
                `project-details.html?id=${notification.referenceId}`;
        }
    }


    // =====================================
    // MARK ALL AS READ
    // =====================================

    markAllReadBtn.addEventListener("click", async (event) => {

        event.stopPropagation();

        try {

            await authenticatedRequest(
                "/notifications/read-all",
                { method: "PATCH" }
            );

            await loadNotifications();

        } catch (error) {
            console.error("Failed to mark all as read:", error);
            alert("Unable to mark notifications as read.");
        }
    });


    // =====================================
    // TOGGLE DROPDOWN
    // =====================================

    notificationBtn.addEventListener("click", async (event) => {

        event.stopPropagation();

        notificationDropdown.hidden = !notificationDropdown.hidden;

        if (!notificationDropdown.hidden) {
            await loadNotifications();
        }
    });


    // =====================================
    // CLOSE DROPDOWN
    // =====================================

    document.addEventListener("click", (event) => {

        if (!event.target.closest(".notification-wrapper")) {
            notificationDropdown.hidden = true;
        }
    });


    // =====================================
    // INITIAL LOAD
    // =====================================

    loadUnreadCount();

    // Refresh unread count every 30 seconds.
    setInterval(loadUnreadCount, 30000);

});