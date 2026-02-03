Design and implement an In Memory Expense sharing application where users should be able to add expenses and split it among users. Ex - Splitwise

User should be able to add expense which could be divided equally.
Expose a function to get all the expense added by user.
Expose a function to get balance of a user [this should give final balance of user and simplified balance with each user].
Expose a function to get all the expense where the user is part of.
For interview we need only equal split to be implemented but solution should be extensible for other type of expense like unequal split or percentage split.

Entities

Expense - id,Amount,HashSet<String> Participants,AddedBy User,Time,PaidByUser,String title,SplitStrategy;
Equal Split implements SplitStrategy interface = split();
Expense service -
addExpense() - o(number of Participants)
get all the expense added by user- List<Expense> getExpenseAddedby(String user); - O(1)
get all the expense where the user is part of - List<Expense> getUserExpense(String userName);- O(1)

OweService
getBalance(String user);
qeuries like - A owes B - x amount. - O(1)
Simplify Debt.


ExpenseManagementDTO
Map<String(addedBy User),List<Expense>> expenseMap;
Map<String(user),List<ExpenseId>> partOfExpenseMap;
//Map<String(user),List<Pair<User,Amount>>> oweMap;
Map<String(Participant),Map<String,Integer>> oweMap;

ExpenseManagementSystem
ExpenseService
OweService

Concept extras - ...

Main
ExpenseManagementSystem.

Simplify Debt -

A owes B - 20
B owes C - 20

A owes C - 20

