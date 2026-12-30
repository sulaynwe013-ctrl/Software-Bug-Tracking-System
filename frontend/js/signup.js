
const signupForm = document.getElementById("signupForm");
const messageBox = document.getElementById("message");
const signupBtn = document.getElementById("signupBtn");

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

// Show message
function showMessage(message, type) {
    messageBox.textContent = message;
    messageBox.className = `message ${type}`;
}

signupForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const fullName = document.getElementById("fullName").value.trim();
    const username = document.getElementById("username").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    if (password !== confirmPassword) {
        showMessage("Passwords do not match.", "error");
        return;
    }

    if (password.length < 8) {
        showMessage("Password must contain at least 8 characters.", "error");
        return;
    }

    const requestData = {
        fullName,
        username,
        email,
        password
    };

    signupBtn.disabled = true;
    signupBtn.textContent = "Creating Account...";

    try {
        const data = await apiRequest("/auth/register", {
            method: "POST",
            body: JSON.stringify(requestData)
        });

        // Store email temporarily for OTP verification
        sessionStorage.setItem("pendingVerificationEmail", email);

        showMessage(
            data.message || "Account created. Please verify your email.",
            "success"
        );

        setTimeout(() => {
            window.location.href = "verify-otp.html";
        }, 1000);

    } catch (error) {
        showMessage(error.message, "error");
    } finally {
        signupBtn.disabled = false;
        signupBtn.textContent = "Create Account";
    }
});
