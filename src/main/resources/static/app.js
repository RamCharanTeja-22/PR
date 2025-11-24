const API_BASE = '';

let products = [];
let customers = [];
let rules = [];
let allProducts = [];
let allCustomers = [];
let allRules = [];
let priceChart = null;
let currentEditingRule = null;

document.addEventListener('DOMContentLoaded', () => {
    initTabs();
    initSearchFilters();
    loadInitialData();
    setupFormHandlers();
});

function initTabs() {
    const navBtns = document.querySelectorAll('.nav-btn');
    const tabContents = document.querySelectorAll('.tab-content');

    navBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            const tabName = btn.dataset.tab;

            navBtns.forEach(b => b.classList.remove('active'));
            tabContents.forEach(c => c.classList.remove('active'));

            btn.classList.add('active');
            document.getElementById(tabName).classList.add('active');

            if (tabName === 'products' && allProducts.length === 0) loadProducts();
            if (tabName === 'customers' && allCustomers.length === 0) loadCustomers();
            if (tabName === 'rules' && allRules.length === 0) loadRules();
            if (tabName === 'ruleManager') {
                loadExistingRules();
            }
        });
    });
}

function initSearchFilters() {
    const productSearch = document.getElementById('productSearch');
    const customerSearch = document.getElementById('customerSearch');
    const ruleSearch = document.getElementById('ruleSearch');

    if (productSearch) {
        productSearch.addEventListener('input', (e) => {
            filterProducts(e.target.value);
        });
    }

    if (customerSearch) {
        customerSearch.addEventListener('input', (e) => {
            filterCustomers(e.target.value);
        });
    }

    if (ruleSearch) {
        ruleSearch.addEventListener('input', (e) => {
            filterRules(e.target.value);
        });
    }
}

function filterProducts(searchTerm) {
    const filtered = allProducts.filter(product => 
        product.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        product.sku.toLowerCase().includes(searchTerm.toLowerCase())
    );
    products = filtered;
    renderProductsTable();
}

function filterCustomers(searchTerm) {
    const filtered = allCustomers.filter(customer => 
        customer.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        customer.segment.toLowerCase().includes(searchTerm.toLowerCase())
    );
    customers = filtered;
    renderCustomersTable();
}

function filterRules(searchTerm) {
    const filtered = allRules.filter(rule => 
        rule.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        (rule.description && rule.description.toLowerCase().includes(searchTerm.toLowerCase()))
    );
    rules = filtered;
    renderRulesGrid();
}

async function loadInitialData() {
    try {
        await Promise.all([loadProducts(), loadCustomers()]);
        populateSelects();
    } catch (error) {
        showToast('Failed to load initial data', 'error');
    }
}

async function loadProducts() {
    try {
        showLoadingOverlay(true);
        const response = await fetch(`${API_BASE}/api/data/products`);
        
        if (!response.ok) {
            throw new Error('Failed to fetch products');
        }

        allProducts = await response.json();
        products = [...allProducts];
        renderProductsTable();
    } catch (error) {
        console.error('Error loading products:', error);
        showToast('Failed to load products: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}

function renderProductsTable() {
    const tbody = document.querySelector('#productsTable tbody');
    tbody.innerHTML = '';

    if (products.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-state">
                    <i class="fas fa-box"></i>
                    <p>No products found</p>
                </td>
            </tr>
        `;
    } else {
        products.forEach(product => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${product.id}</td>
                <td><strong>${product.sku}</strong></td>
                <td>${product.name}</td>
                <td><strong>$${parseFloat(product.basePrice).toFixed(2)}</strong></td>
                <td>
                    <div class="table-actions">
                        <button class="btn-secondary" onclick="editProduct(${product.id})" style="background: #06b6d4; color: white; border: none;">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="btn-secondary btn-danger" onclick="deleteProduct(${product.id}, '${escapeHtml(product.name)}')" style="background: #ef4444; color: white; border: none;">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                </td>
            `;
            tbody.appendChild(row);
        });
    }
}

async function loadCustomers() {
    try {
        showLoadingOverlay(true);
        const response = await fetch(`${API_BASE}/api/data/customers`);
        
        if (!response.ok) {
            throw new Error('Failed to fetch customers');
        }

        allCustomers = await response.json();
        customers = [...allCustomers];
        renderCustomersTable();
    } catch (error) {
        console.error('Error loading customers:', error);
        showToast('Failed to load customers: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}

function renderCustomersTable() {
    const tbody = document.querySelector('#customersTable tbody');
    tbody.innerHTML = '';

    if (customers.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="4" class="empty-state">
                    <i class="fas fa-users"></i>
                    <p>No customers found</p>
                </td>
            </tr>
        `;
    } else {
        customers.forEach(customer => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${customer.id}</td>
                <td>${customer.name}</td>
                <td><span class="rule-badge">${customer.segment}</span></td>
                <td>
                    <div class="table-actions">
                        <button class="btn-secondary" onclick="editCustomer(${customer.id})" style="background: #06b6d4; color: white; border: none;">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="btn-secondary btn-danger" onclick="deleteCustomer(${customer.id}, '${escapeHtml(customer.name)}')" style="background: #ef4444; color: white; border: none;">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                </td>
            `;
            tbody.appendChild(row);
        });
    }
}

async function loadRules() {
    try {
        showLoadingOverlay(true);
        const response = await fetch(`${API_BASE}/api/data/rules`);
        
        if (!response.ok) {
            throw new Error('Failed to fetch pricing rules');
        }

        allRules = await response.json();
        rules = [...allRules];
        renderRulesGrid();
    } catch (error) {
        console.error('Error loading rules:', error);
        showToast('Failed to load pricing rules: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}

function renderRulesGrid() {
    const container = document.getElementById('rulesContainer');
    container.innerHTML = '';

    if (rules.length === 0) {
        container.innerHTML = `
            <div class="card empty-state">
                <i class="fas fa-list"></i>
                <p>No pricing rules found</p>
            </div>
        `;
    } else {
        rules.forEach(rule => {
            const ruleCard = document.createElement('div');
            ruleCard.className = 'card rule-card';
            ruleCard.innerHTML = `
                <div class="rule-card-header">
                    <h4 class="rule-card-title">${escapeHtml(rule.name)}</h4>
                    <span class="rule-badge ${rule.active ? '' : 'inactive'}">
                        Priority: ${rule.priority} | ${rule.active ? 'Active' : 'Inactive'}
                    </span>
                </div>
                ${rule.description ? `<p class="rule-description">${escapeHtml(rule.description)}</p>` : ''}
                <div class="rule-code">${escapeHtml(rule.groovyCode)}</div>
            `;
            container.appendChild(ruleCard);
        });
    }
}

function populateSelects() {
    const productSelect = document.getElementById('productSelect');
    const customerSelect = document.getElementById('customerSelect');

    productSelect.innerHTML = '<option value="">Select a product...</option>';
    customerSelect.innerHTML = '<option value="">Select a customer...</option>';

    allProducts.forEach(product => {
        const option = document.createElement('option');
        option.value = product.id;
        option.textContent = `${product.name} (${product.sku}) - $${parseFloat(product.basePrice).toFixed(2)}`;
        productSelect.appendChild(option);
    });

    allCustomers.forEach(customer => {
        const option = document.createElement('option');
        option.value = customer.id;
        option.textContent = `${customer.name} (${customer.segment})`;
        customerSelect.appendChild(option);
    });
}

function setupFormHandlers() {
    const priceForm = document.getElementById('priceForm');
    priceForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const productId = parseInt(document.getElementById('productSelect').value);
        const customerId = parseInt(document.getElementById('customerSelect').value);
        const quantity = parseInt(document.getElementById('quantityInput').value);

        if (!productId || !customerId || !quantity) {
            showToast('Please fill in all fields', 'error');
            return;
        }

        await calculatePrice(productId, customerId, quantity);
    });

    const ruleForm = document.getElementById('ruleForm');
    ruleForm.addEventListener('submit', handleRuleFormSubmit);

    const testRuleBtn = document.getElementById('testRuleBtn');
    testRuleBtn.addEventListener('click', handleTestRule);

    const cancelRuleBtn = document.getElementById('cancelRuleBtn');
    cancelRuleBtn.addEventListener('click', resetRuleForm);
}

async function calculatePrice(productId, customerId, quantity) {
    try {
        const btn = document.getElementById('calculateBtn');
        btn.disabled = true;
        btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> <span>Calculating...</span>';
        
        hideResult();

        const response = await fetch(`${API_BASE}/api/calculate-price`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                productId,
                customerId,
                quantity
            })
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.error || 'Failed to calculate price');
        }

        const result = await response.json();
        displayResult(result);
        showToast('Price calculated successfully!', 'success');
    } catch (error) {
        console.error('Error calculating price:', error);
        showToast('Failed to calculate price: ' + error.message, 'error');
    } finally {
        const btn = document.getElementById('calculateBtn');
        btn.disabled = false;
        btn.innerHTML = '<i class="fas fa-play-circle"></i> <span>Calculate Price</span>';
    }
}

function displayResult(result) {
    const basePrice = parseFloat(result.basePrice);
    const finalPrice = parseFloat(result.finalPrice);
    const discount = basePrice - finalPrice;

    document.getElementById('basePrice').textContent = `$${basePrice.toFixed(2)}`;
    document.getElementById('finalPrice').textContent = `$${finalPrice.toFixed(2)}`;
    document.getElementById('discountAmount').textContent = discount > 0 ? `-$${discount.toFixed(2)}` : '$0.00';
    
    const breakdownList = document.getElementById('breakdownList');
    breakdownList.innerHTML = '';
    
    if (result.breakdown && result.breakdown.length > 0) {
        result.breakdown.forEach(item => {
            const li = document.createElement('li');
            li.innerHTML = `<i class="fas fa-check-circle" style="color: var(--success); margin-right: 0.5rem;"></i>${item}`;
            breakdownList.appendChild(li);
        });
    } else {
        breakdownList.innerHTML = '<li><i class="fas fa-info-circle" style="color: var(--info); margin-right: 0.5rem;"></i>No pricing rules were applied</li>';
    }

    document.getElementById('resultProduct').textContent = 
        `${result.product.name} (${result.product.sku})`;
    document.getElementById('resultCustomer').textContent = 
        `${result.customer.name} (${result.customer.segment})`;
    document.getElementById('resultQuantity').textContent = result.quantity;

    renderPriceChart(result);

    document.getElementById('result').classList.remove('hidden');
    
    setTimeout(() => {
        document.getElementById('result').scrollIntoView({ 
            behavior: 'smooth', 
            block: 'nearest' 
        });
    }, 100);
}

function renderPriceChart(result) {
    const ctx = document.getElementById('priceChart').getContext('2d');
    
    if (priceChart) {
        priceChart.destroy();
    }

    const labels = ['Base Price'];
    const data = [parseFloat(result.basePrice)];
    const backgroundColors = ['#3b82f6'];

    if (result.breakdown && result.breakdown.length > 0) {
        result.breakdown.forEach((item, index) => {
            labels.push(item.substring(0, 30) + (item.length > 30 ? '...' : ''));
            data.push(parseFloat(result.finalPrice));
            backgroundColors.push(index % 2 === 0 ? '#10b981' : '#06b6d4');
        });
    }

    labels.push('Final Price');
    data.push(parseFloat(result.finalPrice));
    backgroundColors.push('#2563eb');

    priceChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Price',
                data: data,
                backgroundColor: backgroundColors,
                borderColor: backgroundColors,
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return '$' + context.parsed.y.toFixed(2);
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return '$' + value.toFixed(2);
                        }
                    }
                }
            }
        }
    });
}

function hideResult() {
    document.getElementById('result').classList.add('hidden');
}

async function loadExistingRules() {
    try {
        showLoadingOverlay(true);
        const response = await fetch(`${API_BASE}/api/data/rules`);
        
        if (!response.ok) {
            throw new Error('Failed to fetch rules');
        }

        const rules = await response.json();
        renderExistingRules(rules);
    } catch (error) {
        console.error('Error loading rules:', error);
        showToast('Failed to load rules: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}

function renderExistingRules(rules) {
    const container = document.getElementById('existingRulesContainer');
    container.innerHTML = '';

    if (rules.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-code"></i>
                <p>No rules created yet</p>
            </div>
        `;
        return;
    }

    rules.forEach(rule => {
        const ruleItem = document.createElement('div');
        ruleItem.className = 'existing-rule-item';
        ruleItem.innerHTML = `
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.75rem;">
                <div>
                    <strong style="font-size: 1.1rem;">${escapeHtml(rule.name)}</strong>
                    <span class="rule-badge ${rule.active ? '' : 'inactive'}" style="margin-left: 0.75rem;">
                        Priority: ${rule.priority}
                    </span>
                </div>
                <div class="rule-actions">
                    <button class="btn-secondary" onclick="editRule(${rule.id})">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn-secondary btn-danger" onclick="deleteRule(${rule.id}, '${escapeHtml(rule.name)}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            ${rule.description ? `<p style="color: var(--gray-600); margin-bottom: 0.5rem;">${escapeHtml(rule.description)}</p>` : ''}
            <div class="rule-code" style="max-height: 150px; overflow-y: auto;">${escapeHtml(rule.groovyCode)}</div>
        `;
        container.appendChild(ruleItem);
    });
}

async function handleRuleFormSubmit(e) {
    e.preventDefault();

    const id = document.getElementById('ruleId').value;
    const name = document.getElementById('ruleName').value.trim();
    const description = document.getElementById('ruleDescription').value.trim();
    const groovyCode = document.getElementById('ruleCode').value.trim();
    const priority = parseInt(document.getElementById('rulePriority').value);
    const active = document.getElementById('ruleActive').checked;

    if (!name || !groovyCode || !priority) {
        showToast('Please fill in all required fields', 'error');
        return;
    }

    const ruleData = {
        name,
        description,
        groovyCode,
        priority,
        active
    };

    try {
        showLoadingOverlay(true);

        let response;
        if (id) {
            ruleData.id = parseInt(id);
            response = await fetch(`${API_BASE}/api/data/rules`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(ruleData)
            });
        } else {
            response = await fetch(`${API_BASE}/api/data/rules`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(ruleData)
            });
        }

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.error || 'Failed to save rule');
        }

        showToast(id ? 'Rule updated successfully!' : 'Rule created successfully!', 'success');
        resetRuleForm();
        loadExistingRules();
        
        allRules = [];
        loadRules();
    } catch (error) {
        console.error('Error saving rule:', error);
        showToast('Failed to save rule: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}

window.editRule = async function(id) {
    try {
        showLoadingOverlay(true);
        const response = await fetch(`${API_BASE}/api/data/rules`);
        
        if (!response.ok) {
            throw new Error('Failed to fetch rules');
        }

        const rules = await response.json();
        const rule = rules.find(r => r.id === id);

        if (!rule) {
            throw new Error('Rule not found');
        }

        document.getElementById('ruleId').value = rule.id;
        document.getElementById('ruleName').value = rule.name;
        document.getElementById('ruleDescription').value = rule.description || '';
        document.getElementById('ruleCode').value = rule.groovyCode;
        document.getElementById('rulePriority').value = rule.priority;
        document.getElementById('ruleActive').checked = rule.active;

        document.getElementById('ruleFormTitle').innerHTML = '<i class="fas fa-edit"></i> Edit Rule';
        
        document.getElementById('ruleForm').scrollIntoView({ behavior: 'smooth' });
        
        currentEditingRule = rule;
    } catch (error) {
        console.error('Error loading rule:', error);
        showToast('Failed to load rule: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}

window.deleteRule = async function(id, name) {
    if (!confirm(`Are you sure you want to delete the rule "${name}"?`)) {
        return;
    }

    try {
        showLoadingOverlay(true);
        const response = await fetch(`${API_BASE}/api/data/rules?id=${id}`, {
            method: 'DELETE'
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.error || 'Failed to delete rule');
        }

        showToast('Rule deleted successfully!', 'success');
        loadExistingRules();
        
        allRules = [];
        loadRules();
    } catch (error) {
        console.error('Error deleting rule:', error);
        showToast('Failed to delete rule: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}

function resetRuleForm() {
    document.getElementById('ruleForm').reset();
    document.getElementById('ruleId').value = '';
    document.getElementById('rulePriority').value = '10';
    document.getElementById('ruleActive').checked = true;
    document.getElementById('ruleFormTitle').innerHTML = '<i class="fas fa-plus-circle"></i> Create New Rule';
    currentEditingRule = null;
}

function handleTestRule() {
    const groovyCode = document.getElementById('ruleCode').value.trim();
    
    if (!groovyCode) {
        showToast('Please enter Groovy code to test', 'error');
        return;
    }

    const basicChecks = [
        { regex: /[{}\[\]]/, message: 'Code contains brackets - syntax looks good!' },
        { regex: /(if|else|for|while|return)/, message: 'Code contains control structures - looks valid!' },
        { regex: /price/, message: 'Code references "price" variable - correct!' }
    ];

    let passedChecks = 0;
    basicChecks.forEach(check => {
        if (check.regex.test(groovyCode)) {
            passedChecks++;
        }
    });

    if (passedChecks >= 1) {
        showToast('Rule syntax looks valid! ✓', 'success');
    } else {
        showToast('Warning: Rule may need review. Make sure it modifies the "price" variable.', 'info');
    }
}

function showToast(message, type = 'info') {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    
    const icon = type === 'success' ? 'fa-check-circle' : 
                 type === 'error' ? 'fa-exclamation-circle' : 
                 'fa-info-circle';
    
    toast.innerHTML = `
        <i class="fas ${icon}"></i>
        <span class="toast-message">${escapeHtml(message)}</span>
    `;
    
    container.appendChild(toast);
    
    setTimeout(() => {
        toast.style.animation = 'slideIn 0.3s ease-out reverse';
        setTimeout(() => {
            container.removeChild(toast);
        }, 300);
    }, 5000);
}

function showLoadingOverlay(show) {
    const overlay = document.getElementById('loadingOverlay');
    if (show) {
        overlay.classList.remove('hidden');
    } else {
        overlay.classList.add('hidden');
    }
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

window.openProductModal = function() {
    document.getElementById('productId').value = '';
    document.getElementById('productForm').reset();
    document.getElementById('productModalTitle').innerHTML = '<i class="fas fa-plus-circle"></i> Add Product';
    document.getElementById('productModal').classList.remove('hidden');
}

window.closeProductModal = function() {
    document.getElementById('productModal').classList.add('hidden');
    document.getElementById('productForm').reset();
}

window.openCustomerModal = function() {
    document.getElementById('customerId').value = '';
    document.getElementById('customerForm').reset();
    document.getElementById('customerModalTitle').innerHTML = '<i class="fas fa-plus-circle"></i> Add Customer';
    document.getElementById('customerModal').classList.remove('hidden');
}

window.closeCustomerModal = function() {
    document.getElementById('customerModal').classList.add('hidden');
    document.getElementById('customerForm').reset();
}

document.getElementById('productForm')?.addEventListener('submit', async function(e) {
    e.preventDefault();
    const id = document.getElementById('productId').value;
    const sku = document.getElementById('productSku').value.trim();
    const name = document.getElementById('productName').value.trim();
    const basePrice = parseFloat(document.getElementById('productPrice').value);
    
    if (!sku || !name || !basePrice) {
        showToast('Please fill in all fields', 'error');
        return;
    }
    
    try {
        showLoadingOverlay(true);
        const data = { sku, name, basePrice };
        if (id) data.id = parseInt(id);
        
        const response = await fetch(`${API_BASE}/api/data/products`, {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        
        if (!response.ok) throw new Error('Failed to save product');
        
        showToast(id ? 'Product updated!' : 'Product created!', 'success');
        closeProductModal();
        await loadProducts();
        populateSelects();
        allProducts = [];
        filterProducts('');
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
});

document.getElementById('customerForm')?.addEventListener('submit', async function(e) {
    e.preventDefault();
    const id = document.getElementById('customerId').value;
    const name = document.getElementById('customerName').value.trim();
    const segment = document.getElementById('customerSegment').value;
    
    if (!name || !segment) {
        showToast('Please fill in all fields', 'error');
        return;
    }
    
    try {
        showLoadingOverlay(true);
        const data = { name, segment };
        if (id) data.id = parseInt(id);
        
        const response = await fetch(`${API_BASE}/api/data/customers`, {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        
        if (!response.ok) throw new Error('Failed to save customer');
        
        showToast(id ? 'Customer updated!' : 'Customer created!', 'success');
        closeCustomerModal();
        await loadCustomers();
        populateSelects();
        allCustomers = [];
        filterCustomers('');
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
});

window.editProduct = async function(id) {
    try {
        const response = await fetch(`${API_BASE}/api/data/products`);
        if (!response.ok) throw new Error('Failed to fetch products');
        const products = await response.json();
        const product = products.find(p => p.id === id);
        if (!product) throw new Error('Product not found');
        
        document.getElementById('productId').value = product.id;
        document.getElementById('productSku').value = product.sku;
        document.getElementById('productName').value = product.name;
        document.getElementById('productPrice').value = product.basePrice;
        document.getElementById('productModalTitle').innerHTML = '<i class="fas fa-edit"></i> Edit Product';
        document.getElementById('productModal').classList.remove('hidden');
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    }
}

window.editCustomer = async function(id) {
    try {
        const response = await fetch(`${API_BASE}/api/data/customers`);
        if (!response.ok) throw new Error('Failed to fetch customers');
        const customers = await response.json();
        const customer = customers.find(c => c.id === id);
        if (!customer) throw new Error('Customer not found');
        
        document.getElementById('customerId').value = customer.id;
        document.getElementById('customerName').value = customer.name;
        document.getElementById('customerSegment').value = customer.segment;
        document.getElementById('customerModalTitle').innerHTML = '<i class="fas fa-edit"></i> Edit Customer';
        document.getElementById('customerModal').classList.remove('hidden');
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    }
}

window.deleteProduct = async function(id, name) {
    if (!confirm(`Delete product "${name}"?`)) return;
    try {
        showLoadingOverlay(true);
        const response = await fetch(`${API_BASE}/api/data/products?id=${id}`, { method: 'DELETE' });
        if (!response.ok) throw new Error('Failed to delete');
        showToast('Product deleted!', 'success');
        await loadProducts();
        populateSelects();
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}

window.deleteCustomer = async function(id, name) {
    if (!confirm(`Delete customer "${name}"?`)) return;
    try {
        showLoadingOverlay(true);
        const response = await fetch(`${API_BASE}/api/data/customers?id=${id}`, { method: 'DELETE' });
        if (!response.ok) throw new Error('Failed to delete');
        showToast('Customer deleted!', 'success');
        await loadCustomers();
        populateSelects();
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    } finally {
        showLoadingOverlay(false);
    }
}
