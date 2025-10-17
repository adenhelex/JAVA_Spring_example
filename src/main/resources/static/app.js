const API_BASE = '/api';

// Tab switching
function showTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });

    // Show selected tab
    document.getElementById(tabName + '-tab').classList.add('active');
    event.target.classList.add('active');

    // Load data for the selected tab
    if (tabName === 'customers') {
        loadCustomers();
    } else if (tabName === 'accounts') {
        loadAccounts();
    }
}

// Notification system
function showNotification(message, type = 'success') {
    const notification = document.getElementById('notification');
    notification.textContent = message;
    notification.className = `notification ${type} show`;

    setTimeout(() => {
        notification.classList.remove('show');
    }, 3000);
}

// Customer Functions
document.getElementById('customer-form').addEventListener('submit', async (e) => {
    e.preventDefault();

    const customer = {
        firstName: document.getElementById('firstName').value,
        lastName: document.getElementById('lastName').value,
        email: document.getElementById('email').value,
        phoneNumber: document.getElementById('phoneNumber').value,
        address: document.getElementById('address').value
    };

    try {
        const response = await fetch(`${API_BASE}/customers`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(customer)
        });

        if (response.ok) {
            const data = await response.json();
            showNotification(`Customer created successfully! ID: ${data.id}`);
            e.target.reset();
            loadCustomers();
        } else {
            const error = await response.json();
            showNotification(error.message || 'Failed to create customer', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
});

async function loadCustomers() {
    try {
        const response = await fetch(`${API_BASE}/customers`);
        const customers = await response.json();

        const listDiv = document.getElementById('customers-list');

        if (customers.length === 0) {
            listDiv.innerHTML = '<div class="empty-state"><p>No customers found</p><p>Create your first customer using the form above</p></div>';
            return;
        }

        listDiv.innerHTML = customers.map(customer => `
            <div class="data-card">
                <h3>${customer.firstName} ${customer.lastName}</h3>
                <p><strong>ID:</strong> ${customer.id}</p>
                <p><strong>Email:</strong> ${customer.email}</p>
                <p><strong>Phone:</strong> ${customer.phoneNumber}</p>
                <p><strong>Address:</strong> ${customer.address}</p>
                <button onclick="deleteCustomer(${customer.id})" class="btn btn-danger">Delete</button>
            </div>
        `).join('');
    } catch (error) {
        showNotification('Error loading customers: ' + error.message, 'error');
    }
}

async function deleteCustomer(id) {
    if (!confirm('Are you sure you want to delete this customer?')) return;

    try {
        const response = await fetch(`${API_BASE}/customers/${id}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            showNotification('Customer deleted successfully');
            loadCustomers();
        } else {
            const error = await response.json();
            showNotification(error.message || 'Failed to delete customer', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

// Account Functions
document.getElementById('account-form').addEventListener('submit', async (e) => {
    e.preventDefault();

    const account = {
        customerId: parseInt(document.getElementById('customerId').value),
        accountType: document.getElementById('accountType').value,
        balance: parseFloat(document.getElementById('initialBalance').value)
    };

    try {
        const response = await fetch(`${API_BASE}/accounts`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(account)
        });

        if (response.ok) {
            const data = await response.json();
            showNotification(`Account created! Account Number: ${data.accountNumber}`);
            e.target.reset();
            loadAccounts();
        } else {
            const error = await response.json();
            showNotification(error.message || 'Failed to create account', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
});

async function loadAccounts() {
    try {
        const response = await fetch(`${API_BASE}/accounts`);
        const accounts = await response.json();

        const listDiv = document.getElementById('accounts-list');

        if (accounts.length === 0) {
            listDiv.innerHTML = '<div class="empty-state"><p>No accounts found</p><p>Create your first account using the form above</p></div>';
            return;
        }

        listDiv.innerHTML = accounts.map(account => {
            const statusClass = account.status === 'ACTIVE' ? 'success' : 'warning';
            return `
                <div class="data-card">
                    <h3>Account #${account.accountNumber}</h3>
                    <p><strong>Type:</strong> ${account.accountType} <span class="badge badge-${statusClass}">${account.status}</span></p>
                    <p><strong>Balance:</strong> ฿${parseFloat(account.balance).toFixed(2)}</p>
                    <p><strong>Customer ID:</strong> ${account.customerId}</p>
                    <p><strong>Account ID:</strong> ${account.id}</p>
                </div>
            `;
        }).join('');
    } catch (error) {
        showNotification('Error loading accounts: ' + error.message, 'error');
    }
}

// Transaction Functions
function showTransactionForm(type) {
    hideTransactionForms();
    document.getElementById(`${type}-form`).style.display = 'block';
}

function hideTransactionForms() {
    document.querySelectorAll('.transaction-form').forEach(form => {
        form.style.display = 'none';
    });
}

document.getElementById('deposit-form').addEventListener('submit', async (e) => {
    e.preventDefault();

    const deposit = {
        accountId: parseInt(document.getElementById('deposit-accountId').value),
        amount: parseFloat(document.getElementById('deposit-amount').value),
        description: document.getElementById('deposit-description').value || 'Deposit'
    };

    try {
        const response = await fetch(`${API_BASE}/transactions/deposit`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(deposit)
        });

        if (response.ok) {
            const data = await response.json();
            showNotification(`Deposit successful! Ref: ${data.transactionReference}`);
            e.target.reset();
            hideTransactionForms();
        } else {
            const error = await response.json();
            showNotification(error.message || 'Failed to process deposit', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
});

document.getElementById('withdraw-form').addEventListener('submit', async (e) => {
    e.preventDefault();

    const withdrawal = {
        accountId: parseInt(document.getElementById('withdraw-accountId').value),
        amount: parseFloat(document.getElementById('withdraw-amount').value),
        description: document.getElementById('withdraw-description').value || 'Withdrawal'
    };

    try {
        const response = await fetch(`${API_BASE}/transactions/withdraw`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(withdrawal)
        });

        if (response.ok) {
            const data = await response.json();
            showNotification(`Withdrawal successful! Ref: ${data.transactionReference}`);
            e.target.reset();
            hideTransactionForms();
        } else {
            const error = await response.json();
            showNotification(error.message || 'Failed to process withdrawal', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
});

document.getElementById('transfer-form').addEventListener('submit', async (e) => {
    e.preventDefault();

    const transfer = {
        fromAccountNumber: document.getElementById('transfer-from').value,
        toAccountNumber: document.getElementById('transfer-to').value,
        amount: parseFloat(document.getElementById('transfer-amount').value),
        description: document.getElementById('transfer-description').value || 'Transfer'
    };

    try {
        const response = await fetch(`${API_BASE}/transactions/transfer`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(transfer)
        });

        if (response.ok) {
            const data = await response.json();
            showNotification(`Transfer successful! ${data.length} transactions created`);
            e.target.reset();
            hideTransactionForms();
        } else {
            const error = await response.json();
            showNotification(error.message || 'Failed to process transfer', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
});

async function loadTransactions() {
    const accountId = document.getElementById('transaction-accountId').value;

    if (!accountId) {
        showNotification('Please enter an account ID', 'error');
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/transactions/account/${accountId}`);
        const transactions = await response.json();

        const listDiv = document.getElementById('transactions-list');

        if (transactions.length === 0) {
            listDiv.innerHTML = '<div class="empty-state"><p>No transactions found for this account</p></div>';
            return;
        }

        listDiv.innerHTML = transactions.map(txn => {
            const typeClass = txn.transactionType.includes('IN') || txn.transactionType === 'DEPOSIT' ? 'success' : 
                             txn.transactionType.includes('OUT') || txn.transactionType === 'WITHDRAWAL' ? 'danger' : 'info';
            const date = new Date(txn.transactionDate).toLocaleString();
            
            return `
                <div class="data-card">
                    <h3>${txn.transactionType} <span class="badge badge-${typeClass}">${txn.status}</span></h3>
                    <p><strong>Reference:</strong> ${txn.transactionReference}</p>
                    <p><strong>Amount:</strong> ฿${parseFloat(txn.amount).toFixed(2)}</p>
                    <p><strong>Balance After:</strong> ฿${parseFloat(txn.balanceAfter).toFixed(2)}</p>
                    <p><strong>Description:</strong> ${txn.description || 'N/A'}</p>
                    <p><strong>Date:</strong> ${date}</p>
                </div>
            `;
        }).join('');
    } catch (error) {
        showNotification('Error loading transactions: ' + error.message, 'error');
    }
}

// Load initial data
window.addEventListener('load', () => {
    loadCustomers();
});

