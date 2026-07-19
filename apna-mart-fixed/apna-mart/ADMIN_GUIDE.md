# ApnaMart - Admin Portal & Catalog Management Guide 🛒

Welcome to your **ApnaMart** owner guide! As the owner and administrator, this document provides the necessary steps to manage the mobile application, update pricing rates, edit/delete inventory items, and configure categories.

---

## 🚀 1. How to Switch to Admin/Rider Mode (Secure Gateway)
To prevent public customers from accessing the Rider and Admin capabilities, these views are locked behind a **Secure Access Gate** on the Profile tab.

To switch roles and access your Owner/Rider dashboards:
1. Launch the application (it boots into the safe, public **Customer** mode by default).
2. Tap the **Profile** tab (the user icon in the bottom navigation bar).
3. Scroll down to the **App View Custody & Simulation** card.
4. Tap either the **Rider** or **Admin** button (both are marked with a **Lock 🔒** icon to denote security).
5. A secure **Owner Access Control** dialog will pop up requesting your passcode.
6. Enter the default secure passcode: **`2026`**
7. Tap **Unlock Dashboard**.
8. The session is now unlocked! You can switch between all views (Customer, Rider, and Admin) freely for the rest of your session.
9. **To lock custody again**: Simply tap the red **Lock Custody** text button at the top-right of the card to re-gate access. All panels will instantly lock back up!

---

## 🎨 2. How to Manage Store Categories
The application features a fully dynamic, database-driven category engine. To customize or manage store categories:
1. Under the statistics cards, tap **Manage Store Categories**.
2. **To Create a Category**:
   - Enter a unique, lowercase **Category ID / slug** (e.g., `organic_grains`, `beverages`).
   - Enter a friendly **Display Name** (e.g., `Organic Grains`, `Soft Drinks`).
   - Choose a default icon/emoji and optional Background Hex Color code.
   - Tap **Create Category**. The category will instantly propagate across the database and be visible on the customer home screen!
3. **To Edit a Category**:
   - Scroll down to the list of current database categories.
   - Tap the green **Edit** (pencil) button next to any category.
   - A secure dialog will appear. You can edit the **Display Name**, **Icon/Emoji**, and **Background Hex Color**.
   - Tap **Save Category**. All items and filters on the home screen instantly update!
4. **To Delete a Category**:
   - Scroll down to the list of current database categories.
   - Tap the **Delete** (Red Trash) button next to any category to remove it instantly.

---

## 🏷️ 3. How to Add and Update Product Prices
You can add new products and adjust prices, sales, and details of existing ones.

### A. Adding a New Product
1. Tap the green button: **Add New Store Product**.
2. Fill in the **Product Title**, description, standard inventory stock, and unit sizing (e.g., `1 kg`, `500 g`, `1 Liter`).
3. Set the base **Price** and the active **Discount Price** (price at which users can purchase the item).
4. Tap your desired **Category** from the horizontal sliding chip list.
5. Tap **Save Product to Database**. It will go live instantly on the customer store!

### B. Updating Price Rates and Details of Existing Products
1. Scroll down to the **Live Store Inventory Stock** list.
2. Find the product you wish to modify.
3. Tap **Edit Details** at the bottom-right corner of the product card.
4. A secure editing modal will pop up. Here you can edit:
   - **Product Title & Description**
   - **Base Price** (List price) & **Sale Price** (Discount price)
   - **Inventory Stock** & **Unit Sizing**
   - **Category Assignment**
5. Tap **Save Changes**. The details, including the new prices, are instantly saved directly to the local Room SQLite database.

---

## 🗑️ 4. How to Delete Products
If an item is permanently discontinued:
1. Go to the **Live Store Inventory Stock** list.
2. Locate the target product card.
3. Tap the red **Delete** button at the bottom-right of the card.
4. The product is permanently removed from your active catalog.

---

## 📲 5. Dispatching Promo Campaigns
You can push custom store announcements and discount codes to all customers directly:
1. Fill in a custom **Promo Title** (e.g., `Monsoon Sale! 🌧️`) and **Message Body**.
2. Tap **Broadcast Notification**.
3. Customers will receive this alert instantly in their notification feeds!

---

## 💾 6. How to Download/Export the App Code
As the project owner, you can export your entire polished production-ready codebase or get an APK to install on your physical Android device:
1. In the **AI Studio** browser interface, look at the top right toolbar or settings menu.
2. To download the complete source code: Click the **Export ZIP** or **Download as ZIP** option.
3. To sync with your development workflow: Use the **Push to GitHub** integration.
4. To test on physical devices: Choose the **Generate APK** option to compile a package you can install directly on any Android phone!
