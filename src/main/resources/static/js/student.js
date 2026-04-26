document.addEventListener("DOMContentLoaded", async () => {
    const session = requireRole("STUDENT");
    document.getElementById("studentName").textContent = session.user.fullName;
    document.getElementById("logoutButton").addEventListener("click", () => {
        clearSession();
        window.location.href = "/";
    });
    document.getElementById("eventsGrid").addEventListener("click", handleRegisterClick);
    await loadStudentDashboard();
});

let studentDashboard = null;

async function loadStudentDashboard() {
    studentDashboard = await apiFetch("/api/student/dashboard");
    renderStudentDashboard();
}

function renderStudentDashboard() {
    const { stats, events, myRegistrations } = studentDashboard;
    document.getElementById("availableEvents").textContent = stats.availableEvents;
    document.getElementById("myRegistrationsCount").textContent = stats.myRegistrations;
    document.getElementById("checkedInCount").textContent = stats.checkedInCount;

    const grid = document.getElementById("eventsGrid");
    if (!events.length) {
        grid.innerHTML = `<div class="empty-state">No events are available yet. Please check back later.</div>`;
    } else {
        grid.innerHTML = events.map((event) => `
            <article class="event-card">
                <div class="section-head">
                    <div>
                        <h3>${escapeHtml(event.title)}</h3>
                        <span class="muted">${escapeHtml(event.category)}</span>
                    </div>
                    ${statusBadge(event.status)}
                </div>
                <p class="muted">${escapeHtml(event.description)}</p>
                <div class="event-meta">
                    <span>${formatDate(event.eventDate)}</span>
                    <span>${formatTime(event.eventTime)}</span>
                    <span>${escapeHtml(event.venue)}</span>
                    <span>${escapeHtml(event.organizer)}</span>
                </div>
                <div class="pill-row">
                    <span class="pill">Registered: ${event.registrationCount}</span>
                    <span class="pill">Capacity: ${event.capacity ?? "Unlimited"}</span>
                </div>
                ${event.alreadyRegistered ? `
                    <div class="code-card" style="margin-top: 16px;">
                        <strong>Your entry code</strong>
                        <div class="code-value">${escapeHtml(event.registrationCode)}</div>
                        <div style="margin-top: 12px;">${checkedBadge(event.checkedIn)}</div>
                    </div>
                ` : `
                    <div style="margin-top: 18px;">
                        <button class="btn" data-register-id="${event.id}" ${event.status !== "OPEN" ? "disabled" : ""}>
                            ${event.status === "OPEN" ? "Register for Event" : "Registration Closed"}
                        </button>
                    </div>
                `}
            </article>
        `).join("");
    }

    const body = document.getElementById("myRegistrationsBody");
    if (!myRegistrations.length) {
        body.innerHTML = `<tr><td colspan="6"><div class="empty-state">You have not registered for any events yet.</div></td></tr>`;
    } else {
        body.innerHTML = myRegistrations.map((registration) => `
            <tr>
                <td>${escapeHtml(registration.eventTitle)}</td>
                <td>${formatDate(registration.eventDate)}<br><span class="muted">${formatTime(registration.eventTime)}</span></td>
                <td>${escapeHtml(registration.venue)}</td>
                <td><code>${escapeHtml(registration.registrationCode)}</code></td>
                <td>${checkedBadge(registration.checkedIn)}</td>
                <td>${formatDateTime(registration.registeredAt)}</td>
            </tr>
        `).join("");
    }
}

async function handleRegisterClick(event) {
    const button = event.target.closest("button[data-register-id]");
    if (!button) {
        return;
    }
    const eventId = button.dataset.registerId;
    setButtonLoading(button, true, "Register for Event");
    try {
        const response = await apiFetch(`/api/student/events/${eventId}/register`, { method: "POST" });
        flash(`Registration successful. Your code is ${response.registrationCode}`, "success");
        await loadStudentDashboard();
    } catch (error) {
        flash(error.message, "error");
    } finally {
        setButtonLoading(button, false, "Register for Event");
    }
}
