
const API = "http://localhost:8082/BACKEND/SupplierController";

let suppliers = [];
let toastTimer;

// HTML elements
const tableBody = document.getElementById("supplier-table-body");
const supplierForm = document.getElementById("supplier-form");
const modal = document.getElementById("supplier-modal");
const searchInput = document.getElementById("search-input");
const toast = document.getElementById("toast");

// Load suppliers from MySQL
async function loadSuppliers() {
    try {
        const response = await fetch(API);

        if (!response.ok) {
            throw new Error("Failed to load suppliers");
        }

        const data = await response.json();

        if (!Array.isArray(data)) {
            throw new Error("Invalid supplier data");
        }

        // Convert backend field names to frontend field names
        suppliers = data.map(function (supplier) {
            return {
                id: Number(supplier.supplier_id),
                name: supplier.supplier_name || "",
                company: supplier.company_name || "",
                email: supplier.email || "",
                phone: supplier.phone || "",
                address: supplier.address || "",
                products: 0,
                status: (supplier.status || "ACTIVE").toUpperCase()
            };
        });

        // Calculate product counts from the products table
        await loadProductCounts();

        searchSuppliers();

    } catch (error) {
        console.error(error);
        showToast("Unable to load suppliers. Check the backend.");
    }
}

// Load product counts from InventoryController
async function loadProductCounts() {
    try {
        const response = await fetch(
            "http://localhost:8082/BACKEND/InventoryController?action=list"
        );

        if (!response.ok) {
            return;
        }

        const products = await response.json();

        suppliers.forEach(function (supplier) {
            supplier.products = products.filter(function (product) {
                return Number(product.supplierId) === supplier.id;
            }).length;
        });

    } catch (error) {
        console.error("Unable to load product counts:", error);
    }
}

// Display suppliers
function displaySuppliers(list = suppliers) {
    tableBody.innerHTML = "";

    if (list.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" style="text-align:center;padding:35px;">
                    No suppliers found.
                </td>
            </tr>
        `;

        updateStatistics();
        updateTableCount(0);
        return;
    }

    list.forEach(function (supplier) {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>
                <div class="supplier-info">
                    <div class="supplier-avatar"></div>
                    <span class="supplier-name"></span>
                </div>
            </td>

            <td class="company-cell"></td>
            <td class="supplier-email"></td>
            <td class="phone-cell"></td>

            <td>
                <span class="product-count">${supplier.products}</span>
            </td>

            <td>
                <span class="status ${supplier.status.toLowerCase()}">
                    ${supplier.status}
                </span>
            </td>

            <td>
                <div class="action-buttons">
                    <button class="action-btn edit-btn"
                            type="button" data-action="edit"
                            data-id="${supplier.id}">Edit</button>

                    <button class="action-btn delete-btn"
                            type="button" data-action="delete"
                            data-id="${supplier.id}">Delete</button>
                </div>
            </td>
        `;

        row.querySelector(".supplier-avatar").textContent =
            supplier.name.charAt(0).toUpperCase();

        row.querySelector(".supplier-name").textContent = supplier.name;
        row.querySelector(".company-cell").textContent = supplier.company;
        row.querySelector(".supplier-email").textContent = supplier.email;
        row.querySelector(".phone-cell").textContent = supplier.phone;

        tableBody.appendChild(row);
    });

    updateStatistics();
    updateTableCount(list.length);
}

// Update statistics
function updateStatistics() {
    document.getElementById("total-suppliers").textContent =
        suppliers.length;

    const activeCount = suppliers.filter(function (supplier) {
        return supplier.status === "ACTIVE";
    }).length;

    const inactiveCount = suppliers.filter(function (supplier) {
        return supplier.status === "INACTIVE";
    }).length;

    const totalProducts = suppliers.reduce(function (total, supplier) {
        return total + supplier.products;
    }, 0);

    document.getElementById("active-suppliers").textContent = activeCount;
    document.getElementById("inactive-suppliers").textContent = inactiveCount;
    document.getElementById("total-products").textContent = totalProducts;
}

// Table count
function updateTableCount(count) {
    document.getElementById("table-count").textContent =
        "Showing " + count + (count === 1 ? " supplier" : " suppliers");
}

// Search
function searchSuppliers() {
    const searchText = searchInput.value.trim().toLowerCase();

    const filteredSuppliers = suppliers.filter(function (supplier) {
        return supplier.name.toLowerCase().includes(searchText) ||
               supplier.company.toLowerCase().includes(searchText) ||
               supplier.email.toLowerCase().includes(searchText) ||
               supplier.phone.includes(searchText) ||
               supplier.status.toLowerCase().includes(searchText) ||
               supplier.address.toLowerCase().includes(searchText);
    });

    displaySuppliers(filteredSuppliers);
}

// Open Add modal
function openAddModal() {
    supplierForm.reset();

    document.getElementById("edit-index").value = "-1";
    document.getElementById("supplier-status").value = "ACTIVE";
    document.getElementById("modal-title").textContent = "Add Supplier";
    document.getElementById("save-btn").textContent = "Save Supplier";

    modal.classList.add("show");
    document.getElementById("supplier-name").focus();
}

// Open Edit modal
function openEditModal(id) {
    const supplier = suppliers.find(function (item) {
        return item.id === id;
    });

    if (!supplier) {
        showToast("Supplier not found.");
        return;
    }

    document.getElementById("edit-index").value = supplier.id;
    document.getElementById("supplier-name").value = supplier.name;
    document.getElementById("company-name").value = supplier.company;
    document.getElementById("supplier-email").value = supplier.email;
    document.getElementById("supplier-phone").value = supplier.phone;
    document.getElementById("supplier-address").value = supplier.address;
    document.getElementById("supplier-status").value = supplier.status;

    document.getElementById("modal-title").textContent = "Edit Supplier";
    document.getElementById("save-btn").textContent = "Update Supplier";

    modal.classList.add("show");
}

// Close modal
function closeModal() {
    modal.classList.remove("show");
    supplierForm.reset();
}

// Add or edit supplier
supplierForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const name = document.getElementById("supplier-name").value.trim();
    const company = document.getElementById("company-name").value.trim();
    const email = document.getElementById("supplier-email").value.trim();
    const phone = document.getElementById("supplier-phone").value.trim();
    const address = document.getElementById("supplier-address").value.trim();
    const status = document.getElementById("supplier-status").value.toUpperCase();
    const id = document.getElementById("edit-index").value;

    if (!name || !company || !email || !phone || !address) {
        showToast("Please fill in all required fields.");
        return;
    }

    if (!/^[0-9]{10}$/.test(phone)) {
        showToast("Enter a valid 10-digit phone number.");
        return;
    }

    const duplicateEmail = suppliers.some(function (supplier) {
        return supplier.email.toLowerCase() === email.toLowerCase() &&
               supplier.id !== Number(id);
    });

    if (duplicateEmail) {
        showToast("This email address already exists.");
        return;
    }

    const formData = new URLSearchParams();

    formData.append("action", id === "-1" ? "add" : "edit");
    formData.append("supplier_name", name);
    formData.append("company_name", company);
    formData.append("email", email);
    formData.append("phone", phone);
    formData.append("address", address);
    formData.append("status", status);

    if (id !== "-1") {
        formData.append("supplier_id", id);
    }

    try {
        const response = await fetch(API, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData.toString()
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to save supplier");
        }

        closeModal();
        await loadSuppliers();

        showToast(result.message || "Supplier saved successfully.");

    } catch (error) {
        console.error(error);
        showToast(error.message || "Unable to save supplier.");
    }
});

// Edit and Delete buttons
tableBody.addEventListener("click", function (event) {
    const button = event.target.closest("button[data-action]");

    if (!button) {
        return;
    }

    const id = Number(button.dataset.id);

    if (button.dataset.action === "edit") {
        openEditModal(id);
    }

    if (button.dataset.action === "delete") {
        deleteSupplier(id);
    }
});

// Delete supplier
async function deleteSupplier(id) {
    const supplier = suppliers.find(function (item) {
        return item.id === id;
    });

    if (!supplier) {
        showToast("Supplier not found.");
        return;
    }

    if (supplier.products > 0) {
        showToast("Cannot delete: products are associated with this supplier.");
        return;
    }

    if (!confirm('Are you sure you want to delete "' + supplier.name + '"?')) {
        return;
    }

    const formData = new URLSearchParams();
    formData.append("action", "delete");
    formData.append("supplier_id", id);

    try {
        const response = await fetch(API, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData.toString()
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to delete supplier");
        }

        await loadSuppliers();
        showToast(result.message || "Supplier deleted successfully.");

    } catch (error) {
        console.error(error);
        showToast(error.message || "Unable to delete supplier.");
    }
}

// Change supplier status
async function updateSupplierStatus(id, status) {
    const formData = new URLSearchParams();
    formData.append("action", "status");
    formData.append("supplier_id", id);
    formData.append("status", status.toUpperCase());

    try {
        const response = await fetch(API, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData.toString()
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to update status");
        }

        await loadSuppliers();
        showToast("Supplier status updated.");

    } catch (error) {
        console.error(error);
        showToast(error.message || "Unable to update status.");
    }
}

// Reset search
function resetSuppliers() {
    searchInput.value = "";
    displaySuppliers();
    showToast("Supplier list reset.");
}

// Toast notification
function showToast(message) {
    toast.textContent = message;
    toast.classList.add("show");

    clearTimeout(toastTimer);

    toastTimer = setTimeout(function () {
        toast.classList.remove("show");
    }, 3000);
}

// Button events
document.getElementById("add-supplier-btn")
    .addEventListener("click", openAddModal);

document.getElementById("close-modal")
    .addEventListener("click", closeModal);

document.getElementById("cancel-btn")
    .addEventListener("click", closeModal);

document.getElementById("reset-btn")
    .addEventListener("click", resetSuppliers);

searchInput.addEventListener("input", searchSuppliers);

document.getElementById("notification-btn")
    .addEventListener("click", function () {
        showToast("You are viewing Suppliers Management.");
    });

// Close modal when clicking outside
modal.addEventListener("click", function (event) {
    if (event.target === modal) {
        closeModal();
    }
});

// Initial load
loadSuppliers();

