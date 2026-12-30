
const loginForm = document.getElementById("loginForm");
const messageBox = document.getElementById("message");
const loginBtn = document.getElementById("loginBtn");

// Show / hide password
document.querySelectorAll(".toggle-password").forEach(button => {
    button.addEventListener("click", () => {
        const input = document.getElementById(button.dataset.target);

        if (input.type === "password") {
            input.type = "text";
            button.textContent = "Hide";
        } else {
            input.type = "password";
            button.textContent = "Show";
        }
    });
});

function showMessage(message, type) {
    messageBox.textContent = message;
    messageBox.className = `message ${type}`;
}

// Login
loginForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const usernameOrEmail =
        document.getElementById("usernameOrEmail").value.trim();

    const password =
        document.getElementById("password").value;

    loginBtn.disabled = true;
    loginBtn.textContent = "Logging in...";

    try {
        const data = await apiRequest("/auth/login", {
            method: "POST",
            body: JSON.stringify({
                usernameOrEmail,
                password
            })
        });

        if (!data.accessToken) {
            throw new Error("Login response did not contain an access token.");
        }

        // Save JWT and user information
        saveAuthData(data);

        showMessage("Login successful! Redirecting...", "success");

        setTimeout(() => {
            window.location.href = "dashboard.html";
        }, 700);

    } catch (error) {
        showMessage(error.message, "error");
    } finally {
        loginBtn.disabled = false;
        loginBtn.textContent = "Log In";
    }
});
