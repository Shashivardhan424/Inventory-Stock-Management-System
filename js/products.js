
// INITIAL SAMPLE PRODUCTS

// PRODUCTS FETCHED FROM MYSQL

let products = [];

const API_URL =
    "http://localhost:8082/BACKEND/InventoryController";

async function loadProducts() {
    try {
        const response = await fetch(API_URL + "?action=list");

        if (!response.ok) {
            throw new Error("Failed to fetch products");
        }

        products = await response.json();

        displayProducts();

    } catch (error) {
        console.error("Error loading products:", error);
        alert("Unable to load products from the database.");
    }
}


// GET HTML ELEMENTS

const tableBody = document.getElementById("product-table-body");

const searchInput = document.getElementById("search-input");

const categoryFilter = document.getElementById("category-filter");

const productModal = document.getElementById("product-modal");

const productForm = document.getElementById("product-form");

const emptyState = document.getElementById("empty-state");


// DISPLAY PRODUCTS

// DISPLAY PRODUCTS

function displayProducts() {


tableBody.innerHTML = "";

const searchText = searchInput.value.toLowerCase().trim();
const selectedCategory = categoryFilter.value;

const filteredProducts = products.filter(function (product) {

    const productName = String(product.name || "");
    const productId = String(product.id || "");
    const categoryName =
    categoryMap[Number(product.categoryId)] || "Unknown Category";

const supplierName =
    supplierMap[Number(product.supplierId)] || "Unknown Supplier";

    const matchesSearch =
        productName.toLowerCase().includes(searchText) ||
        productId.includes(searchText) ||
        categoryName.toLowerCase().includes(searchText) ||
        supplierName.toLowerCase().includes(searchText);

    const matchesCategory =
        selectedCategory === "" ||
        categoryName === selectedCategory;

    return matchesSearch && matchesCategory;

});

filteredProducts.forEach(function (product) {

    const productName = String(product.name || "");
    const categoryName =
    categoryMap[Number(product.categoryId)] || "Unknown Category";

const supplierName =
    supplierMap[Number(product.supplierId)] || "Unknown Supplier";

    const row = document.createElement("tr");

    const avatarColors = {
        Electronics: ["#e9efff", "#4f7cff"],
        Accessories: ["#f0eaff", "#8959e8"],
        Furniture: ["#fff0df", "#ed9840"],
        Stationery: ["#e1f8ed", "#23ad79"],
        Other: ["#f0f2f7", "#667085"]
    };

    const colors = avatarColors[categoryName] ||
        avatarColors.Other;

    row.innerHTML = `
        <td>
            <div class="product-info">
                <div class="product-avatar"
                    style="background:${colors[0]};color:${colors[1]}">
                    ${escapeHTML(productName.charAt(0).toUpperCase())}
                </div>

                <div>
                    <div class="product-name">
                        ${escapeHTML(productName)}
                    </div>

                    <div class="product-id">
                        Inventory item
                    </div>
                </div>
            </div>
        </td>

        <td>#${product.id}</td>

        <td>
            <span class="category-badge">
                ${escapeHTML(categoryName)}
            </span>
        </td>

        <td>₹${Number(product.price || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        })}</td>

        <td>
            <span class="quantity-badge">
                ${Number(product.quantity || 0)}
            </span>
        </td>

        <td>${escapeHTML(supplierName)}</td>

        <td>
            <div class="action-buttons">

                <button class="action-btn edit-btn"
                    data-action="edit"
                    data-id="${product.id}"
                    title="Edit product">
                    ✎
                </button>

                <button class="action-btn delete-btn"
                    data-action="delete"
                    data-id="${product.id}"
                    title="Delete product">
                    🗑
                </button>

            </div>
        </td>
    `;

    tableBody.appendChild(row);

});

emptyState.style.display =
    filteredProducts.length === 0 ? "block" : "none";

document.querySelector(".table-wrapper").style.minHeight =
    filteredProducts.length === 0 ? "200px" : "auto";

document.getElementById("product-count").textContent =
    `Showing ${filteredProducts.length} of ${products.length} products`;

updateStatistics();


}




// LOAD CATEGORIES AND SUPPLIERS FROM MYSQL

const categorySelect = document.getElementById("product-category");
const supplierSelect = document.getElementById("product-supplier");

const DROPDOWN_API =
    "http://localhost:8082/BACKEND/DropdownController";

async function loadCategories() {

    try {

        const response = await fetch(
            DROPDOWN_API + "?type=categories"
        );

        if (!response.ok) {
            throw new Error("Failed to load categories");
        }

        const categories = await response.json();

           categoryMap = {};

             categories.forEach(function(category) {
                 categoryMap[Number(category.id)] = category.name;
             });

        categorySelect.innerHTML =
            '<option value="">Select category</option>';

        categories.forEach(function (category) {

            const option = document.createElement("option");

            option.value = category.id;
            option.textContent = category.name;

            categorySelect.appendChild(option);

        });

    } catch (error) {

        console.error("Category loading error:", error);

    }
}

async function loadSuppliers() {

    try {

        const response = await fetch(
            DROPDOWN_API + "?type=suppliers"
        );

        if (!response.ok) {
            throw new Error("Failed to load suppliers");
        }

        const suppliers = await response.json();
                         supplierMap = {};

                        suppliers.forEach(function(supplier) {
                            supplierMap[Number(supplier.id)] =
                                supplier.name + " - " + supplier.company;
                        });

        supplierSelect.innerHTML =
            '<option value="">Select supplier</option>';

        suppliers.forEach(function (supplier) {

            const option = document.createElement("option");

            option.value = supplier.id;
            option.textContent =
                supplier.name + " - " + supplier.company;

            supplierSelect.appendChild(option);

        });

    } catch (error) {

        console.error("Supplier loading error:", error);

    }
}

async function loadDropdowns() {

    await Promise.all([
        loadCategories(),
        loadSuppliers()
    ]);

}

// PREVENT HTML INJECTION IN TEXT FIELDS

function escapeHTML(value) {

    return String(value).replace(/[&<>"']/g, function (character) {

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


// UPDATE STATISTICS

function updateStatistics() {

    const totalUnits = products.reduce(function (sum, product) {
        return sum + product.quantity;
    }, 0);

    const inventoryValue = products.reduce(function (sum, product) {
        return sum + product.price * product.quantity;
    }, 0);

    const categories = new Set(
        products.map(function (product) {
            return product.category;
        })
    );

    document.getElementById("total-products").textContent =
        products.length;

    document.getElementById("total-units").textContent =
        totalUnits.toLocaleString("en-IN");

    document.getElementById("inventory-value").textContent =
        "₹" + inventoryValue.toLocaleString("en-IN",
            { maximumFractionDigits: 2 });

    document.getElementById("total-categories").textContent =
        categories.size;

}


// OPEN ADD PRODUCT FORM

document.getElementById("add-product-btn").addEventListener(
    "click", function () {

        productForm.reset();

        document.getElementById("edit-index").value = "";

        document.getElementById("modal-title").textContent =
            "Add New Product";

        productModal.classList.add("show");

    }
);


// CLOSE FORM

function closeModal() {
    productModal.classList.remove("show");
}

document.getElementById("close-modal").addEventListener(
    "click", closeModal
);

document.getElementById("cancel-btn").addEventListener(
    "click", closeModal
);

productModal.addEventListener("click", function (event) {

    if (event.target === productModal) {
        closeModal();
    }

});


// ADD OR UPDATE PRODUCT

productForm.addEventListener("submit", async function (event) {
event.preventDefault();

const editId = document.getElementById("edit-index").value;

const name = document.getElementById("product-name").value.trim();
const price = Number(document.getElementById("product-price").value);
const quantity = Number(document.getElementById("product-quantity").value);

const categoryId = Number(
    document.getElementById("product-category").value
);

const supplierId = Number(
    document.getElementById("product-supplier").value
);

if (
    !name ||
    !categoryId ||
    !supplierId ||
    !Number.isFinite(price) ||
    price <= 0 ||
    !Number.isInteger(quantity) ||
    quantity < 0
) {
    alert("Please enter valid product details.");
    return;
}

if (
    !Number.isInteger(categoryId) ||
    categoryId <= 0 ||
    !Number.isInteger(supplierId) ||
    supplierId <= 0
) {
    alert("Please select valid category and supplier IDs.");
    return;
}

const formData = new URLSearchParams();

if (editId !== "") {
    formData.append("action", "edit");
    formData.append("product_id", editId);
} else {
    formData.append("action", "add");
}

formData.append("product_name", name);
formData.append("category_id", categoryId);
formData.append("supplier_id", supplierId);
formData.append("description", "");
formData.append("price", price);
formData.append("quantity", quantity);
formData.append("status", "ACTIVE");

try {
    const response = await fetch(API_URL, {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: formData.toString()
    });

    const result = await response.json();

    if (!response.ok || !result.success) {
        throw new Error(
            result.message || "Unable to save product."
        );
    }

    if (editId !== "") {
        alert("Product updated successfully!");
    } else {
        alert("Product added successfully!");
    }

    closeModal();

    await loadProducts();

} catch (error) {
    console.error("Error saving product:", error);
    alert("Failed to save product: " + error.message);
}


});



// EDIT OR DELETE PRODUCT

tableBody.addEventListener("click", async function (event) {


const button = event.target.closest("button[data-action]");

if (!button) {
    return;
}

const productId = Number(button.dataset.id);
const action = button.dataset.action;

if (action === "edit") {

    const product = products.find(function (item) {
        return Number(item.id) === productId;
    });

    if (!product) {
        alert("Product not found.");
        return;
    }

    document.getElementById("edit-index").value = product.id;

    document.getElementById("product-name").value =
        product.name;

    document.getElementById("product-category").value =
        product.categoryId;

    document.getElementById("product-price").value =
        product.price;

    document.getElementById("product-quantity").value =
        product.quantity;

    document.getElementById("product-supplier").value =
        product.supplierId;

    document.getElementById("modal-title").textContent =
        "Edit Product";

    productModal.classList.add("show");

} else if (action === "delete") {


const product = products.find(function (item) {
    return Number(item.id) === productId;
});

if (!product) {
    alert("Product not found.");
    return;
}

const confirmed = confirm(
    `Are you sure you want to delete "${product.name}"?`
);

if (!confirmed) {
    return;
}

try {
    const formData = new URLSearchParams();

    formData.append("action", "delete");
    formData.append("product_id", productId);

    const response = await fetch(API_URL, {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: formData.toString()
    });

    const result = await response.json();

    if (!response.ok || !result.success) {
        throw new Error(
            result.message || "Unable to delete product."
        );
    }

    alert("Product deleted successfully!");

    await loadProducts();

} catch (error) {
    console.error("Error deleting product:", error);
    alert("Failed to delete product: " + error.message);
}


}



});



// SEARCH PRODUCTS

searchInput.addEventListener("input", displayProducts);


// FILTER BY CATEGORY

categoryFilter.addEventListener("change", displayProducts);


// RESET SEARCH AND FILTER

document.getElementById("reset-btn").addEventListener(
    "click", function () {

        searchInput.value = "";

        categoryFilter.value = "";

        displayProducts();

    }
);


// NOTIFICATION BUTTON

document.getElementById("notification-btn").addEventListener(
    "click", function () {

        alert("You are all caught up! No new notifications.");

    }
);


// INITIAL DISPLAY
// LOAD PRODUCTS FROM MYSQL

loadDropdowns();
loadProducts();

