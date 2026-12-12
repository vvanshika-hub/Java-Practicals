# Java practicals

Nine independent exercises and one guided project for lectures 32–60. Each folder has its own runnable program. The last three lecture pairs cover successive stages of the same project.

| Lectures | Program | What to check when you run it |
| --- | --- | --- |
| 32–33 | [Order counter](01-threads/OrderCounter.java) | A cook and a server share one slot. Each order is served before the next one is added. |
| 34–36 | [College database](02-jdbc/CollegeDatabase.java) | Check the JDBC driver and URL, then join students and courses using a foreign key. |
| 37–39 | [Workshop bookings](03-statements/WorkshopBookings.java) | Compare a fixed statement with a parameterised query. Look up Sam D'Souza without editing the SQL. |
| 40–42 | [Library books](04-crud/LibraryBooks.java) | Insert two books, map each result row to a Book, update one and delete the other. |
| 43–44 | [Fee calculator](05-lambdas/FeeCalculator.java) | Use a functional interface, lambdas and a method reference to calculate three fees. |
| 45–46 | [Score report](06-streams/ScoreReport.java) | Filter and rank distinct passing scores. The late entry of 92 appears because the stream is evaluated at collection time. |
| 47–48 | [Bookshelf](07-generics/BookShelf.java) | Store titles and IDs separately. Copy titles into a wider type using bounded wildcards. |
| 49–51 | [File copy](08-file-streams/FileCopy.java) | Write stock as text, copy the bytes and use a StreamTokenizer to total 25 units. |
| 52–54 | [Marks register](09-csv/MarksRegister.java) | Validate rows, store marks in a TreeMap and export a sorted pass/fail list. |
| 55–60 | [Smart Restaurant Food Dispatcher](10-food-dispatcher/) | Take orders, route them to two counters, save the queues and check totals after restarting. |

## Run in VS Code

Open the whole repository in VS Code with a JDK (11 or later) and the Java Extension Pack. Open any linked Java file and click **Run** above its main method. Each example supplies sample data except the dispatcher's interactive menu.

Only folders 02, 03 and 04 need a JDBC driver. Create a `lib` folder at the repository root and put [h2-2.3.232.jar from Maven Central](https://repo.maven.apache.org/maven2/com/h2database/h2/2.3.232/h2-2.3.232.jar) inside it. VS Code reads the JAR from that folder. The driver connects each program to its own in-memory H2 database, which closes when the program finishes. No server or password is needed.

## Run from a terminal

From the repository root, for example, run the stream exercise with

```sh
javac 06-streams/ScoreReport.java
java -cp 06-streams ScoreReport
```

For a JDBC exercise on Windows, include the JAR when running the program.

```sh
javac 03-statements/WorkshopBookings.java
java -cp "03-statements;lib/*" WorkshopBookings
```

On macOS or Linux use `"03-statements:lib/*"` for the classpath.

The marks register accepts a simple CSV with the header `roll,marks` and two integer fields per row. A score of 40 passes. The first valid entry for each positive roll number is kept. To try your own data, pass an existing input file and a new output filename. With no arguments the program makes a small example in a temporary folder.

```sh
javac 09-csv/MarksRegister.java
java -cp 09-csv MarksRegister
java -cp 09-csv MarksRegister marks.csv results.csv
```

## Guided project

The [project notes](10-food-dispatcher/README.md) cover planning, the order model, CSV storage, testing and viva questions. The following commands run a short demo and the automated tests without changing saved orders.

```sh
cd 10-food-dispatcher
javac FoodDispatcher.java DispatcherTest.java
java FoodDispatcher --demo
java DispatcherTest
```

The demo finishes with three orders, one served and two waiting. Run `java FoodDispatcher` in the same folder to take orders yourself.
