# Setup Instructions for GaminoReward Project

## Prerequisites

This project requires:
- Java 11 or higher
- Gradle 7.6.5 (will be downloaded automatically via Gradle Wrapper)

## Installation Steps

### Step 1: Install Java 11

The Android build tools require Java 11 to run. Currently, the system appears to have Java 8 installed. Follow these steps to install Java 11:

1. Download and install OpenJDK 11 or Oracle JDK 11 from one of these sources:
   - [OpenJDK](https://adoptium.net/) (recommended)
   - [Oracle JDK](https://www.oracle.com/java/technologies/javase/jdk11-archive-downloads.html)

2. Install Java 11 to the default location (typically `C:\Program Files\Java\jdk-11.x.x` or `C:\Program Files\Eclipse Adoptium\jdk-11.x.x-hotspot`)

3. Update the `org.gradle.java.home` property in `gradle.properties` to point to your Java 11 installation.

### Step 2: Update gradle.properties

If you installed Java 11 to a different location than specified in `gradle.properties`, update the path:

```
org.gradle.java.home=C:\\Program Files\\Java\\jdk-11.x.x
```

Or if using Eclipse Adoptium:
```
org.gradle.java.home=C:\\Program Files\\Eclipse Adoptium\\jdk-11.x.x-hotspot
```

### Step 3: Clean Previous Gradle Daemons

After installing Java 11, clean any previously running Gradle daemons:

```bash
cd C:\Users\utente\Desktop\GaminoReward
gradlew.bat --stop
```

### Step 4: Build the Project

Once Java 11 is installed and configured, you can build the project:

```bash
gradlew.bat build
```

## Troubleshooting

If you continue to get Java version errors:

1. Verify Java 11 installation:
   ```bash
   "C:\Program Files\Java\jdk-11.x.x\bin\java.exe" -version
   ```
   
2. Make sure the `org.gradle.java.home` property in `gradle.properties` points to the correct JDK 11 installation directory.

3. Check that no other Java versions are taking precedence in your system PATH.

## Configuration Summary

This project has been configured with:
- Gradle Wrapper pointing to version 7.6.5
- Android Gradle Plugin version 7.2.2
- Kotlin version 1.7.10
- Updated dependencies for better compatibility
- Java 11 source and target compatibility