const API = {
  products: "http://localhost:8081/products",
  inventory: "http://localhost:8082/inventory",
  suppliers: "http://localhost:8083/suppliers",
  orders: "http://localhost:8084/purchase-orders"
};

const state = {
  products: [],
  inventory: [],
  suppliers: [],
  orders: []
};

const byId = (id) => document.getElementById(id);
const wait = (milliseconds) => new Promise((resolve) => window.setTimeout(resolve, milliseconds));

async function request(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: options.body ? { "Content-Type": "application/json", ...options.headers } : options.headers
  });

  const text = await response.text();
  let body = null;
  if (text) {
    try {
      body = JSON.parse(text);
    } catch {
      body = text;
    }
  }

  if (!response.ok) {
    const message = body && typeof body === "object" && body.message ? body.message : body;
    throw new Error(message || `Request failed with status ${response.status}`);
  }
  return body;
}

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

function showToast(message, type = "success") {
  const toast = byId("toast");
  toast.textContent = message;
  toast.className = `toast show ${type === "error" ? "error" : ""}`;
  window.clearTimeout(showToast.timer);
  showToast.timer = window.setTimeout(() => { toast.className = "toast"; }, 3200);
}

function productName(productId) {
  return state.products.find((product) => product.id === productId)?.name || `Product ${productId}`;
}

function supplierName(supplierId) {
  return state.suppliers.find((supplier) => supplier.id === supplierId)?.name || `Supplier ${supplierId}`;
}

function money(value) {
  return `RM ${Number(value || 0).toFixed(2)}`;
}

function formatDate(value) {
  if (!value) return "-";
  return new Date(value).toLocaleString("en-MY", { dateStyle: "medium", timeStyle: "short" });
}

function countLabel(count) {
  return `${count} ${count === 1 ? "record" : "records"}`;
}

async function loadProducts() {
  state.products = await request(API.products);
  byId("product-count").textContent = countLabel(state.products.length);
  byId("products-body").innerHTML = state.products.length ? state.products.map((product) => `
    <tr>
      <td>${product.id}</td>
      <td><strong>${escapeHtml(product.name)}</strong></td>
      <td>${escapeHtml(product.category)}</td>
      <td>${money(product.unitPrice)}</td>
      <td>${product.reorderLevel}</td>
      <td>${escapeHtml(product.unit)}</td>
      <td class="actions-cell">
        <button class="button secondary row-action" data-action="edit-product" data-id="${product.id}">Edit</button>
        <button class="button danger row-action" data-action="delete-product" data-id="${product.id}">Delete</button>
      </td>
    </tr>`).join("") : '<tr><td colspan="7" class="empty">No products found</td></tr>';
  updateProductSelects();
}

async function loadInventory() {
  state.inventory = await request(API.inventory);
  byId("inventory-count").textContent = countLabel(state.inventory.length);
  byId("inventory-body").innerHTML = state.inventory.length ? state.inventory.map((item) => `
    <tr>
      <td>${item.id}</td>
      <td><strong>${escapeHtml(productName(item.productId))}</strong><br><span class="count">ID ${item.productId}</span></td>
      <td>${item.quantity}</td>
      <td>${item.reorderLevel}</td>
      <td><span class="status-badge ${item.lowStock ? "low" : "good"}">${item.lowStock ? "Low stock" : "In stock"}</span></td>
      <td class="actions-cell"><button class="button secondary row-action" data-action="move-stock" data-id="${item.id}">Move Stock</button></td>
    </tr>`).join("") : '<tr><td colspan="6" class="empty">No inventory records found</td></tr>';
}

async function loadSuppliers() {
  state.suppliers = await request(API.suppliers);
  byId("supplier-count").textContent = countLabel(state.suppliers.length);
  byId("suppliers-body").innerHTML = state.suppliers.length ? state.suppliers.map((supplier) => `
    <tr>
      <td>${supplier.id}</td>
      <td><strong>${escapeHtml(supplier.name)}</strong></td>
      <td>${escapeHtml(supplier.contactPerson)}</td>
      <td>${escapeHtml(supplier.email)}</td>
      <td>${escapeHtml(supplier.phone)}</td>
      <td class="product-list">${supplier.productIds?.length ? supplier.productIds.map((id) => escapeHtml(productName(id))).join(", ") : "-"}</td>
      <td class="actions-cell">
        <button class="button secondary row-action" data-action="link-product" data-id="${supplier.id}">Link</button>
        <button class="button secondary row-action" data-action="edit-supplier" data-id="${supplier.id}">Edit</button>
        <button class="button danger row-action" data-action="delete-supplier" data-id="${supplier.id}">Delete</button>
      </td>
    </tr>`).join("") : '<tr><td colspan="7" class="empty">No suppliers found</td></tr>';
  updateSupplierSelect();
}

async function loadOrders() {
  state.orders = await request(API.orders);
  byId("order-count").textContent = countLabel(state.orders.length);
  byId("orders-body").innerHTML = state.orders.length ? state.orders.map((order) => {
    const items = order.items.map((item) => `${escapeHtml(productName(item.productId))} x ${item.quantity}`).join(", ");
    const actions = order.status === "CREATED"
      ? `<button class="button secondary row-action" data-action="order-status" data-id="${order.id}" data-status="ORDERED">Mark Ordered</button>
         <button class="button danger row-action" data-action="order-status" data-id="${order.id}" data-status="CANCELLED">Cancel</button>`
      : order.status === "ORDERED"
        ? `<button class="button primary row-action" data-action="receive-order" data-id="${order.id}">Receive</button>
           <button class="button danger row-action" data-action="order-status" data-id="${order.id}" data-status="CANCELLED">Cancel</button>`
        : "-";
    return `<tr>
      <td>${order.id}</td>
      <td>${escapeHtml(supplierName(order.supplierId))}</td>
      <td>${items}</td>
      <td>${money(order.totalAmount)}</td>
      <td><span class="status-badge ${order.status.toLowerCase()}">${escapeHtml(order.status)}</span></td>
      <td>${formatDate(order.createdAt)}</td>
      <td class="actions-cell">${actions}</td>
    </tr>`;
  }).join("") : '<tr><td colspan="7" class="empty">No purchase orders found</td></tr>';
}

function updateProductSelects() {
  const options = state.products.map((product) => `<option value="${product.id}">${escapeHtml(product.name)}</option>`).join("");
  byId("inventory-product").innerHTML = options || '<option value="">No products available</option>';
  byId("link-product").innerHTML = options || '<option value="">No products available</option>';
  fillOrderProducts();
}

function updateSupplierSelect() {
  byId("order-supplier").innerHTML = state.suppliers.map((supplier) =>
    `<option value="${supplier.id}">${escapeHtml(supplier.name)}</option>`).join("") || '<option value="">No suppliers available</option>';
  fillOrderProducts();
}

function fillOrderProducts() {
  const supplierId = Number(byId("order-supplier")?.value);
  const supplier = state.suppliers.find((entry) => entry.id === supplierId);
  const allowedIds = new Set(supplier?.productIds || []);
  const products = state.products.filter((product) => allowedIds.has(product.id));
  byId("order-product").innerHTML = products.map((product) =>
    `<option value="${product.id}">${escapeHtml(product.name)}</option>`).join("") || '<option value="">No linked products</option>';
}

async function refresh(section) {
  try {
    if (section === "products") await loadProducts();
    if (section === "inventory") await loadInventory();
    if (section === "suppliers") await loadSuppliers();
    if (section === "orders") await loadOrders();
  } catch (error) {
    showToast(error.message, "error");
  }
}

async function refreshAll() {
  try {
    await loadProducts();
    await loadSuppliers();
    await Promise.all([loadInventory(), loadOrders()]);
  } catch (error) {
    showToast(error.message, "error");
  }
  await checkServices();
}

async function checkServices() {
  const checks = await Promise.allSettled(Object.values(API).map((url) => fetch(url)));
  const online = checks.filter((result) => result.status === "fulfilled" && result.value.ok).length;
  const status = byId("service-status");
  status.textContent = `${online} of 4 services online`;
  status.className = `service-status ${online === 4 ? "online" : "offline"}`;
}

function openDialog(id) {
  const dialog = byId(id);
  if (id === "product-dialog" && !byId("product-id").value) byId("product-dialog-title").textContent = "Add Product";
  if (id === "supplier-dialog" && !byId("supplier-id").value) byId("supplier-dialog-title").textContent = "Add Supplier";
  if (id === "order-dialog") fillOrderProducts();
  dialog.showModal();
}

function closeDialog(dialog) {
  dialog.close();
  const form = dialog.querySelector("form");
  form?.reset();
  dialog.querySelectorAll('input[type="hidden"]').forEach((input) => { input.value = ""; });
}

document.querySelectorAll(".tab").forEach((tab) => {
  tab.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach((entry) => entry.classList.toggle("active", entry === tab));
    document.querySelectorAll(".panel").forEach((panel) => panel.classList.toggle("active", panel.id === `${tab.dataset.tab}-panel`));
  });
});

document.addEventListener("click", async (event) => {
  const openButton = event.target.closest("[data-open]");
  if (openButton) openDialog(openButton.dataset.open);

  const closeButton = event.target.closest("[data-close]");
  if (closeButton) closeDialog(closeButton.closest("dialog"));

  const refreshButton = event.target.closest("[data-refresh]");
  if (refreshButton) await refresh(refreshButton.dataset.refresh);

  const action = event.target.closest("[data-action]");
  if (!action) return;

  const id = Number(action.dataset.id);
  try {
    if (action.dataset.action === "edit-product") {
      const product = state.products.find((entry) => entry.id === id);
      byId("product-id").value = product.id;
      byId("product-name").value = product.name;
      byId("product-category").value = product.category;
      byId("product-price").value = product.unitPrice;
      byId("product-reorder").value = product.reorderLevel;
      byId("product-unit").value = product.unit;
      byId("product-dialog-title").textContent = "Edit Product";
      openDialog("product-dialog");
    }

    if (action.dataset.action === "delete-product" && window.confirm("Delete this product?")) {
      await request(`${API.products}/${id}`, { method: "DELETE" });
      showToast("Product deleted");
      await loadProducts();
    }

    if (action.dataset.action === "move-stock") {
      byId("movement-inventory-id").value = id;
      openDialog("movement-dialog");
    }

    if (action.dataset.action === "edit-supplier") {
      const supplier = state.suppliers.find((entry) => entry.id === id);
      byId("supplier-id").value = supplier.id;
      byId("supplier-name").value = supplier.name;
      byId("supplier-contact").value = supplier.contactPerson;
      byId("supplier-email").value = supplier.email;
      byId("supplier-phone").value = supplier.phone;
      byId("supplier-address").value = supplier.address;
      byId("supplier-dialog-title").textContent = "Edit Supplier";
      openDialog("supplier-dialog");
    }

    if (action.dataset.action === "delete-supplier" && window.confirm("Delete this supplier?")) {
      await request(`${API.suppliers}/${id}`, { method: "DELETE" });
      showToast("Supplier deleted");
      await loadSuppliers();
    }

    if (action.dataset.action === "link-product") {
      byId("link-supplier-id").value = id;
      openDialog("link-dialog");
    }

    if (action.dataset.action === "order-status") {
      await request(`${API.orders}/${id}/status`, { method: "PUT", body: JSON.stringify({ status: action.dataset.status }) });
      showToast(`Order marked ${action.dataset.status.toLowerCase()}`);
      await loadOrders();
    }

    if (action.dataset.action === "receive-order") {
      await request(`${API.orders}/${id}/receive`, { method: "POST" });
      showToast("Goods receipt recorded");
      await loadOrders();
      await wait(700);
      await loadInventory();
    }
  } catch (error) {
    showToast(error.message, "error");
  }
});

byId("order-supplier").addEventListener("change", fillOrderProducts);

byId("product-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const id = byId("product-id").value;
  const payload = {
    name: byId("product-name").value,
    category: byId("product-category").value,
    unitPrice: Number(byId("product-price").value),
    reorderLevel: Number(byId("product-reorder").value),
    unit: byId("product-unit").value
  };
  try {
    await request(id ? `${API.products}/${id}` : API.products, { method: id ? "PUT" : "POST", body: JSON.stringify(payload) });
    closeDialog(byId("product-dialog"));
    showToast(id ? "Product updated" : "Product created");
    await loadProducts();
  } catch (error) { showToast(error.message, "error"); }
});

byId("inventory-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    await request(API.inventory, { method: "POST", body: JSON.stringify({
      productId: Number(byId("inventory-product").value),
      quantity: Number(byId("inventory-quantity").value)
    }) });
    closeDialog(byId("inventory-dialog"));
    showToast("Inventory record created");
    await loadInventory();
  } catch (error) { showToast(error.message, "error"); }
});

byId("movement-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const id = byId("movement-inventory-id").value;
  try {
    await request(`${API.inventory}/${id}/movements`, { method: "POST", body: JSON.stringify({
      type: byId("movement-type").value,
      quantity: Number(byId("movement-quantity").value),
      reason: byId("movement-reason").value
    }) });
    closeDialog(byId("movement-dialog"));
    showToast("Stock movement recorded");
    await loadInventory();
    await wait(700);
    await loadOrders();
  } catch (error) { showToast(error.message, "error"); }
});

byId("supplier-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const id = byId("supplier-id").value;
  const payload = {
    name: byId("supplier-name").value,
    contactPerson: byId("supplier-contact").value,
    email: byId("supplier-email").value,
    phone: byId("supplier-phone").value,
    address: byId("supplier-address").value
  };
  try {
    await request(id ? `${API.suppliers}/${id}` : API.suppliers, { method: id ? "PUT" : "POST", body: JSON.stringify(payload) });
    closeDialog(byId("supplier-dialog"));
    showToast(id ? "Supplier updated" : "Supplier created");
    await loadSuppliers();
  } catch (error) { showToast(error.message, "error"); }
});

byId("link-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const supplierId = byId("link-supplier-id").value;
  try {
    await request(`${API.suppliers}/${supplierId}/products`, { method: "POST", body: JSON.stringify({ productId: Number(byId("link-product").value) }) });
    closeDialog(byId("link-dialog"));
    showToast("Product linked to supplier");
    await loadSuppliers();
  } catch (error) { showToast(error.message, "error"); }
});

byId("order-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    await request(API.orders, { method: "POST", body: JSON.stringify({
      supplierId: Number(byId("order-supplier").value),
      items: [{ productId: Number(byId("order-product").value), quantity: Number(byId("order-quantity").value) }]
    }) });
    closeDialog(byId("order-dialog"));
    showToast("Purchase order created");
    await loadOrders();
  } catch (error) { showToast(error.message, "error"); }
});

refreshAll();
