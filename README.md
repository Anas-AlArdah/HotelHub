# HotelHub

HotelHub is a Java console application for hotel reservations, payments, housekeeping, and monthly reporting. It uses in-memory storage for each session and loads the supplied room list from the classpath.

## Build and run

Use a Java 17 or newer JDK and Maven. In Apache NetBeans, open the folder that contains `pom.xml`, choose **Clean and Build**, then choose **Run Project**. The configured main class is `hotelhub.app.Main`.

From a terminal in the project folder:

```text
mvn clean install
java -jar target/HotelHub-1.0-SNAPSHOT.jar
```

The main menu opens Receptionist, Housekeeping, and Manager in options **1–3**. Choose **5** to exit.

## Acceptance scenarios

Choose **4. Run acceptance scenarios** from the main menu, or run the suite directly:

```text
java -jar target/HotelHub-1.0-SNAPSHOT.jar --acceptance
```

Both entry points display the expected result, actual result, and status for each of the 24 scenarios, followed by the pass count. Menu execution returns to the main menu. The suite uses separate fixtures, so the live session retains its records and settings.

The academic design report and editable UML are in `Report/`.
