


const INVENTORY_API =
    "http://localhost:8082/BACKEND/InventoryController?action=list";

const CATEGORY_API =
    "http://localhost:8082/BACKEND/CategoryController";

const SUPPLIER_API =
    "http://localhost:8082/BACKEND/SupplierController";

const STOCK_API =
    "http://localhost:8082/BACKEND/StockController";

let dashboardProducts = [];
let dashboardCategories = [];
let dashboardSuppliers = [];
let dashboardTransactions = [];






// Load dashboard data
async function loadDashboard() {
    try {
        const results = await Promise.all([
            fetch(INVENTORY_API),
            fetch(CATEGORY_API),
            fetch(SUPPLIER_API),
            fetch(STOCK_API + "?action=statistics"),
            fetch(STOCK_API + "?action=transactions")
        ]);

        results.forEach(function (response) {
            if (!response.ok) {
                throw new Error("Unable to fetch dashboard data");
            }
        });

        dashboardProducts = await results[0].json();
        dashboardCategories = await results[1].json();
        dashboardSuppliers = await results[2].json();

        const stockStatistics = await results[3].json();
        dashboardTransactions = await results[4].json();

        updateStatistics(stockStatistics);
        updateStockMovement();
        updateInventorySummary();
        updateRecentProducts();
        updateRecentActivity();

    } catch (error) {
        console.error("Dashboard error:", error);
        alert(
            "Unable to load dashboard data. Please check whether Tomcat is running."
        );
    }
}

// Update the four dashboard cards
function updateStatistics(stockStatistics) {
    const cards = document.querySelectorAll(
        ".stats-grid .stat-card h2"
    );

    const values = [
        dashboardProducts.length,
        dashboardCategories.length,
        dashboardSuppliers.length,
        Number(stockStatistics.totalTransactions || 0)
    ];

    cards.forEach(function (card, index) {
        card.textContent = values[index].toLocaleString("en-IN");
    });
}

// Update stock-in and stock-out totals
// Update stock-in and stock-out totals based on selected period
function updateStockMovement() {
const stockPeriod = document.getElementById("stock-period");
const stockInValue = document.querySelector(".stock-in-value");
const stockOutValue = document.querySelector(".stock-out-value");


if (!stockPeriod || !stockInValue || !stockOutValue) {
    return;
}

const period = stockPeriod.value;
const now = new Date();
const startDate = new Date(now);

if (period === "week") {
    startDate.setDate(now.getDate() - 6);
    startDate.setHours(0, 0, 0, 0);
} else if (period === "month") {
    startDate.setDate(now.getDate() - 29);
    startDate.setHours(0, 0, 0, 0);
} else if (period === "year") {
    startDate.setMonth(now.getMonth() - 11);
    startDate.setDate(1);
    startDate.setHours(0, 0, 0, 0);
}

let totalIn = 0;
let totalOut = 0;

dashboardTransactions.forEach(function (transaction) {
    if (!transaction.date) {
        return;
    }

    const transactionDate = new Date(transaction.date);

    if (isNaN(transactionDate.getTime())) {
        return;
    }

    if (transactionDate < startDate || transactionDate > now) {
        return;
    }

    const quantity = Number(transaction.quantity) || 0;
    const type = String(transaction.type).toUpperCase();

    if (type === "STOCK_IN") {
        totalIn += quantity;
    } else if (type === "STOCK_OUT") {
        totalOut += quantity;
    }
});

stockInValue.textContent = totalIn.toLocaleString("en-IN");
stockOutValue.textContent = totalOut.toLocaleString("en-IN");


}

// Update totals when the selected period changes
const stockPeriodDropdown = document.getElementById("stock-period");

if (stockPeriodDropdown) {
stockPeriodDropdown.addEventListener("change", updateStockMovement);
}


// Update inventory summary
function updateInventorySummary() {
    const totalQuantity = dashboardProducts.reduce(function (total, product) {
        return total + Number(product.quantity || 0);
    }, 0);

    const donutTotal = document.querySelector(".donut-center h2");

    if (donutTotal) {
        donutTotal.textContent = totalQuantity.toLocaleString("en-IN");
    }

    const categoryCounts = {};

    dashboardProducts.forEach(function (product) {
        const categoryId = Number(product.categoryId);

        categoryCounts[categoryId] =
            (categoryCounts[categoryId] || 0) + 1;
    });

    const categoryNames = {};

    dashboardCategories.forEach(function (category) {
        categoryNames[Number(category.category_id)] =
            category.category_name;
    });

    const legend = document.querySelector(".inventory-legend");

    if (!legend) {
        return;
    }

    const totalProducts = dashboardProducts.length;

    if (totalProducts === 0) {
        legend.innerHTML = "<p>No products available.</p>";
        return;
    }

    const categoryIds = Object.keys(categoryCounts);

    legend.innerHTML = categoryIds.map(function (id) {
        const count = categoryCounts[id];

        const percentage = Math.round(
            count * 100 / totalProducts
        );

        const name = categoryNames[id] || "Unknown Category";

        return `
            <div class="legend-item">
                <span class="legend-label">
                    <i class="legend-dot blue-dot"></i>
                    ${escapeHTML(name)}
                </span>
                <strong>${percentage}%</strong>
            </div>
        `;
    }).join("");
}

// Display the four latest products
function updateRecentProducts() {
    const table = document.querySelector(
        ".bottom-grid .content-card:last-child tbody"
    );

    if (!table) {
        return;
    }

    if (dashboardProducts.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="3">No products available.</td>
            </tr>
        `;
        return;
    }

    const latestProducts = [...dashboardProducts]
        .sort(function (a, b) {
            return Number(b.id) - Number(a.id);
        })
        .slice(0, 4);

    table.innerHTML = "";

    latestProducts.forEach(function (product) {
        const category = dashboardCategories.find(function (item) {
            return Number(item.category_id) ===
                   Number(product.categoryId);
        });

        const categoryName = category
            ? category.category_name
            : "Unknown";

        const productName = product.name || "Unnamed Product";

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>
                <div class="product-info">
                    <div class="product-icon product-blue"></div>
                    <span class="dashboard-product-name"></span>
                </div>
            </td>
            <td class="dashboard-category-name"></td>
            <td>
                <span class="quantity-badge">
                    ${Number(product.quantity || 0)}
                </span>
            </td>
        `;

        row.querySelector(".product-icon").textContent =
            productName.charAt(0).toUpperCase();

        row.querySelector(".dashboard-product-name").textContent =
            productName;

        row.querySelector(".dashboard-category-name").textContent =
            categoryName;

        table.appendChild(row);
    });
}

// Display latest stock transactions
function updateRecentActivity() {
    const activityList = document.querySelector(".activity-list");

    if (!activityList) {
        return;
    }

    const recentTransactions = [...dashboardTransactions]
        .sort(function (a, b) {
            return new Date(b.date) - new Date(a.date);
        })
        .slice(0, 4);

    if (recentTransactions.length === 0) {
        activityList.innerHTML = `
            <p>No stock transactions recorded yet.</p>
        `;
        return;
    }

    activityList.innerHTML = "";

    recentTransactions.forEach(function (transaction) {
        const isStockIn =
            String(transaction.type).toUpperCase() === "STOCK_IN";

        const title = isStockIn
            ? "Stock added"
            : "Stock removed";

        const iconClass = isStockIn
            ? "activity-green"
            : "activity-orange";

        const icon = isStockIn ? "⇧" : "⇩";

        const description =
            Number(transaction.quantity) +
            " units of " +
            (transaction.productName || "product");

        const dateText = transaction.date
            ? new Date(transaction.date).toLocaleString()
            : "Date unavailable";

        const item = document.createElement("div");

        item.className = "activity-item";

        item.innerHTML = `
            <div class="activity-icon ${iconClass}">${icon}</div>

            <div class="activity-details">
                <h4>${title}</h4>
                <p class="activity-description"></p>
                <span class="activity-date"></span>
            </div>
        `;

        item.querySelector(".activity-description").textContent =
            description;

        item.querySelector(".activity-date").textContent =
            dateText;

        activityList.appendChild(item);
    });
}

// Escape HTML when inserting database text
function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, function (character) {
        const replacements = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        };

        return replacements[character];
    });
}

// Reload dashboard when the page opens
loadDashboard();

// Notification button
const notificationButton = document.querySelector(".icon-button");

notificationButton.addEventListener("click", function () {
    alert("You are all caught up! No new notifications.");
});

// Display username from URL
// Display username and role
// Display username from URL
const params = new URLSearchParams(window.location.search);
const username = params.get("username");

if (username) {
    document.querySelectorAll(".logged-username").forEach(function (element) {
        element.textContent = username;
    });

    document.querySelectorAll(".user-avatar").forEach(function (element) {
        element.textContent = username.charAt(0).toUpperCase();
    });
}


// Logout
function logoutUser() {
    const form = document.createElement("form");

    form.method = "POST";
    form.action = "http://localhost:8082/BACKEND/UserController";

    const action = document.createElement("input");
    action.type = "hidden";
    action.name = "action";
    action.value = "logout";

    form.appendChild(action);
    document.body.appendChild(form);
    form.submit();
}
