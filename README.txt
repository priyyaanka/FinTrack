FINTRACK - Personal Finance & Expense Manager (console-based Core Java)

HOW TO RUN (from this FinTrack folder)
  Windows / Linux / Mac:
    mkdir out
    javac -d out src/fintrack/*.java src/fintrack/*/*.java
    java -cp out fintrack.Main

  (On Windows PowerShell, if the wildcard fails, use:
    javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName )

Data is saved automatically in the "data" folder (data/transactions.txt and data/budget.txt)
and loaded again every time the program starts. Delete the data folder to start fresh.

FOLDER STRUCTURE
  model/      Category, Storable (interfaces); IncomeCategory, ExpenseCategory (enums);
              Transaction (abstract), Income, Expense, Budget, User
  exception/  InvalidInputException, TransactionNotFoundException
  service/    FinanceManager, Dashboard, AnalyticsManager, ReportGenerator,
              TransactionHistory, FileManager
  util/       InputHelper
  Main.java   menus only
