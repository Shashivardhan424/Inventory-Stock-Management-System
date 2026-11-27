
const API_URL = "http://localhost:8082/BACKEND/StockController";

let products = [];
let transactions = [];

const totalStock = document.getElementById("totalStock");
const totalStockIn = document.getElementById("totalStockIn");
const totalStockOut = document.getElementById("totalStockOut");
const totalTransactions = document.getElementById("totalTransactions");

const inventoryTable = document.getElementById("inventoryTable");
const transactionTable = document.getElementById("transactionTable");

const stockModal = document.getElementById("stockModal");
const stockForm = document.getElementById("stockForm");

const modalTitle = document.getElementById("modalTitle");
const transactionType = document.getElementById("transactionType");

const productSelect = document.getElementById("productSelect");
const quantityInput = document.getElementById("quantity");
const remarksInput = document.getElementById("remarks");

const availableStock = document.getElementById("availableStock");
const submitBtn = document.getElementById("submitBtn");

const searchInput = document.getElementById("searchInput");
const typeFilter = document.getElementById("typeFilter");
const recordCount = document.getElementById("recordCount");


// LOAD DATA FROM JAVA BACKEND

async function loadData() {
    try {
        const responses = await Promise.all([
            fetch(API_URL + "?action=inventory"),
            fetch(API_URL + "?action=transactions"),
            fetch(API_URL + "?action=statistics")
        ]);

        for (const response of responses) {
            if (!response.ok) {
                throw new Error("Unable to load stock data.");
            }
        }

        products = await responses[0].json();
        transactions = await responses[1].json();

        const stats = await responses[2].json();

        totalStock.textContent =
            Number(stats.totalStock).toLocaleString("en-IN");

        totalStockIn.textContent =
            Number(stats.totalStockIn).toLocaleString("en-IN");

        totalStockOut.textContent =
            Number(stats.totalStockOut).toLocaleString("en-IN");

        totalTransactions.textContent =
            Number(stats.totalTransactions).toLocaleString("en-IN");

        displayInventory();
        displayProductOptions();
        displayTransactions();

    } catch (error) {
        console.error("Stock loading error:", error);
        alert("Unable to load stock data. Check Tomcat and the browser console.");
    }
}


// FIND PRODUCT

function findProduct(productId) {
    return products.find(function (product) {
        return Number(product.id) === Number(productId);
    });
}


// FORMAT DATE

function formatDate(dateValue) {
    const date = new Date(dateValue);

    if (isNaN(date.getTime())) {
        return dateValue || "-";
    }

    return date.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });
}


// DISPLAY INVENTORY

function displayInventory() {
    inventoryTable.innerHTML = "";

    if (products.length === 0) {
        inventoryTable.innerHTML =
            '<tr><td colspan="4">No products found.</td></tr>';
        return;
    }

    products.forEach(function (product) {
        let status;
        let statusClass;

        if (product.quantity === 0) {
            status = "Out of Stock";
            statusClass = "status-empty";
        } else if (product.quantity <= 10) {
            status = "Low Stock";
            statusClass = "status-low";
        } else {
            status = "Available";
            statusClass = "status-available";
        }

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${product.id}</td>
            <td class="product-name"></td>
            <td>${product.quantity.toLocaleString("en-IN")} units</td>
            <td>
                <span class="stock-status ${statusClass}">
                    ${status}
                </span>
            </td>
        `;

        row.querySelector(".product-name").textContent = product.name;

        inventoryTable.appendChild(row);
    });
}


// PRODUCT DROPDOWN

function displayProductOptions() {
    const selectedValue = productSelect.value;

    productSelect.innerHTML =
        '<option value="">Choose a product</option>';

    products.forEach(function (product) {
        const option = document.createElement("option");

        option.value = product.id;
        option.textContent =
            product.name + " (" + product.quantity + " available)";

        productSelect.appendChild(option);
    });

    if (products.some(function (product) {
        return String(product.id) === selectedValue;
    })) {
        productSelect.value = selectedValue;
    }
}


// TRANSACTION HISTORY

function displayTransactions() {
    transactionTable.innerHTML = "";

    const searchText = searchInput.value.trim().toLowerCase();
    const selectedType = typeFilter.value;

    const filteredTransactions = transactions.filter(function (transaction) {
        const productName =
            transaction.productName ||
            (findProduct(transaction.productId) || {}).name ||
            "Unknown Product";

        const matchesSearch =
            String(transaction.id).toLowerCase().includes(searchText) ||
            productName.toLowerCase().includes(searchText);

        const normalizedType =
            transaction.type === "STOCK_IN" ? "IN" :
            transaction.type === "STOCK_OUT" ? "OUT" :
            transaction.type;

        const matchesType =
            selectedType === "all" ||
            normalizedType === selectedType;

        return matchesSearch && matchesType;
    });

    if (filteredTransactions.length === 0) {
        transactionTable.innerHTML = `
            <tr>
                <td colspan="6" class="empty-message">
                    No transactions found.
                </td>
            </tr>
        `;
    } else {
        filteredTransactions.forEach(function (transaction) {
            const productName =
                transaction.productName ||
                (findProduct(transaction.productId) || {}).name ||
                "Unknown Product";

            const isStockIn = transaction.type === "STOCK_IN";
            const typeText = isStockIn ? "Stock In" : "Stock Out";
            const typeClass = isStockIn ? "stock-in" : "stock-out";
            const quantityClass = isStockIn ? "quantity-in" : "quantity-out";
            const quantitySign = isStockIn ? "+" : "-";

            const row = document.createElement("tr");

            row.innerHTML = `
                <td class="transaction-id"></td>
                <td class="product-name"></td>
                <td>
                    <span class="stock-badge ${typeClass}">
                        ${typeText}
                    </span>
                </td>
                <td class="${quantityClass}">
                    ${quantitySign}${transaction.quantity}
                </td>
                <td>${formatDate(transaction.date)}</td>
                <td class="remarks-cell"></td>
            `;

            row.querySelector(".transaction-id").textContent =
                transaction.id;

            row.querySelector(".product-name").textContent =
                productName;

            row.querySelector(".remarks-cell").textContent =
                transaction.remarks || "-";

            transactionTable.appendChild(row);
        });
    }

    recordCount.textContent =
        "Showing " + filteredTransactions.length + " transaction(s)";
}


// OPEN MODAL

function openStockModal(type) {
    stockForm.reset();

    transactionType.value = type;

    if (type === "IN") {
        modalTitle.textContent = "Add Stock";
        submitBtn.textContent = "Add Stock";
        submitBtn.className = "btn btn-primary";
    } else {
        modalTitle.textContent = "Remove Stock";
        submitBtn.textContent = "Remove Stock";
        submitBtn.className = "btn btn-danger";
    }

    availableStock.textContent =
        "Select a product to view available stock.";

    displayProductOptions();
    stockModal.classList.add("show");
}


// CLOSE MODAL

function closeStockModal() {
    stockModal.classList.remove("show");
    stockForm.reset();
}


// SHOW AVAILABLE STOCK

productSelect.addEventListener("change", function () {
    const product = findProduct(productSelect.value);

    availableStock.textContent = product
        ? product.name + " — Available stock: " +
          product.quantity + " units"
        : "Select a product to view available stock.";
});


// BUTTON EVENTS

document.getElementById("addStockBtn").addEventListener("click", function () {
    openStockModal("IN");
});

document.getElementById("removeStockBtn").addEventListener("click", function () {
    openStockModal("OUT");
});

document.getElementById("closeModal").addEventListener("click", closeStockModal);
document.getElementById("cancelBtn").addEventListener("click", closeStockModal);

stockModal.addEventListener("click", function (event) {
    if (event.target === stockModal) {
        closeStockModal();
    }
});


// SAVE STOCK TRANSACTION TO MYSQL

stockForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const productId = productSelect.value;
    const type = transactionType.value;
    const quantity = Number(quantityInput.value);
    const remarks = remarksInput.value.trim();

    const product = findProduct(productId);

    if (!product) {
        alert("Please select a product.");
        return;
    }

    if (!Number.isInteger(quantity) || quantity <= 0) {
        alert("Please enter a valid whole-number quantity.");
        return;
    }

    if (type === "OUT" && quantity > product.quantity) {
        alert(
            "Insufficient stock!\nAvailable stock: " +
            product.quantity + " units."
        );
        return;
    }

    submitBtn.disabled = true;

    try {
        const formData = new URLSearchParams();

        formData.append("productId", productId);
        formData.append("type", type);
        formData.append("quantity", quantity);
        formData.append(
            "remarks",
            remarks || (type === "IN" ? "Stock added" : "Stock removed")
        );

        // Temporary default administrator ID.
        formData.append("performedBy", "1");

        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData.toString()
        });

        const result = await response.json();

        if (!response.ok || !result.success) {
            throw new Error(result.message || "Stock transaction failed.");
        }

        closeStockModal();

        await loadData();

        alert(
            (type === "IN" ? "Stock added" : "Stock removed") +
            " successfully!"
        );

    } catch (error) {
        console.error("Stock transaction error:", error);
        alert(error.message || "Unable to save stock transaction.");
    } finally {
        submitBtn.disabled = false;
    }
});


// SEARCH AND FILTER

searchInput.addEventListener("input", displayTransactions);
typeFilter.addEventListener("change", displayTransactions);

document.getElementById("resetBtn").addEventListener("click", function () {
    searchInput.value = "";
    typeFilter.value = "all";
    displayTransactions();
});


// INITIAL LOAD

loadData();

