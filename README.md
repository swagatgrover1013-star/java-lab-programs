# Java Programming Lab – 20 Experiments

A complete set of 20 Java lab programs covering **Collections, Multithreading, Synchronization, the Executor framework, JDBC, Lambda expressions, the Stream API, Generics and File Handling**.

Every program is a single, self-contained file that runs as is. The recorded output of every program is included, and so is a full lab record (aim, theory, code, output, observations, result).

📄 **Lab record:** [Java_Lab_Record.pdf](Java_Lab_Record.pdf) · 🗂 **Programs:** [`src/`](src/) · 🖥 **Outputs:** [`output/`](output/)

## Experiments

| No. | Experiment | Key concepts | Program |
|----|----|----|----|
| 1 | Collections – Integrated Record Manager | `ArrayList`, `HashSet`, `HashMap`, `Comparator` | [Exp01](src/Exp01_RecordManager.java) |
| 2 | Creating Threads | `extends Thread`, `implements Runnable`, `start()` vs `run()` | [Exp02](src/Exp02_ThreadAndRunnable.java) |
| 3 | Thread Control | `sleep()`, `join()`, `join(timeout)`, `interrupt()` | [Exp03](src/Exp03_ThreadControl.java) |
| 4 | Thread Lifecycle | all 6 `Thread.State`s, daemon threads, priorities | [Exp04](src/Exp04_ThreadLifecycle.java) |
| 5 | Race Condition & Synchronization | lost updates, `synchronized` methods | [Exp05](src/Exp05_RaceCondition.java) |
| 6 | Synchronized Block vs Method | fine-grained locking, separate locks (~8× faster) | [Exp06](src/Exp06_SynchronizedBlock.java) |
| 7 | Producer–Consumer | bounded buffer with `wait()`, `notify()`, `notifyAll()` | [Exp07](src/Exp07_ProducerConsumer.java) |
| 8 | Thread Pool | `ExecutorService`, `shutdown()`, `awaitTermination()` | [Exp08](src/Exp08_ThreadPool.java) |
| 9 | Callable, Future & Scheduling | `Callable`, `Future.get()`, `invokeAll`, `ScheduledExecutorService` | [Exp09](src/Exp09_CallableFuture.java) |
| 10 | JDBC Basics | `DriverManager`, `Statement`, `ResultSet`, try-with-resources | [Exp10](src/Exp10_JdbcBasics.java) |
| 11 | executeQuery / executeUpdate | user input, affected-row counts | [Exp11](src/Exp11_ExecuteQueryUpdate.java) |
| 12 | PreparedStatement | parameterised SQL, **SQL injection demo** | [Exp12](src/Exp12_PreparedStatement.java) |
| 13 | Menu-Driven CRUD App | Add / Display / Search / Update / Delete employees | [Exp13](src/Exp13_MenuCrud.java) |
| 14 | ResultSet → Object Mapping | typed getters, row mapper, `ArrayList<Student>` | [Exp14](src/Exp14_ResultSetMapping.java) |
| 15 | Metadata | `ResultSetMetaData`, `DatabaseMetaData`, generic table printer | [Exp15](src/Exp15_Metadata.java) |
| 16 | Transactions | `commit()`, `rollback()`, SQL state & error codes | [Exp16](src/Exp16_Transactions.java) |
| 17 | Lambdas & Functional Interfaces | `Predicate`, `Function`, `Consumer`, `Supplier`, method references | [Exp17](src/Exp17_LambdaFunctional.java) |
| 18 | Stream Operations | filter/map/sorted/distinct/limit/skip, reduce, laziness, stream vs loop | [Exp18](src/Exp18_StreamOperations.java) |
| 19 | Collectors Analytics | `groupingBy`, `partitioningBy`, `counting`, `summarizingDouble` | [Exp19](src/Exp19_CollectorsAnalytics.java) |
| 20 | Generics & File Handling | `Box<T>`, `Repository<T>`, CSV validation, `BufferedReader/Writer` | [Exp20](src/Exp20_GenericsFileHandling.java) |

## Highlights
- **Race condition, shown and fixed:** the unsynchronized bank account gives a wrong balance on every run, and the synchronized one is always correct.
- **SQL injection demo:** `nobody' OR '1'='1` leaks every row through string concatenation and returns 0 rows through `PreparedStatement`.
- **Atomic transfers:** failed transfers roll back fully, so the total money stays the same in every case.
- **Lock granularity:** synchronized blocks with separate locks run about 8× faster than synchronized methods, with the same correct result.
- **Input validation:** the CSV reader reports and skips bad lines (non-numeric marks, duplicates, empty names, out-of-range values) instead of crashing.

## How to run
Requirements: **JDK 17+** (tested on JDK 21). No database server is needed. The JDBC experiments use the embedded [H2 database](https://www.h2database.com) (`lib/h2.jar`), which creates its file in `data/`.

```bat
:: Windows – compile and run everything
run.bat

:: run a single experiment, e.g. Experiment 7
run.bat 07
```

Or run the commands yourself:

```bash
javac -d out -cp lib/h2.jar src/*.java
java -cp "out;lib/h2.jar" Exp01_RecordManager      # Windows
java -cp "out:lib/h2.jar" Exp01_RecordManager      # macOS / Linux
```

Notes
- Run Experiment 10 before 11, because 10 creates the `Student` table.
- Experiments 11 and 13 read from the keyboard. Sample inputs are in [`input/`](input/), e.g. `java -cp "out;lib/h2.jar" Exp13_MenuCrud < input/exp13_input.txt`.
- Thread output (Experiments 2–9) appears in a different order on each run. That's expected.

## Project structure
```
src/        20 programs (Exp01 … Exp20)
output/     recorded output of every program
input/      sample keyboard input for Experiments 11 and 13
data/       students.csv used by Experiment 20
lib/        h2.jar – H2 database JDBC driver (MPL 2.0 / EPL 1.0)
run.bat     compile and run script
Java_Lab_Record.pdf / .docx   full lab record
```
