const SESSION_KEY = "ems_session";

function getSession() {
    const raw = localStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
}

function setSession(session) {
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

function clearSession() {
    localStorage.removeItem(SESSION_KEY);
}

function redirectByRole(role) {
    window.location.href = role === "ADMIN" ? "/admin.html" : "/student.html";
}

function requireRole(role) {
    const session = getSession();
    if (!session || !session.token || !session.user || session.user.role !== role) {
        clearSession();
        window.location.href = "/";
        throw new Error("Unauthorized");
    }
    return session;
}

async function apiFetch(path, options = {}, responseType = "json") {
    const session = getSession();
    const headers = new Headers(options.headers || {});
    headers.set("Accept", "application/json");

    if (options.body && !(options.body instanceof FormData) && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }
    if (session?.token) {
        headers.set("Authorization", `Bearer ${session.token}`);
    }

    const response = await fetch(path, { ...options, headers });
    if (response.status === 401) {
        clearSession();
        flash("Your session ended. Please log in again.", "error");
        setTimeout(() => {
            window.location.href = "/";
        }, 600);
        throw new Error("Unauthorized");
    }

    if (responseType === "blob") {
        if (!response.ok) {
            const errorData = await safeJson(response);
            throw new Error(errorData.message || "Request failed.");
        }
        return {
            blob: await response.blob(),
            fileName: parseFileName(response.headers.get("Content-Disposition"))
        };
    }

    const data = await safeJson(response);
    if (!response.ok) {
        throw new Error(data.message || "Request failed.");
    }
    return data;
}

async function safeJson(response) {
    try {
        return await response.json();
    } catch (error) {
        return {};
    }
}

function parseFileName(header) {
    if (!header) {
        return "report.csv";
    }
    const match = header.match(/filename=\"?([^\";]+)\"?/i);
    return match ? match[1] : "report.csv";
}

function triggerDownload(blob, fileName) {
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement("a");
    anchor.href = url;
    anchor.download = fileName;
    document.body.appendChild(anchor);
    anchor.click();
    anchor.remove();
    URL.revokeObjectURL(url);
}

function flash(message, type = "success") {
    const current = document.querySelector(".flash");
    if (current) {
        current.remove();
    }
    const element = document.createElement("div");
    element.className = `flash ${type}`;
    element.textContent = message;
    document.body.appendChild(element);
    setTimeout(() => element.remove(), 3200);
}

function setButtonLoading(button, loading, idleLabel) {
    if (!button) {
        return;
    }
    if (loading) {
        button.dataset.idleLabel = idleLabel || button.textContent;
        button.disabled = true;
        button.textContent = "Please wait...";
    } else {
        button.disabled = false;
        button.textContent = button.dataset.idleLabel || idleLabel || "Submit";
    }
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#39;");
}

function formatDate(value) {
    if (!value) {
        return "-";
    }
    return new Date(`${value}T00:00:00`).toLocaleDateString(undefined, {
        day: "numeric",
        month: "short",
        year: "numeric"
    });
}

function formatTime(value) {
    if (!value) {
        return "-";
    }
    const [hour, minute] = value.split(":");
    const date = new Date();
    date.setHours(Number(hour), Number(minute), 0, 0);
    return date.toLocaleTimeString(undefined, {
        hour: "numeric",
        minute: "2-digit"
    });
}

function formatDateTime(value) {
    if (!value) {
        return "-";
    }
    return new Date(value).toLocaleString(undefined, {
        day: "numeric",
        month: "short",
        year: "numeric",
        hour: "numeric",
        minute: "2-digit"
    });
}

function statusBadge(status) {
    const normalized = String(status || "OPEN").toLowerCase();
    return `<span class="badge ${normalized}">${escapeHtml(status)}</span>`;
}

function checkedBadge(checked) {
    return checked
        ? '<span class="badge checked">Checked In</span>'
        : '<span class="badge pending">Registered</span>';
}
