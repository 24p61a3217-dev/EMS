document.addEventListener("DOMContentLoaded", () => {
    const session = getSession();
    if (session?.user?.role) {
        redirectByRole(session.user.role);
        return;
    }

    const roleButtons = [...document.querySelectorAll("[data-role-switch]")];
    const roleField = document.getElementById("expectedRole");
    const loginTitle = document.getElementById("loginTitle");
    const loginForm = document.getElementById("loginForm");
    const signupForm = document.getElementById("signupForm");
    const adminDemo = document.getElementById("useAdminDemo");
    const studentDemo = document.getElementById("useStudentDemo");

    roleButtons.forEach((button) => {
        button.addEventListener("click", () => {
            roleButtons.forEach((item) => item.classList.remove("active"));
            button.classList.add("active");
            roleField.value = button.dataset.roleSwitch;
            loginTitle.textContent = `${button.dataset.roleSwitchLabel} Login`;
        });
    });

    adminDemo.addEventListener("click", () => fillDemo("admin@campus.local", "admin123", "ADMIN"));
    studentDemo.addEventListener("click", () => fillDemo("student@campus.local", "student123", "STUDENT"));

    loginForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const submitButton = loginForm.querySelector("button[type='submit']");
        setButtonLoading(submitButton, true, "Log In");

        try {
            const payload = {
                email: document.getElementById("loginEmail").value.trim(),
                password: document.getElementById("loginPassword").value,
                expectedRole: roleField.value
            };
            const response = await apiFetch("/api/auth/login", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            setSession(response);
            flash("Login successful. Redirecting...", "success");
            setTimeout(() => redirectByRole(response.user.role), 450);
        } catch (error) {
            flash(error.message, "error");
        } finally {
            setButtonLoading(submitButton, false, "Log In");
        }
    });

    signupForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const submitButton = signupForm.querySelector("button[type='submit']");
        setButtonLoading(submitButton, true, "Create Student Account");

        try {
            const payload = {
                fullName: document.getElementById("signupName").value.trim(),
                email: document.getElementById("signupEmail").value.trim(),
                password: document.getElementById("signupPassword").value
            };
            const response = await apiFetch("/api/auth/signup", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            setSession(response);
            flash("Student account created successfully.", "success");
            setTimeout(() => redirectByRole(response.user.role), 450);
        } catch (error) {
            flash(error.message, "error");
        } finally {
            setButtonLoading(submitButton, false, "Create Student Account");
        }
    });

    function fillDemo(email, password, role) {
        document.getElementById("loginEmail").value = email;
        document.getElementById("loginPassword").value = password;
        roleButtons.forEach((button) => {
            button.classList.toggle("active", button.dataset.roleSwitch === role);
        });
        const activeButton = roleButtons.find((button) => button.dataset.roleSwitch === role);
        roleField.value = role;
        loginTitle.textContent = `${activeButton.dataset.roleSwitchLabel} Login`;
    }
});
