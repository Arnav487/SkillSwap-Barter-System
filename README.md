# SkillSwap Barter System

SkillSwap is a desktop application developed in Java using Swing that allows users to register their skills and find other users with complementary skills for bartering. It provides an intuitive graphical interface and manages user data through a MySQL database.

## 📁 Project Structure

skillswap/
├── .idea/ # IntelliJ project files
├── src/
│ ├── com/skillswap/
│ │ ├── dao/ # Data Access Object classes
│ │ ├── model/ # Java models (User.java)
│ │ ├── ui/ # Swing UI components (Login, Register, Dashboard)
│ │ └── util/ # Database connection utility
│ ├── resources/
│ │ └── images/ # Background images
├── .gitignore
├── skillswap.iml
└── README.md

---

## ✅ Features

- **User Registration** with fields: name, email, password, skills, availability, and preferred exchange method.
- **Login System** with authentication check from MySQL database.
- **Dashboard** UI loaded post login with user info.
- **Permanent SkillSwap IDs** assigned to accounts and copied from swap proposals to share with a peer.
- **Account inbox** for receiving and reviewing swap proposals.
- **Form validation** for empty fields and formatting.
- **Database Integration** using JDBC with `skillswapdb`.

See the [use case diagram](docs/use-case-diagram.md) for member workflows and the [class diagram](docs/class-diagram.md) for the project structure.
  
---


## 🛡️ Validation & Error Handling

- Validates empty fields before submitting.
- Displays user-friendly error messages on incorrect login or DB failures.
- Ensures database constraints (e.g. no duplicate emails) using SQL logic.

---

## 🛠️ Technologies Used

- **Java** - Core language
- **Swing** - GUI development
- **MySQL** - Database
- **JDBC** - Java Database Connectivity
- **IntelliJ IDEA** - Development environment
- **Git & GitHub** - Version control and collaboration

---
**Set up MySQL Database

Create a database named skillswapdb

Create a users table using the schema from your DAO class or sample SQL script.

Configure DB Credentials**


-----

## 💾 Database Schema

```sql
CREATE TABLE users (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  email VARCHAR(100) UNIQUE,
  skill_offered VARCHAR(100),
  skill_needed VARCHAR(100),
  password VARCHAR(100),
  availability VARCHAR(100),
  exchange_method VARCHAR(100)
);

------

**Configure database credentials using environment variables before launching the app:**

```text
SKILLSWAP_DB_URL=jdbc:mysql://localhost:3306/skillswapdb
SKILLSWAP_DB_USER=your_username
SKILLSWAP_DB_PASSWORD=your_password
```

The application defaults to `jdbc:mysql://localhost:3306/skillswapdb` and user `root` when these values are not set. Never commit database credentials to GitHub.

-----

UI Design & Modern Frontend:

SkillSwap features a custom, modern Java Swing desktop design system:
- **Design Tokens & Theme (`UITheme.java`)**: Modern Indigo & Slate color palette with anti-aliased vector typography.
- **Custom Modern Components**:
  - `ModernButton`: Rounded buttons with hover, press, and focus states.
  - `ModernTextField` & `ModernPasswordField`: Pill/rounded inputs with focus glow, inner padding, placeholder hints, and password toggle.
  - `CardPanel`: Rounded surface cards with subtle border outlines.
  - `Badge`: Pill-shaped status and skill badges (Offered, Needed, Mode, Reciprocal Match).
  - `AvatarComponent`: Deterministic color circle avatars with user initials.
  - `IconPainter`: Vector icon rendering for cross-platform visual consistency.
- **Modern Screens**:
  - **Login (`LoginForm.java`)**: Dual-pane layout with brand highlight banner, styled login inputs, Enter key submission, and one-click Demo Sign-In.
  - **Registration (`UserRegistrationForm.java`)**: Structured card layout, quick skill preset chips, availability & mode dropdowns, and live validation.
  - **Dashboard (`Dashboard.java`)**: Real-time stats ribbon, **Smart Barter Matches** tab with reciprocal swap algorithm, **Explore Community Skills** tab with live search & mode filter, **Inbox** for received proposals, **My Profile** editor, and interactive **Propose Barter Swap** dialog.
- **Demo / Offline Mode**: Gracefully provides sample community members even if MySQL is not yet configured, making it presentation-ready at all times.

-------

How to Run:
1. Clone the repository: `git clone https://github.com/Arnav487/SkillSwap-Barter-System.git`
2. Open the project in IntelliJ IDEA (or compile via `javac`).
3. (Optional) Set up MySQL and create the `users` table using the schema above.
4. Run `run.bat` to compile the latest source and launch SkillSwap, then click **"Demo Sign-In (Marcus Vance)"** for instant one-click testing. You can also build the project from IntelliJ IDEA.

### Permanent SkillSwap IDs

Each account receives a permanent unique ID when it is created. The ID is saved in the database and stays the same across logins. It appears in the dashboard and registration confirmation, and can be shared with peers to identify an account. The app adds and backfills this ID column for an existing MySQL database when someone logs in or registers.

### Swap proposal inbox

Swap proposals are stored in the `swap_proposals` table and appear in the recipient's **Inbox** tab. Accepting a proposal creates a private connection that both users can open from the **Connections** tab. The chat refreshes every few seconds and supports pasted Zoom meeting URLs. Either user can confirm completion; the connection closes and chat messages are deleted only after both users confirm. The app creates the proposal, connection, and message tables on first use. Inbox and chat data persist when the database is available; demo/offline data remains in memory for the current run.

------

## 👤 Author

- **Arnav Arya** — [https://github.com/Arnav487](https://github.com/Arnav487)

LICENSE:-
This project is for academic use and is not licensed for commercial distribution.
