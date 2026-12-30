
const otpForm = document.getElementById("otpForm");
const otpInput = document.getElementById("otp");
const messageBox = document.getElementById("message");
const verifyBtn = document.getElementById("verifyBtn");
const resendBtn = document.getElementById("resendBtn");

const email = sessionStorage.getItem("pendingVerificationEmail");

function showMessage(message, type) {
    messageBox.textContent = message;
    messageBox.className = `message ${type}`;
}

// Make sure an email exists
if (!email) {
    showMessage(
        "Verification email not found. Please register again.",
        "error"
    );

    verifyBtn.disabled = true;
    resendBtn.disabled = true;
}

// Only allow numbers
otpInput.addEventListener("input", () => {
    otpInput.value = otpInput.value.replace(/\D/g, "").slice(0, 6);
});

// Verify OTP
otpForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    if (!email) return;

    const otp = otpInput.value.trim();

    if (!/^\d{6}$/.test(otp)) {
        showMessage("Please enter a valid 6-digit OTP.", "error");
        return;
    }

    verifyBtn.disabled = true;
    verifyBtn.textContent = "Verifying...";

    try {
        const data = await apiRequest("/auth/verify-otp", {
            method: "POST",
            body: JSON.stringify({
                email,
                otp
            })
        });

        showMessage(
            data.message || "Email verified successfully!",
            "success"
        );

        sessionStorage.removeItem("pendingVerificationEmail");

        setTimeout(() => {
            window.location.href = "login.html";
        }, 1200);

    } catch (error) {
        showMessage(error.message, "error");
    } finally {
        verifyBtn.disabled = false;
        verifyBtn.textContent = "Verify Email";
    }
});

// Resend OTP cooldown
let remainingSeconds = 60;
let countdownTimer = null;

function startCountdown() {
    remainingSeconds = 60;
    resendBtn.disabled = true;

    resendBtn.textContent = `Resend Code (${remainingSeconds}s)`;

    countdownTimer = setInterval(() => {
        remainingSeconds--;

        if (remainingSeconds <= 0) {
            clearInterval(countdownTimer);
            resendBtn.disabled = false;
            resendBtn.textContent = "Resend Code";
        } else {
            resendBtn.textContent =
                `Resend Code (${remainingSeconds}s)`;
        }
    }, 1000);
}

// Start initial cooldown
if (email) {
    startCountdown();
}

// Resend OTP
resendBtn.addEventListener("click", async function () {
    if (!email) return;

    resendBtn.disabled = true;
    resendBtn.textContent = "Sending...";

    try {
        const data = await apiRequest("/auth/resend-otp", {
            method: "POST",
            body: JSON.stringify({
                email
            })
        });

        showMessage(
            data.message || "A new verification code has been sent.",
            "success"
        );

        startCountdown();

    } catch (error) {
        showMessage(error.message, "error");

        // If the request fails, allow retry after 60 seconds
        startCountdown();
    }
});
