# How to run Life RPG

## Quick start (Windows)

1. Open **PowerShell** or **Command Prompt**
2. Go to the project folder:
   ```
   cd F:\loremaxx\life-rpg-java
   ```
3. Run (note the `.\` — required in PowerShell):
   ```
   .\run.bat
   ```

The login window should open. Wait until it says **"Ready — sign in to play"**, then log in.

## Requirements

- **MySQL Server** must be running (MySQL 9.7 on your PC)
- **`config.properties`** in this folder (already set up)
- **JDK 17+** (`javac` and `java` on PATH)

## Test login

| Email | Password |
|-------|----------|
| `demo@liferpg.test` | `demo1234` |

## If nothing opens

1. Run `.\run.bat` and read any red error text
2. Open `launch-errors.txt` in this folder (if created)
3. Make sure MySQL is running:
   - Windows Services → **MySQL97** → Start
4. Re-run database setup:
   ```
   .\setup-db.bat
   ```

## Manual run

```
cd F:\loremaxx\life-rpg-java
javac -encoding UTF-8 -d build -cp lib\mysql-connector-j-9.7.0.jar -sourcepath src src\com\liferpg\Main.java
java -cp build;lib\mysql-connector-j-9.7.0.jar com.liferpg.Main
```
