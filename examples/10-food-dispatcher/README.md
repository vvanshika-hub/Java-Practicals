# Smart Restaurant Food Dispatcher

A cafe has two counters. A cashier takes orders, and each counter serves its own oldest waiting order. Sandwiches and hot coffee go to the kitchen. Lemonade and cold coffee go to the drinks counter.

## Run

Open a terminal in this folder with JDK 8 or later.

```sh
javac FoodDispatcher.java DispatcherTest.java
java FoodDispatcher --demo
java DispatcherTest
java FoodDispatcher
```

The demo and tests use separate temporary folders. In interactive mode, choose **1** to add one menu item with a quantity of 1 to 20. Choose **2** to see both queues, **3** or **4** to serve an order, **5** for totals and **0** to exit.

## Project stages

| Lectures | Work |
| --- | --- |
| 55–56 | Define the cashier and counter tasks. Use a menu with fixed stations and give each order an ID, item, quantity and status. Start with placing an order and viewing its station. |
| 57–58 | Keep orders in an `ArrayList`, build the two FIFO queues, save changes in a CSV file and use streams for the report. |
| 59–60 | Check input, reopen saved orders, test invalid data and verify the order in which each counter serves customers. |

## How the data moves

1. The cashier picks an `Item`. Its station is fixed, so the cashier never has to type a counter name.
2. The program saves each change to `dispatcher-orders.csv` in the working directory. A row such as `1,HOT_COFFEE,2,WAITING` represents one order for two coffees.
3. The program scans orders in arrival order and puts each station's waiting orders into an `ArrayDeque`. Serving changes the first matching order to `SERVED`. The order stays in the list for reporting.
4. On restart the program checks the header, consecutive IDs, menu items, quantities and status values. If a row is invalid, it stops before saving anything.

## Checks and viva

The demo places two hot coffees, one lemonade and three sandwiches, then serves the first kitchen order. After reopening, the kitchen has order 3 and drinks has order 2. The report should read `Orders: 3 | Served: 1 | Waiting: 2 | Items ordered: 6`.

`DispatcherTest` checks empty queues, quantity limits, routing, service order, saved totals, the next ID and invalid CSV input. A successful run prints `All dispatcher tests passed.`

**Why can order 3 be served before order 2?** Each counter has its own queue. The kitchen can prepare the sandwich while the lemonade is still waiting.

**Why rebuild the queues?** The order list is the one saved record of both waiting and served orders. Rebuilding keeps the queues consistent after a restart. Scanning the list and rewriting the file take longer as the list grows, so this version is intended for one small cafe running one copy at a time.
