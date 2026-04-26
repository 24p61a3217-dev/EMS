let dashboardData = null;
let editingEventId = null;
let activeRegistrationEventId = null;
let activeRegistrationEventTitle = null;

document.addEventListener("DOMContentLoaded", async () => {
    const session = requireRole("ADMIN");
    document.getElementById("adminName").textContent = session.user.fullName;
    document.getElementById("logoutButton").addEventListener("click", logout);
    document.getElementById("eventForm").addEventListener("submit", submitEventForm);
    document.getElementById("eventFormReset").addEventListener("click", resetEventForm);
    document.getElementById("eventsTableBody").addEventListener("click", handleEventTableAction);
    document.getElementById("lookupForm").addEventListener("submit", lookupCode);
    document.getElementById("downloadAllReport").addEventListener("click", downloadAllReport);
    document.getElementById("registrationTableBody").addEventListener("click", handleCheckIn);
    await loadDashboard();
});

async function loadDashboard() {
    dashboardData = await apiFetch("/api/admin/dashboard");
    renderDashboard();
}

function renderDashboard() {
    const { stats, events, recentRegistrations } = dashboardData;
    document.getElementById("totalEvents").textContent = stats.totalEvents;
    document.getElementById("totalRegistrations").textContent = stats.totalRegistrations;
    document.getElementById("checkedInCount").textContent = stats.checkedInCount;
    document.getElementById("totalStudents").textContent = stats.totalStudents;

    const eventsTableBody = document.getElementById("eventsTableBody");
    if (!events.length) {
        eventsTableBody.innerHTML = `<tr><td colspan="8"><div class="empty-state">No events created yet. Use the form to add your first event.</div></td></tr>`;
    } else {
        eventsTableBody.innerHTML = events.map((event) => `
            <tr>
                <td>
                    <strong>${escapeHtml(event.title)}</strong><br>
                    <span class="muted">${escapeHtml(event.category)}</span>
                </td>
                <td>${formatDate(event.eventDate)}<br><span class="muted">${formatTime(event.eventTime)}</span></td>
                <td>${escapeHtml(event.venue)}</td>
                <td>${statusBadge(event.status)}</td>
                <td>${event.registrationCount}</td>
                <td>${event.checkedInCount}</td>
                <td>${event.remainingSeats ?? "Unlimited"}</td>
                <td>
                    <div class="table-actions">
                        <button class="mini-btn primary" data-action="view" data-id="${event.id}">Registrations</button>
                        <button class="mini-btn" data-action="edit" data-id="${event.id}">Edit</button>
                        <button class="mini-btn warn" data-action="delete" data-id="${event.id}">Delete</button>
                    </div>
                </td>
            </tr>
        `).join("");
    }

    const recentTable = document.getElementById("recentRegistrationsBody");
    if (!recentRegistrations.length) {
        recentTable.innerHTML = `<tr><td colspan="5"><div class="empty-state">No registrations yet.</div></td></tr>`;
    } else {
        recentTable.innerHTML = recentRegistrations.map((registration) => `
            <tr>
                <td>${escapeHtml(registration.studentName)}</td>
                <td>${escapeHtml(registration.eventTitle)}</td>
                <td><code>${escapeHtml(registration.registrationCode)}</code></td>
                <td>${checkedBadge(registration.checkedIn)}</td>
                <td>${formatDateTime(registration.registeredAt)}</td>
            </tr>
        `).join("");
    }
}

async function submitEventForm(event) {
    event.preventDefault();
    const form = document.getElementById("eventForm");
    const submitButton = form.querySelector("button[type='submit']");
    setButtonLoading(submitButton, true, editingEventId ? "Update Event" : "Create Event");

    const payload = {
        title: document.getElementById("title").value.trim(),
        category: document.getElementById("category").value.trim(),
        description: document.getElementById("description").value.trim(),
        eventDate: document.getElementById("eventDate").value,
        eventTime: document.getElementById("eventTime").value,
        venue: document.getElementById("venue").value.trim(),
        organizer: document.getElementById("organizer").value.trim(),
        capacity: document.getElementById("capacity").value ? Number(document.getElementById("capacity").value) : null,
        status: document.getElementById("status").value
    };

    try {
        if (editingEventId) {
            await apiFetch(`/api/admin/events/${editingEventId}`, {
                method: "PUT",
                body: JSON.stringify(payload)
            });
            flash("Event updated successfully.");
        } else {
            await apiFetch("/api/admin/events", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            flash("Event created successfully.");
        }
        resetEventForm();
        await loadDashboard();
    } catch (error) {
        flash(error.message, "error");
    } finally {
        setButtonLoading(submitButton, false, editingEventId ? "Update Event" : "Create Event");
    }
}

function resetEventForm() {
    editingEventId = null;
    document.getElementById("eventForm").reset();
    document.getElementById("status").value = "OPEN";
    document.getElementById("formHeading").textContent = "Create New Event";
    document.getElementById("submitEventButton").textContent = "Create Event";
}

async function handleEventTableAction(event) {
    const button = event.target.closest("button[data-action]");
    if (!button) {
        return;
    }
    const eventId = Number(button.dataset.id);
    const action = button.dataset.action;
    const currentEvent = dashboardData.events.find((item) => item.id === eventId);

    if (action === "edit") {
        editingEventId = eventId;
        document.getElementById("formHeading").textContent = "Edit Event";
        document.getElementById("submitEventButton").textContent = "Update Event";
        document.getElementById("title").value = currentEvent.title;
        document.getElementById("category").value = currentEvent.category;
        document.getElementById("description").value = currentEvent.description;
        document.getElementById("eventDate").value = currentEvent.eventDate;
        document.getElementById("eventTime").value = currentEvent.eventTime.slice(0, 5);
        document.getElementById("venue").value = currentEvent.venue;
        document.getElementById("organizer").value = currentEvent.organizer;
        document.getElementById("capacity").value = currentEvent.capacity ?? "";
        document.getElementById("status").value = currentEvent.status;
        window.scrollTo({ top: 0, behavior: "smooth" });
        return;
    }

    if (action === "delete") {
        const confirmed = window.confirm(`Delete "${currentEvent.title}"? This also removes its registrations.`);
        if (!confirmed) {
            return;
        }
        try {
            await apiFetch(`/api/admin/events/${eventId}`, { method: "DELETE" });
            flash("Event deleted successfully.");
            await loadDashboard();
            document.getElementById("registrationPanel").classList.add("hidden");
        } catch (error) {
            flash(error.message, "error");
        }
        return;
    }

    if (action === "view") {
        await loadRegistrations(eventId, currentEvent.title);
    }
}

async function loadRegistrations(eventId, title) {
    try {
        activeRegistrationEventId = eventId;
        activeRegistrationEventTitle = title;
        const response = await apiFetch(`/api/admin/events/${eventId}/registrations`);
        const registrations = response.registrations;
        const panel = document.getElementById("registrationPanel");
        const titleElement = document.getElementById("registrationTitle");
        const body = document.getElementById("registrationTableBody");
        const reportButton = document.getElementById("downloadEventReport");
        titleElement.textContent = `Registrations for ${title}`;
        reportButton.onclick = () => downloadEventReport(eventId);

        if (!registrations.length) {
            body.innerHTML = `<tr><td colspan="6"><div class="empty-state">No students have registered for this event yet.</div></td></tr>`;
        } else {
            body.innerHTML = registrations.map((registration) => `
                <tr>
                    <td>${escapeHtml(registration.studentName)}<br><span class="muted">${escapeHtml(registration.studentEmail)}</span></td>
                    <td><code>${escapeHtml(registration.registrationCode)}</code></td>
                    <td>${checkedBadge(registration.checkedIn)}</td>
                    <td>${formatDateTime(registration.registeredAt)}</td>
                    <td>${registration.attendedAt ? formatDateTime(registration.attendedAt) : "-"}</td>
                    <td>
                        ${registration.checkedIn
                            ? '<span class="muted">Completed</span>'
                            : `<button class="mini-btn primary" data-checkin-id="${registration.id}">Mark Attended</button>`}
                    </td>
                </tr>
            `).join("");
        }
        panel.classList.remove("hidden");
    } catch (error) {
        flash(error.message, "error");
    }
}

async function handleCheckIn(event) {
    const button = event.target.closest("button[data-checkin-id]");
    if (!button) {
        return;
    }
    try {
        await apiFetch(`/api/admin/registrations/${button.dataset.checkinId}/check-in`, { method: "POST" });
        flash("Attendance marked successfully.");
        await loadDashboard();
        if (activeRegistrationEventId && activeRegistrationEventTitle) {
            await loadRegistrations(activeRegistrationEventId, activeRegistrationEventTitle);
        }
    } catch (error) {
        flash(error.message, "error");
    }
}

async function lookupCode(event) {
    event.preventDefault();
    const code = document.getElementById("lookupCode").value.trim();
    if (!code) {
        flash("Enter a registration code first.", "info");
        return;
    }
    try {
        const response = await apiFetch(`/api/admin/registrations/code/${encodeURIComponent(code)}`);
        const registration = response.registration;
        document.getElementById("lookupResult").innerHTML = `
            <div class="code-card">
                <strong>${escapeHtml(registration.studentName)}</strong>
                <p class="muted">${escapeHtml(registration.studentEmail)} • ${escapeHtml(registration.eventTitle)}</p>
                <div class="pill-row">
                    <span class="pill">${formatDate(registration.eventDate)}</span>
                    <span class="pill">${formatTime(registration.eventTime)}</span>
                    <span class="pill">${escapeHtml(registration.venue)}</span>
                </div>
                <div class="code-value">${escapeHtml(registration.registrationCode)}</div>
                <div style="margin-top: 14px;">${checkedBadge(registration.checkedIn)}</div>
                ${registration.checkedIn ? "" : `<div style="margin-top: 16px;"><button class="btn" id="quickCheckIn">Mark Attended</button></div>`}
            </div>
        `;
        const quickCheckIn = document.getElementById("quickCheckIn");
        if (quickCheckIn) {
            quickCheckIn.addEventListener("click", async () => {
                await apiFetch(`/api/admin/registrations/${registration.id}/check-in`, { method: "POST" });
                flash("Attendance marked successfully.");
                await loadDashboard();
                document.getElementById("lookupResult").innerHTML = "";
                document.getElementById("lookupCode").value = "";
            });
        }
    } catch (error) {
        flash(error.message, "error");
        document.getElementById("lookupResult").innerHTML = "";
    }
}

async function downloadAllReport() {
    try {
        const result = await apiFetch("/api/admin/reports/participants.csv", {}, "blob");
        triggerDownload(result.blob, result.fileName);
    } catch (error) {
        flash(error.message, "error");
    }
}

async function downloadEventReport(eventId) {
    try {
        const result = await apiFetch(`/api/admin/reports/events/${eventId}.csv`, {}, "blob");
        triggerDownload(result.blob, result.fileName);
    } catch (error) {
        flash(error.message, "error");
    }
}

function logout() {
    clearSession();
    window.location.href = "/";
}
