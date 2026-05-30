# Life RPG (Java Swing + MySQL)

Desktop clone of the Flutter **Life RPG** app in `rpg/` — same habit-tracking, XP/leveling, character stats, journal, calendar logs, goals, and analytics. Data is stored in **MySQL** via JDBC instead of Firebase/SharedPreferences.

## Features (matches original)

| Screen | What it does |
|--------|----------------|
| **Login / Signup** | Email + password (PBKDF2 hashed in MySQL) |
| **Home** | Daily quests, log habits, XP bar, level-up popup, undo |
| **Character** | Stats, rank titles, goals, creative sub-skills |
| **Journal** | Daily notes with auto-save |
| **Logs** | Calendar + day summary (habits + journal) |
| **Settings** | Name, habits, add/delete, factory reset, logout |
| **Analytics** | Weekly/monthly stat charts |

## Requirements

- **Java 17+** (JDK with `javac` and `java`)
- **MySQL 8** (or MariaDB with compatible JDBC URL)
- **mysql-connector-j.jar** in `lib/`

### 1. MySQL setup

**Windows (already configured if you use the included `config.properties`):**

```bat
setup-db.bat
```

**Or manually:**

```bash
mysql -u root -p < sql/schema.sql
```

The app also auto-creates tables on startup if the database exists but tables are missing.

### 2. JDBC driver

Place your MySQL Connector/J JAR in `lib/` (e.g. `mysql-connector-j-9.7.0.jar`). The run scripts pick it up automatically.

### 3. Configuration

```bash
copy config.properties.example config.properties
```

Edit `config.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/life_rpg?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=YOUR_PASSWORD
```

### 4. Run

**Windows:**

```bat
run.bat
```

**Linux / macOS:**

```bash
chmod +x run.sh
./run.sh
```

## Project structure

```
life-rpg-java/
├── sql/schema.sql          # Database tables
├── src/com/liferpg/
│   ├── Main.java
│   ├── db/                 # JDBC connection
│   ├── model/
│   ├── service/            # Business logic (mirrors Flutter services)
│   └── ui/                 # Swing screens
├── lib/                    # mysql-connector-j.jar (you add this)
├── config.properties
└── run.bat / run.sh
```

## Differences from Flutter app

- **Google Sign-In** is not included (email/password only).
- **Speech-to-text** in journal is omitted (desktop mic APIs vary); typing + auto-save work the same.
- **Firebase Firestore** sync is replaced by per-user rows in MySQL.
- Dark GTA-style theme is approximated with Swing colors.

## Default account

After signup, log in with the email/password you created. New users get the same default habits as the Flutter app (gym, meditate, doomscrolling, etc.).

## Troubleshooting

| Error | Fix |
|-------|-----|
| `MySQL JDBC driver not found` | Add `lib/mysql-connector-j.jar` |
| `Unknown database life_rpg` | Run `sql/schema.sql` |
| `Cannot connect to MySQL` | Start MySQL service; check `config.properties` |
