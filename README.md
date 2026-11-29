# Library Management System

A JavaFX desktop application for managing a library's catalog, members, loans, reservations, staff, and day-to-day operations. The project is built with Java 17 and Gradle.

## Features

- Manage physical books and magazines, as well as ebooks and audiobooks.
- Search and filter the catalog, check item availability, borrow items, and reserve unavailable items.
- Support multiple account types, including students, faculty, guests, sellers, supporters, and managers.
- Track wallets, fines, notifications, and support messages.
- Provide staff and manager tools for catalog and account administration, settings, dashboards, charts, and reports.
- Persist application data in local text files in the project directory.

## Requirements

- JDK 17 (a JDK, not only a JRE)
- Internet access on the first Gradle run so Gradle can download project dependencies

The Gradle wrapper is included, so a separate Gradle installation is not required. JavaFX dependencies are resolved by the build configuration.

## Run the application

Clone the repository and enter its directory:

```bash
git clone https://github.com/Parsa-Hashemi/Library-Management-System.git
cd Library-Management-System
```

On macOS or Linux:

```bash
./gradlew run
```

On Windows (PowerShell or Command Prompt):

```powershell
.\gradlew.bat run
```

The application opens with a welcome screen. Choose **Open Login / Main Menu** to continue to the available account portals.

## Build and tests

Build the project:

```bash
./gradlew build
```

Run the test suite:

```bash
./gradlew test
```

On Windows, replace `./gradlew` with `.\gradlew.bat` in these commands. To remove generated build output and run tests again, use `./gradlew clean test` (or `.\gradlew.bat clean test` on Windows).

## Data and security

The application reads and writes its `.txt` data files relative to the directory from which it is launched. Back up these files before experimenting with real or important data. The repository includes sample data, and the source includes a built-in initial manager account for local development; treat the sample data as public and change any development credentials before using the application with sensitive information. This project is an educational desktop application and is not configured for production deployment.

## Project layout

```text
src/main/java/       Application source code
src/main/resources/  JavaFX stylesheets and resources
src/test/java/       JUnit tests
*.txt                Local sample and application data
build.gradle         Dependencies, JavaFX setup, and Gradle tasks
```

## Contributing

1. Create a branch for your change.
2. Make the change and add or update tests where appropriate.
3. Run `./gradlew test` and describe the change in your pull request.

## License

No license is currently specified. Contact the repository owner before redistributing or using this project beyond the permissions granted by the repository owner.
