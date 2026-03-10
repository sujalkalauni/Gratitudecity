# Gratitudecity – Java Journal App

A command-line journal application built in Java that lets you write, save, and review daily journal entries stored as local files.

## Tech Stack

![Java](https://img.shields.io/badge/Java-007396?style=flat-square&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)

---

## How to Build and Run

### With Maven (recommended)

```bash
# Clone the repository
git clone https://github.com/sujalkalauni/Gratitudecity.git
cd Gratitudecity

# Build the project
mvn clean package

# Run the application
java -jar target/Gratitudecity-1.0-SNAPSHOT.jar
```

### With javac (plain Java)

```bash
# Compile all source files
javac -d out src/main/java/com/gr/*.java

# Run the main class
java -cp out com.gr.Main
```

---

## Features

- Write and save new journal entries with a timestamp
- View past entries by date
- Entries stored as plain text files locally
- Clean CLI interface, no dependencies required

---

## Project Structure

```text
Gratitudecity/
├─ src/
│  └─ main/
│     └─ java/
│        └─ com/gr/
│           ├─ Main.java          # Entry point
│           ├─ Journal.java       # Core journal logic
│           ├─ Entry.java         # Entry data model
│           └─ FileHandler.java   # File I/O operations
├─ target/                        # Maven build output (gitignored)
├─ pom.xml
├─ .gitignore
├─ LICENSE
└─ README.md
```

---

## Future Plans

- Rebuild as a full stack web app (React frontend + Spring Boot backend + PostgreSQL)
- Add search, filtering, and tags for entries
- User authentication with JWT
- Deploy on AWS EC2

---

## License

MIT © 2026 Sujal Kalauni
