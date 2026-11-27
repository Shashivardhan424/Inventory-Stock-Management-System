
// Backend API URLs
const API_URL = "http://localhost:8082/BACKEND/CategoryController";

const PRODUCT_API =
    "http://localhost:8082/BACKEND/InventoryController?action=list";

// Category data from MySQL
let categories = [];
let products = [];
let toastTimer;

// HTML elements
const tableBody = document.getElementById("category-table-body");
const categoryForm = document.getElementById("category-form");
const modal = document.getElementById("category-modal");
const searchInput = document.getElementById("search-input");
const toast = document.getElementById("toast");


// Load categories and products from backend
async function loadCategories() {
    try {
        const categoryResponse = await fetch(API_URL);

        if (!categoryResponse.ok) {
            throw new Error("Failed to load categories");
        }

        const categoryData = await categoryResponse.json();

        // Convert backend fields to frontend fields
        categories = categoryData.map(function(category) {
            return {
                id: Number(category.category_id),
                name: category.category_name,
                description: category.description || "",
                productCount: 0,
                status: (category.status || "ACTIVE").toUpperCase()
            };
        });

        // Load products to calculate category product counts
        try {
            const productResponse = await fetch(PRODUCT_API);

            if (productResponse.ok) {
                products = await productResponse.json();
            } else {
                products = [];
            }
        } catch (error) {
            products = [];
            console.error("Could not load product counts:", error);
        }

        categories.forEach(function(category) {
            category.productCount = products.filter(function(product) {
                return Number(product.categoryId) === category.id;
            }).length;
        });

        displayCategories();

    } catch (error) {
        showToast("Failed to load categories. Check Tomcat.");
        console.error("Category loading error:", error);
    }
}


// Display categories
function displayCategories(list = categories) {
    tableBody.innerHTML = "";

    if (list.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="5" style="text-align:center;padding:35px;">
                    No categories found.
                </td>
            </tr>
        `;

        updateStatistics();
        updateTableCount(0);
        return;
    }

    list.forEach(function(category) {
        const row = document.createElement("tr");

        row.innerHTML = `
            <td>
                <div class="category-name">
                    <div class="category-icon">▧</div>
                    <span></span>
                </div>
            </td>

            <td class="description-cell"></td>

            <td>
                <span class="product-count">
                    ${category.productCount}
                </span>
            </td>

            <td>
                <span class="status ${category.status.toLowerCase()}">
                    ${category.status === "ACTIVE" ? "Active" : "Inactive"}
                </span>
            </td>

            <td>
                <div class="action-buttons">
                    <button class="action-btn edit-btn"
                            type="button"
                            data-action="edit"
                            data-id="${category.id}">
                        Edit
                    </button>

                    <button class="action-btn status-btn"
                            type="button"
                            data-action="status"
                            data-id="${category.id}">
                        ${category.status === "ACTIVE"
                            ? "Deactivate"
                            : "Activate"}
                    </button>

                    <button class="action-btn delete-btn"
                            type="button"
                            data-action="delete"
                            data-id="${category.id}">
                        Delete
                    </button>
                </div>
            </td>
        `;

        row.querySelector(".category-name span").textContent =
            category.name;

        row.querySelector(".description-cell").textContent =
            category.description || "-";

        tableBody.appendChild(row);
    });

    updateStatistics();
    updateTableCount(list.length);
}


// Update statistics
function updateStatistics() {
    // Count active categories
    document.getElementById("total-categories").textContent =
        categories.length;

    const totalProducts = products.length;

    let emptyCategories = 0;
    let largestCategory = null;

    categories.forEach(function(category) {
        if (category.productCount === 0) {
            emptyCategories++;
        }

        if (
            largestCategory === null ||
            category.productCount > largestCategory.productCount
        ) {
            largestCategory = category;
        }
    });

    document.getElementById("total-products").textContent =
        totalProducts;

    document.getElementById("empty-categories").textContent =
        emptyCategories;

    document.getElementById("largest-category").textContent =
        largestCategory && largestCategory.productCount > 0
            ? largestCategory.name
            : "—";
}


// Update table footer
function updateTableCount(count) {
    document.getElementById("table-count").textContent =
        "Showing " + count +
        (count === 1 ? " category" : " categories");
}


// Search categories
function searchCategories() {
    const searchText = searchInput.value.trim().toLowerCase();

    const filteredCategories = categories.filter(function(category) {
        return category.name.toLowerCase().includes(searchText) ||
               category.description.toLowerCase().includes(searchText) ||
               category.status.toLowerCase().includes(searchText);
    });

    displayCategories(filteredCategories);
}


// Open Add Category modal
function openAddModal() {
    categoryForm.reset();

    document.getElementById("edit-index").value = "";

    document.getElementById("category-status").value = "ACTIVE";

    document.getElementById("modal-title").textContent =
        "Add Category";

    document.getElementById("save-btn").textContent =
        "Save Category";

    modal.classList.add("show");

    document.getElementById("category-name").focus();
}


// Open Edit Category modal
function openEditModal(id) {
    const category = categories.find(function(item) {
        return item.id === id;
    });

    if (!category) {
        showToast("Category not found.");
        return;
    }

    document.getElementById("edit-index").value = category.id;

    document.getElementById("category-name").value =
        category.name;

    document.getElementById("category-description").value =
        category.description;

    document.getElementById("category-status").value =
        category.status;

    document.getElementById("modal-title").textContent =
        "Edit Category";

    document.getElementById("save-btn").textContent =
        "Update Category";

    modal.classList.add("show");
}


// Close modal
function closeModal() {
    modal.classList.remove("show");
    categoryForm.reset();
    document.getElementById("edit-index").value = "";
}


// Add or update category in MySQL
categoryForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const name = document.getElementById("category-name")
        .value.trim();

    const description = document.getElementById(
        "category-description"
    ).value.trim();

    const editId = document.getElementById("edit-index").value;

    if (name === "" || description === "") {
        showToast("Please fill in all required fields.");
        return;
    }

    // Check duplicate names in the currently loaded categories
    const duplicate = categories.some(function(category) {
        return category.name.toLowerCase() === name.toLowerCase() &&
               String(category.id) !== editId;
    });

    if (duplicate) {
        showToast("This category already exists.");
        return;
    }

    const data = new URLSearchParams();

    data.append("action", editId ? "edit" : "add");
    data.append("category_name", name);
    data.append("description", description);

    if (editId) {
        data.append("category_id", editId);
    }

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data.toString()
        });

        const result = await response.json();

        if (!response.ok || !result.success) {
            throw new Error(result.message || "Category operation failed");
        }

        showToast(result.message);

        closeModal();

        await loadCategories();

    } catch (error) {
        showToast(error.message);
        console.error(error);
    }
});


// Handle Edit, Delete, Activate and Deactivate
tableBody.addEventListener("click", function(event) {
    const button = event.target.closest("button[data-action]");

    if (!button) {
        return;
    }

    const id = Number(button.dataset.id);
    const action = button.dataset.action;

    if (action === "edit") {
        openEditModal(id);
    }

    if (action === "delete") {
        deleteCategory(id);
    }

    if (action === "status") {
        changeCategoryStatus(id);
    }
});


// Change category status in MySQL
async function changeCategoryStatus(id) {
    const category = categories.find(function(item) {
        return item.id === id;
    });

    if (!category) {
        showToast("Category not found.");
        return;
    }

    const newStatus =
        category.status === "ACTIVE" ? "INACTIVE" : "ACTIVE";

    if (!confirm("Change status to " + newStatus + "?")) {
        return;
    }

    const data = new URLSearchParams();

    data.append("action", "status");
    data.append("category_id", id);
    data.append("status", newStatus);

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data.toString()
        });

        const result = await response.json();

        if (!response.ok || !result.success) {
            throw new Error(result.message || "Status update failed");
        }

        showToast(result.message);

        await loadCategories();

    } catch (error) {
        showToast(error.message);
        console.error(error);
    }
}


// Delete category from MySQL
async function deleteCategory(id) {
    const category = categories.find(function(item) {
        return item.id === id;
    });

    if (!category) {
        showToast("Category not found.");
        return;
    }

    // Prevent deleting a category that has products
    if (category.productCount > 0) {
        showToast("Cannot delete a category that has products.");
        return;
    }

    const confirmed = confirm(
        'Are you sure you want to delete "' +
        category.name + '"?'
    );

    if (!confirmed) {
        return;
    }

    const data = new URLSearchParams();

    data.append("action", "delete");
    data.append("category_id", id);

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data.toString()
        });

        const result = await response.json();

        if (!response.ok || !result.success) {
            throw new Error(result.message || "Delete failed");
        }

        showToast(result.message);

        await loadCategories();

    } catch (error) {
        showToast(error.message);
        console.error(error);
    }
}


// Reset search
function resetCategories() {
    searchInput.value = "";
    displayCategories();
    showToast("Category list reset.");
}


// Show notification
function showToast(message) {
    toast.textContent = message;
    toast.classList.add("show");

    clearTimeout(toastTimer);

    toastTimer = setTimeout(function() {
        toast.classList.remove("show");
    }, 3000);
}


// Button events
document.getElementById("add-category-btn")
    .addEventListener("click", openAddModal);

document.getElementById("close-modal")
    .addEventListener("click", closeModal);

document.getElementById("cancel-btn")
    .addEventListener("click", closeModal);

document.getElementById("reset-btn")
    .addEventListener("click", resetCategories);

searchInput.addEventListener("input", searchCategories);


// Notification button
document.getElementById("notification-btn")
    .addEventListener("click", function() {
        showToast("You are viewing Categories Management.");
    });


// Close modal by clicking outside
modal.addEventListener("click", function(event) {
    if (event.target === modal) {
        closeModal();
    }
});


// Initial loading from MySQL
loadCategories();

