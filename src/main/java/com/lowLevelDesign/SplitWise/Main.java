package com.lowLevelDesign.SplitWise;
import java.util.*;

/* ===========================
   ENUM
=========================== */

enum ExpenseType {
    EQUAL,
    EXACT,
    PERCENT
}

/* ===========================
   USER
=========================== */

class User {
    private final String id;
    private final String name;

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}

/* ===========================
   SPLIT (Strategy Pattern)
=========================== */

abstract class Split {
    protected User user;
    protected double amount;

    public Split(User user) {
        this.user = user;
    }

    public User getUser() { return user; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}

class EqualSplit extends Split {
    public EqualSplit(User user) {
        super(user);
    }
}

class ExactSplit extends Split {
    public ExactSplit(User user, double amount) {
        super(user);
        this.amount = amount;
    }
}

class PercentSplit extends Split {
    private final double percent;

    public PercentSplit(User user, double percent) {
        super(user);
        this.percent = percent;
    }

    public double getPercent() {
        return percent;
    }
}

/* ===========================
   EXPENSE
=========================== */

class Expense {
    private final double amount;
    private final User paidBy;
    private final List<Split> splits;
    private final ExpenseType type;

    public Expense(double amount, User paidBy,
                   ExpenseType type, List<Split> splits) {
        this.amount = amount;
        this.paidBy = paidBy;
        this.type = type;
        this.splits = splits;
    }

    public double getAmount() { return amount; }
    public User getPaidBy() { return paidBy; }
    public List<Split> getSplits() { return splits; }
    public ExpenseType getType() { return type; }
}

/* ===========================
   BALANCE SHEET
=========================== */

class BalanceSheet {

    // net balance per user
    private final Map<User, Double> netBalance = new HashMap<>();

    public void updateBalance(User paidBy, List<Split> splits) {

        for (Split split : splits) {
            User user = split.getUser();
            double amount = split.getAmount();

            if (user == paidBy) continue;

            netBalance.put(user,
                    netBalance.getOrDefault(user, 0.0) - amount);

            netBalance.put(paidBy,
                    netBalance.getOrDefault(paidBy, 0.0) + amount);
        }
    }

    public void printRawBalances() {
        System.out.println("\n--- Raw Balances ---");
        for (User user : netBalance.keySet()) {
            System.out.println(user + " : " + netBalance.get(user));
        }
    }

    public Map<User, Double> getNetBalance() {
        return netBalance;
    }
}

/* ===========================
   EXPENSE SERVICE
=========================== */

class ExpenseService {

    private final BalanceSheet balanceSheet;

    public ExpenseService(BalanceSheet balanceSheet) {
        this.balanceSheet = balanceSheet;
    }

    public void addExpense(Expense expense) {

        switch (expense.getType()) {

            case EQUAL:
                splitEqual(expense);
                break;

            case EXACT:
                validateExact(expense);
                break;

            case PERCENT:
                splitPercent(expense);
                break;
        }

        balanceSheet.updateBalance(
                expense.getPaidBy(),
                expense.getSplits()
        );
    }

    private void splitEqual(Expense expense) {
        double amount = expense.getAmount();
        int n = expense.getSplits().size();
        double share = amount / n;

        for (Split split : expense.getSplits()) {
            split.setAmount(share);
        }
    }

    private void validateExact(Expense expense) {
        double total = 0;
        for (Split split : expense.getSplits()) {
            total += split.getAmount();
        }
        if (Math.abs(total - expense.getAmount()) > 0.001) {
            throw new RuntimeException("Exact split mismatch");
        }
    }

    private void splitPercent(Expense expense) {
        double totalPercent = 0;

        for (Split split : expense.getSplits()) {
            PercentSplit ps = (PercentSplit) split;
            totalPercent += ps.getPercent();
        }

        if (Math.abs(totalPercent - 100) > 0.001) {
            throw new RuntimeException("Percent total not 100");
        }

        for (Split split : expense.getSplits()) {
            PercentSplit ps = (PercentSplit) split;
            split.setAmount(
                    expense.getAmount() * ps.getPercent() / 100.0
            );
        }
    }
}

/* ===========================
   DEBT SIMPLIFIER
=========================== */

class DebtSimplifier {

    public static void simplify(Map<User, Double> balance) {

        PriorityQueue<Map.Entry<User, Double>> creditors =
                new PriorityQueue<>((a, b) ->
                        Double.compare(b.getValue(), a.getValue()));

        PriorityQueue<Map.Entry<User, Double>> debtors =
                new PriorityQueue<>(Comparator.comparingDouble(Map.Entry::getValue));

        for (Map.Entry<User, Double> entry : balance.entrySet()) {
            if (entry.getValue() > 0) {
                creditors.add(entry);
            } else if (entry.getValue() < 0) {
                debtors.add(entry);
            }
        }

        System.out.println("\n--- Simplified Transactions ---");

        while (!creditors.isEmpty() && !debtors.isEmpty()) {

            Map.Entry<User, Double> creditor = creditors.poll();
            Map.Entry<User, Double> debtor = debtors.poll();

            double settleAmount =
                    Math.min(creditor.getValue(), -debtor.getValue());

            System.out.println(debtor.getKey() + " pays "
                    + creditor.getKey() + " : " + settleAmount);

            creditor.setValue(creditor.getValue() - settleAmount);
            debtor.setValue(debtor.getValue() + settleAmount);

            if (creditor.getValue() > 0) creditors.add(creditor);
            if (debtor.getValue() < 0) debtors.add(debtor);
        }
    }
}

/* ===========================
   MAIN
=========================== */

public class Main {

    public static void main(String[] args) {

        User A = new User("1", "A");
        User B = new User("2", "B");
        User C = new User("3", "C");

        BalanceSheet balanceSheet = new BalanceSheet();
        ExpenseService expenseService = new ExpenseService(balanceSheet);

        // A pays 300 for A, B, C
        Expense e1 = new Expense(
                300,
                A,
                ExpenseType.EQUAL,
                Arrays.asList(
                        new EqualSplit(A),
                        new EqualSplit(B),
                        new EqualSplit(C)
                )
        );

        expenseService.addExpense(e1);

        balanceSheet.printRawBalances();

        // simplify debts
        DebtSimplifier.simplify(balanceSheet.getNetBalance());
    }
}

// GROUP
//=========================== */

class Group {
    private final String id;
    private final String name;
    private final List<User> members;
    private final BalanceSheet balanceSheet;

    public Group(String id, String name) {
        this.id = id;
        this.name = name;
        this.members = new ArrayList<>();
        this.balanceSheet = new BalanceSheet();
    }

    public void addMember(User user) {
        members.add(user);
    }

    public List<User> getMembers() { return members; }
    public BalanceSheet getBalanceSheet() { return balanceSheet; }

    @Override
    public String toString() {
        return name;
    }
}

/* ===========================
   EXPENSE SERVICE
=========================== */

//class ExpenseService {
//
//    public void addExpense(Group group, Expense expense) {
//
//        validateAndSplit(expense);
//
//        group.getBalanceSheet()
//                .updateBalance(expense.getPaidBy(), expense.getSplits());
//    }
//
//    private void validateAndSplit(Expense expense) {
//
//        switch (expense.getType()) {
//
//            case EQUAL:
//                double equalShare =
//                        expense.getAmount() / expense.getSplits().size();
//
//                for (Split s : expense.getSplits()) {
//                    s.setAmount(equalShare);
//                }
//                break;
//
//            case EXACT:
//                double total = 0;
//                for (Split s : expense.getSplits()) {
//                    total += s.getAmount();
//                }
//                if (Math.abs(total - expense.getAmount()) > 0.001) {
//                    throw new RuntimeException("Exact split mismatch");
//                }
//                break;
//
//            case PERCENT:
//                double percentTotal = 0;
//                for (Split s : expense.getSplits()) {
//                    PercentSplit ps = (PercentSplit) s;
//                    percentTotal += ps.getPercent();
//                }
//                if (Math.abs(percentTotal - 100) > 0.001) {
//                    throw new RuntimeException("Percent not 100");
//                }
//
//                for (Split s : expense.getSplits()) {
//                    PercentSplit ps = (PercentSplit) s;
//                    s.setAmount(
//                            expense.getAmount() * ps.getPercent() / 100
//                    );
//                }
//                break;
//        }
//    }
//}

