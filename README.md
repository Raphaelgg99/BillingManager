# 💳 BillingManager - Resilient Payment & Sales Recovery Engine

**BillingManager** is a robust billing management microservice designed to professionalize financial workflows for freelancers and small businesses. It solves two critical pain points: the "mysterious payment" identification struggle and revenue loss due to expired invoices.

## 🌟 Key Business Solutions

* **Automated Reconciliation (End of the "Ghost PIX"):** Uses the Mercado Pago API to generate unique IDs for every transaction. This allows the system to automatically reconcile payments even if they come from a third-party bank account with a different name than the customer.
* **"Belt and Suspenders" Architecture:**
    * **Webhooks:** Real-time processing for instant payment confirmation.
    * **Polling Fallback:** An active scheduler (`@Scheduled`) monitors the database to ensure invoices are cleared even if a Webhook is missed due to network instability or external outages.
* **Automated Sales Recovery:** The system identifies expired invoices, automatically generates a new payment link/QR Code, and notifies the customer via email to resume the purchase, directly attacking the "abandoned cart" problem.
* **Asynchronous Notifications:** Integration with **n8n** to trigger confirmation emails for both buyers and sellers without blocking the main Java execution thread.

## 🛠️ Tech Stack

* **Core:** Java 17, Spring Boot (Data JPA, Scheduling)
* **Database:** MySQL / Hibernate
* **Integrations:** Mercado Pago API (Payments)
* **Automation:** n8n (Orchestration for smart notifications)
* **Development Tools:** Ngrok (Webhook tunneling)

## 🏗️ How it Works

1.  **Generation:** The system creates an `Invoice` saved as `PENDING` with a unique external reference.
2.  **Monitoring:** The backend listens for a Webhook signal (`approved`) from Mercado Pago.
3.  **Confirmation:** Once paid, the status updates to `PAID`, and **n8n** sends automated receipts to the buyer and a sale alert to the seller.
4.  **Recovery:** If the time limit expires, the system marks the invoice as `EXPIRED`, generates a fresh link, and invites the customer back.

## 🚀 Roadmap

- [ ] Frontend implementation with **Angular**.
- [ ] Sales recovery conversion dashboard.
- [ ] Support for multiple payment gateways.

---
**Developed by Raphael Guimarães** - *Systems Analysis and Development Student (Estácio de Sá)*
