const ACTIVITY_API =
    "http://localhost:8082/BACKEND/ActivityLogController";

let allActivities = [];

// Load activities from the Java backend
async function loadActivities() {
    try {
        const response = await fetch(ACTIVITY_API);

        if (!response.ok) {
            throw new Error("Unable to load activity records");
        }

        allActivities = await response.json();

        displayActivities(allActivities);
        updateStatistics(allActivities);

    } catch (error) {
        console.error("Error loading activities:", error);

        document.getElementById("activityTable").innerHTML =
            `<tr><td colspan="7">Unable to load activities. Check the backend connection.</td></tr>`;
    }
}


// Display activities in the table
function displayActivities(activities) {
    const table = document.getElementById("activityTable");

    table.innerHTML = "";

    if (activities.length === 0) {
        table.innerHTML =
            `<tr><td colspan="7">No activity records found.</td></tr>`;

        document.getElementById("recordCount").textContent =
            "Showing 0 activities";

        return;
    }

    activities.forEach(activity => {
        const row = document.createElement("tr");

        const activityId = activity.id ?? "";
        const username = activity.username || "Unknown";
        const action = activity.action || "Unknown";
        const module = activity.module || "Unknown";
        const description = activity.description || "";
        const date = activity.date
            ? new Date(activity.date).toLocaleString()
            : "Not available";

        // The current controller does not return a status field.
        const status = activity.status || "Success";

        const values = [
            activityId,
            username,
            action,
            module,
            description,
            date,
            status
        ];

        values.forEach(value => {
            const cell = document.createElement("td");
            cell.textContent = value;
            row.appendChild(cell);
        });

        table.appendChild(row);
    });

    document.getElementById("recordCount").textContent =
        `Showing ${activities.length} activities`;
}


// Update statistics
function updateStatistics(activities) {
    document.getElementById("totalActivities").textContent =
        activities.length;

    const loginCount = activities.filter(activity => {
        const action = (activity.action || "").toLowerCase();
        return action === "login" || action === "logout";
    }).length;

   const createCount = activities.filter(activity => {
    const action = (activity.action || "").toLowerCase();
    return action === "create" || action === "insert";
}).length;

    const modifyCount = activities.filter(activity => {
        const action = (activity.action || "").toLowerCase();
        return action === "update" || action === "delete";
    }).length;

    document.getElementById("loginActivities").textContent =
        loginCount;

    document.getElementById("createActivities").textContent =
        createCount;

    document.getElementById("modifyActivities").textContent =
        modifyCount;
}


// Search and filter activities
function filterActivities() {
    const searchText =
        document.getElementById("searchInput").value.toLowerCase().trim();

    const selectedModule =
        document.getElementById("moduleFilter").value.toLowerCase();

    const selectedAction =
        document.getElementById("actionFilter").value.toLowerCase();

    const filteredActivities = allActivities.filter(activity => {
        const id = String(activity.id ?? "").toLowerCase();
        const username = (activity.username || "").toLowerCase();
        const action = (activity.action || "").toLowerCase();
        const module = (activity.module || "").toLowerCase();
        const description = (activity.description || "").toLowerCase();

        const matchesSearch =
            id.includes(searchText) ||
            username.includes(searchText) ||
            action.includes(searchText) ||
            module.includes(searchText) ||
            description.includes(searchText);

       const moduleMap = {
    "authentication": ["authentication", "login", "logout"],
    "dashboard": ["dashboard"],
    "products": ["products"],
    "categories": ["categories"],
    "suppliers": ["suppliers"],
    "stock management": ["stock management"]
};

const matchesModule =
    selectedModule === "all" ||
    (moduleMap[selectedModule] || []).includes(module);

       const actionMap = {
    "login": ["login"],
    "logout": ["logout"],
    "create": ["create", "insert"],
    "update": ["update"],
    "delete": ["delete"],
    "view": ["view"]
};

const matchesAction =
    selectedAction === "all" ||
    (actionMap[selectedAction] || []).includes(action);

        return matchesSearch && matchesModule && matchesAction;
    });

    displayActivities(filteredActivities);
}


// Search listener
document.getElementById("searchInput")
    .addEventListener("input", filterActivities);


// Module filter listener
document.getElementById("moduleFilter")
    .addEventListener("change", filterActivities);


// Action filter listener
document.getElementById("actionFilter")
    .addEventListener("change", filterActivities);


// Reset search and filters
document.getElementById("resetBtn").addEventListener("click", () => {
    document.getElementById("searchInput").value = "";
    document.getElementById("moduleFilter").value = "all";
    document.getElementById("actionFilter").value = "all";

    displayActivities(allActivities);
});


// Load activities when the page opens
document.addEventListener("DOMContentLoaded", loadActivities);