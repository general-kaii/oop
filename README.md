# FarmTrack - Farmer Inventory System (Java Swing)

## How to run
You need JDK 11 or newer.
- Windows: double-click `run.bat`
- Mac/Linux: `./run.sh`
- Or by hand (Mac/Linux):  `javac -d out $(find src -name "*.java")`  then  `java -cp out farmtrack.Main`

## First login
Username: `admin`    Password: `admin123`
(Go to Manage Users > Reset password to change it.)

## How users work
1. A new person clicks "Create new account" on the login screen.
2. The account is PENDING. They cannot log in yet.
3. The admin opens Manage Users and clicks Approve.
4. Admin can also: create accounts, disable/enable, reset password, change role, delete.

## Packages
```
src/farmtrack
  Main.java                 (starts the app)
  model/    Storable, Account, AdminAccount, StaffAccount,
            Item, Crop, Livestock, Equipment, Supply
  factory/  AccountFactory, ItemFactory
  util/     Security
  data/     FileStorage, AppData
  ui/       Theme, BasePanel, LoginFrame, DashboardFrame,
            DashboardPanel, InventoryPanel, ItemDialog, UsersPanel
```

## The 4 OOP pillars (where to find them)
| Pillar | Where |
|---|---|
| Inheritance | `Account` -> `AdminAccount`, `StaffAccount`  |  `Item` -> `Crop`, `Livestock`, `Equipment`, `Supply` |
| Encapsulation | Private fields + getters/setters with checking in `Account` and `Item` |
| Abstraction | abstract classes `Account`, `Item`, `BasePanel`; interface `Storable` |
| Polymorphism | Overridden `getStatus()`, `getLowStockLimit()`, `getDetailLabel()`, `canManageUsers()`, `canDeleteItems()` |

## File handling
Created automatically in the `data` folder:
- `accounts.txt` (passwords saved as SHA-256 hash, never plain text)
- `inventory.txt`
- `activity.log`
