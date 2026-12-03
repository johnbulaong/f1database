# F1 Database Project (WINDOWS VERSION)

## Files
| File | Purpose |
|------|---------|
| `create_tables.sql` | DDL — drops and recreates all tables |
| `F1Loader.java` | Populates all tables from CSV files |
| `F1CLI.java` | Analyst CLI interface |
| `auth.cfg` | Database credentials (username / password) |
| `Makefile` | Automates compile, load, and run steps |

---

## Step 1 — Create the Tables

1. Open **VS Code** with the mssql extension connected to `uranium.cs.umanitoba.ca`.
2. Open `create_tables.sql`.
3. Press **Ctrl+Shift+E** (Run Query) — or right-click → *Execute Query*.
4. Confirm all tables appear in the Explorer panel.

---

## Step 2 — Compile the Java programs

**Using Make (recommended):**
```bash
make
```

**Manually:**
```bash
javac -cp ".;mssql-jdbc-13.4.0.jre11.jar" F1CLI.java
```

---

## Step 3 — Run the Interface

**Using Make:**
```bash
make run
```

**Manually:**
```bash
java -cp ".;mssql-jdbc-13.4.0.jre11.jar" F1CLI
```

You will see a menu-driven interface. All queries are pre-written; users cannot enter raw SQL.

---

## Step 4 — Populate the Database

Once inside the CLI, press **P** and hit Enter to use the default `data.sql` file (must be in the same directory as the `.class` files).

## Quick Make Reference

| Command | Description |
|---------|-------------|
| `make` or `make compile` | Compile `F1CLI.java` |
| `make run` | Launch the interactive CLI |
| `make clean` | Delete compiled `.class` files |
| `make help` | Show all available targets |

> **Note:** The Makefile uses `:` as the classpath separator (Linux/macOS). On Windows, use the manual commands above with `;` instead.

---

## Repopulating / Resetting

The CLI has built-in **Delete All Data** (option D) and **Repopulate** (option P) options.

Standard reset workflow:
1. Press **D** → clears all rows from every table
2. Press **P** → restores all data from `data.sql`

Alternatively, re-run `create_tables.sql` in VS Code to drop and recreate the tables, then use option **P** to repopulate.

---

## Database Credentials

Stored in `auth.cfg`:
```
username=your_umnetid
password=your_student_number
```

---

## Notes

- All user input is passed through `PreparedStatement` parameters — SQL injection is not possible.
- Free-form SQL entry is never exposed in the interface.
- Credentials are stored in a config file, not hard-coded.


### Walkthrough Demo
[Watch the F1 Database CLI Walkthrough Video](https://drive.google.com/file/d/1ZPukjSSZ4VVzXs-yadBZQ6OaL6wsHWYv/view?usp=sharing)
