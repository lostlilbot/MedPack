# MedPack - Medical Product Order Management App

A complete Android application for managing medical product orders, designed for medical supply businesses in Honduras and Latin America. The app supports bilingual users (Spanish/English) with a modern Material Design 3 interface.

## Features

### User Management
- **Google Sign-In** authentication via Firebase
- **Three User Roles**:
  - **Admin**: Full access to all features, user management, product uploads, WhatsApp settings
  - **Buyer**: Browse products, cart management, checkout, order history, PDF generation
  - **Office**: View incoming orders, approve/reject, manage fulfillments

### Product Management
- Product catalog with images, descriptions, prices, and stock
- **Barcode/QR scanning** for quick product lookup (ML Kit/Zxing)
- Category-based organization (antibiotics, devices, etc.)
- Bulk CSV import support
- Real-time product updates via Firestore

### Shopping Experience
- Grid/list view product browsing
