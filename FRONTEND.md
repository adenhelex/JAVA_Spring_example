# Frontend Notes

## What It Is

A simple single-page app for the banking system. Built with vanilla JS, HTML, and CSS - no frameworks needed. Just wanted to keep it simple and show that you don't always need React/Vue for everything.

**Access:** http://localhost:8080

## What It Does

**Customer stuff:**
- Create customers (with validation)
- View all customers
- Delete customers

**Account stuff:**
- Open accounts for customers
- Different account types (savings, checking, etc.)
- View balances and status

**Transactions:**
- Deposits
- Withdrawals
- Transfers between accounts
- See transaction history

Everything updates in real-time with notifications when something happens.

## Design

Went with a purple gradient theme because why not. The UI is responsive so it works on mobile too. Used tabs to organize things (Customers, Accounts, Transactions) and cards to display data.

Color-coded everything for easy scanning:
- Green = success/active
- Red = errors/withdrawals
- Yellow = warnings
- Blue = transfers/info

## Files

```
src/main/resources/static/
├── index.html    # HTML structure
├── styles.css    # All the styling
└── app.js        # JavaScript
```

Three files, that's it. Everything loads from the same directory.

## How It Works

**HTML:**
Basic structure with tabs for different sections. Forms for creating stuff. A notification div that pops up when things happen.

**CSS:**
Using Flexbox and Grid for layouts. Some simple animations for the notifications. Made it responsive with media queries.

**JavaScript:**
All vanilla JS with async/await for API calls. Event listeners on forms, fetch calls to the backend, DOM manipulation to show data. No dependencies.

## Calling the API

All the frontend does is make fetch requests to the Spring Boot backend:

```javascript
// Examples
GET    /api/customers
POST   /api/customers
DELETE /api/customers/{id}

POST   /api/transactions/deposit
POST   /api/transactions/withdraw
POST   /api/transactions/transfer
```

Pretty straightforward REST calls.

## Using It

**To test the whole flow:**
1. Create a customer (Customers tab)
2. Create an account for that customer (note the Customer ID)
3. Make some transactions (Transactions tab)
4. View transaction history

Pretty self-explanatory once you see it.

## Error Handling

Client-side validation for required fields, email format, numbers, etc. If the backend returns an error, it shows up as a red notification. Success messages are green.

```javascript
// Notification examples
showNotification('Customer created! ID: 1', 'success');
showNotification('Insufficient balance', 'error');
```

## Browser Support

Works on modern browsers (Chrome, Firefox, Safari, Edge). Tested on Chrome mostly.

## Why Vanilla JS?

- Small and fast (~15KB total)
- No build step needed
- No dependencies to manage
- Shows you understand the basics

Sometimes you don't need a framework for simple UIs.

## Making Changes

Edit the files in `src/main/resources/static/`, then restart:
```bash
./banking.sh restart
```

Hard refresh in browser (Cmd+Shift+R on Mac, Ctrl+Shift+R on Windows) to see changes.

**To add something new:**
- New form? Add HTML, CSS, JS handler
- New tab? Add button + content div + showTab() call

## Security Notes

Right now there's no authentication - this is just a demo. For production you'd want JWT auth, CORS setup, HTTPS, etc.

## Possible Improvements

Could add:
- Search/filter for lists
- Pagination
- Charts/analytics dashboard
- Dark mode
- Export to CSV
- WebSocket for real-time updates

But keeping it simple for now.

## Troubleshooting

**Not loading?**
```bash
./banking.sh status        # Check if running
./banking.sh restart       # Restart
```

**API calls failing?**
Open browser console (F12) and check for errors. Make sure backend is running on port 8080.

**Quick test data:**
Open browser console and run:
```javascript
fetch('/api/customers', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({
        firstName: 'Test',
        lastName: 'User',
        email: 'test@example.com',
        phoneNumber: '+1234567890',
        address: '123 Test St'
    })
}).then(r => r.json()).then(console.log);
```

## Summary

Built a simple frontend to demo the banking API. Vanilla JS, no frameworks, responsive, does the job. Good for showing you can build full-stack apps without relying on heavy libraries.

