# Java practicals 01–20

The [20 numbered practicals](practicals/) each have their own Java file and `main()` method. All 20 save a short result in MySQL through [LabDb.java](support/LabDb.java). Practicals 10-16 also use MySQL for the exercises themselves.

## Run in VS Code on Windows

1. Install JDK 17 or later and start MySQL Server.
2. Open the repository folder in VS Code. Create a `lib` folder at the root and save [MySQL Connector/J from Maven Central](https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar) as `lib/mysql-connector-j-9.7.0.jar`.
3. The default connection uses `root` at `localhost:3306`. The account needs permission to create and use the `java_practicals` database and its tables. To use another account, set `MYSQL_USER`. Enter your MySQL password at the terminal prompt or set `MYSQL_PASSWORD` locally. Keep credentials out of source files.
4. Open a PowerShell terminal at the repository root. Run one practical by number or run all 20.

```powershell
.\run.ps1 7
.\run.ps1 all
```

You can also open a numbered file in VS Code with the Java Extension Pack and click **Run** above `main()`. Practicals 11 and 13 accept keyboard input when run individually. The full run passes `--demo` to both so they use sample data. Practical 13 keeps interactive entries in `p13_students` and uses a temporary table during the demo.

## Practical index

| File | Exercise |
| --- | --- |
| [01](practicals/Practical01.java) | Search, edit, remove and sort student records using a list, map and set. |
| [02](practicals/Practical02.java) | Compare a Thread subclass with a Runnable task. |
| [03](practicals/Practical03.java) | Use sleep, join and interrupt to cancel a payment reminder. |
| [04](practicals/Practical04.java) | Check thread states, priority and daemon status. |
| [05](practicals/Practical05.java) | Protect a shared counter with a synchronized method. |
| [06](practicals/Practical06.java) | Use a synchronized block to keep each print job together. |
| [07](practicals/Practical07.java) | Coordinate a cook and a server with a bounded order queue. |
| [08](practicals/Practical08.java) | Process tickets with a fixed thread pool. |
| [09](practicals/Practical09.java) | Collect task results with Future and schedule a delayed task. |
| [10](practicals/Practical10.java) | Connect with JDBC and join student and course records. |
| [11](practicals/Practical11.java) | Enter a student, update marks, display records and delete a row. |
| [12](practicals/Practical12.java) | Bind values to prepared statements for insert, update and search. |
| [13](practicals/Practical13.java) | Manage student records through an interactive menu. |
| [14](practicals/Practical14.java) | Read ResultSet rows into a list of Java objects. |
| [15](practicals/Practical15.java) | Inspect the MySQL driver and result column names and types. |
| [16](practicals/Practical16.java) | Commit a transfer and roll back a failed transfer. |
| [17](practicals/Practical17.java) | Sort employees and filter salaries using lambdas and functional interfaces. |
| [18](practicals/Practical18.java) | Rank scores with streams and compare reduce with a loop. |
| [19](practicals/Practical19.java) | Group students by department, separate pass and fail lists and summarise marks. |
| [20](practicals/Practical20.java) | Use generics, validate CSV records, update one student and export the results. |

## Check the results

In MySQL Workbench, run this query to see the most recent results.

```sql
SELECT practical_no, summary, run_at
FROM java_practicals.practical_results
ORDER BY run_id DESC
LIMIT 20;
```

- **16** transfers Rs. 500 between two sample accounts. The next transfer fails because account 99 is missing. Both balances should stay at 4500 and 3500 after the rollback.
- **20** skips an invalid row and updates student 2 from 92 to 95. The program prints the path to `updated_students.csv` in a new temporary folder.

## Earlier examples

The [original examples](examples/) include the [Smart Restaurant Food Dispatcher](examples/10-food-dispatcher/). The college database, workshop bookings and library books examples now use MySQL too.
