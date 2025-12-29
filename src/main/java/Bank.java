import java.time.LocalDateTime;
import java.util.ArrayList;

public class Bank {
    ArrayList<Customer> customers;
    ArrayList<Account> accounts;
    ArrayList<Transaction> transactions;

    public Bank() {
        customers = new ArrayList<>();
        accounts = new ArrayList<>();
        transactions = new ArrayList<>();
    }

    public Customer createCustomer(String fullName) {
        Customer customer = new Customer(customers.size(), fullName);
        customers.add(customer);
        return customer;
    }

    public Account openDebitAccount(Customer owner) {
        if (findCustomer(owner.getId()) != null) {
            Account debitAccount = new DebitAccount(Integer.toString(accounts.size()), owner);
            accounts.add(debitAccount);
            return debitAccount;
        }
        return null;
    }

    public Account openCreditAccount(Customer owner, double creditLimit) {
        if (owner != null && findCustomer(owner.getId()) != null) {
            Account creditAccount = new CreditAccount(Integer.toString(accounts.size()), creditLimit, owner);
            accounts.add(creditAccount);
            return creditAccount;
        }
        return null;
    }

    public Account findAccount(String accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber().equals(accountNumber)) return account;
        }
        return null;
    }

    public Customer findCustomer(int id) {
        for (Customer customer : customers) {
            if (customer.getId() == id) return customer;
        }
        return null;
    }

    public boolean deposit(String accountNumber, double amount) {
        Account account = findAccount(accountNumber);
        if (account != null) {
            account.deposit(amount);
            transactions.add(new Transaction(types.DEPOSIT, amount, accountNumber, null, LocalDateTime.now(), true, "OK"));
            return true;
        }
        transactions.add(new Transaction(types.DEPOSIT, amount, accountNumber, null, LocalDateTime.now(), false, "Аккаунта не существует"));
        return false;
    }

    public boolean withdraw(String accountNumber, double amount) {
        Account account = findAccount(accountNumber);
        if (account != null) {
            if (account.withdraw(amount)) {
                transactions.add(new Transaction(types.WITHDRAW, amount, accountNumber, null, LocalDateTime.now(), true, "OK"));
                return true;
            } else {
                transactions.add(new Transaction(types.WITHDRAW, amount, accountNumber, null, LocalDateTime.now(), false, "Недостаточно средств"));
            }
        }
        transactions.add(new Transaction(types.WITHDRAW, amount, accountNumber, null, LocalDateTime.now(), false, "аккаунта не существует"));
        return false;
    }

    public boolean transfer(String from, String to, double amount) {
        if (from == null || to == null) {
            if (from == null) transactions.add(new Transaction(types.TRANSFER, amount, from, to, LocalDateTime.now(), false, "Аккаунт from не существует"));
            if (to == null) transactions.add(new Transaction(types.TRANSFER, amount, from, to, LocalDateTime.now(), false, "Аккаунт to не существует"));
            return false;
        }
        Account accountFrom = findAccount(from);
        Account accountTo = findAccount(to);
        if (accountTo != null && accountFrom != null) {
            if (accountFrom.transfer(accountTo, amount)) {
                transactions.add(new Transaction(types.TRANSFER, amount, from, to, LocalDateTime.now(), true, "OK"));
                return true;
            }
        } else  {
            if (accountTo == null) transactions.add(new Transaction(types.TRANSFER, amount, from, to, LocalDateTime.now(), false, "Аккаунт to не существует"));
            else transactions.add(new Transaction(types.TRANSFER, amount, from, to, LocalDateTime.now(), false, "Аккаунт from не существует"));
        }
        transactions.add(new Transaction(types.TRANSFER, amount, from, to, LocalDateTime.now(), false, "Недостаточно средств"));
        return false;
    }

    public void printCustomerAccounts(int customerId) {
        String accountType = "";
        for (Account account : accounts) {
            if (account.getOwner().getId() == customerId) {
                if (account instanceof DebitAccount) {accountType = "Debit";}
                else if (account instanceof CreditAccount) {accountType = "Credit";}
                System.out.println("Имя владельца: " + account.getOwner().getFullName() + " тип аккаунта: " + accountType + " баланс: " + account.getBalance());
            }
        }
    }

    public void printTransactions() {
        for (Transaction transaction : transactions) {
            System.out.println(transaction.toString());
        }
    }

    public void printReport() {
        int creditAccounts = 0, debitAccounts = 0;
        int creditBalance = 0, debitBalance = 0;
        int errorOperation = 0, successOperation = 0;
        for (Account account : accounts) {
            if (account instanceof CreditAccount) {
                creditAccounts++;
                creditBalance += account.getBalance();
            }
            if (account instanceof DebitAccount) {
                debitAccounts++;
                debitBalance += account.getBalance();
            }
        }
        for (Transaction transaction : transactions) {
            if (transaction.isSuccess()) successOperation ++;
            else errorOperation++;
        }
        System.out.println("Кол-во аккаунтов\nКредитные: " + creditAccounts + "\nДебитовые: " + debitAccounts);
        System.out.println("Балансы\nКредитные: " + creditBalance + "\nДебитовые: " + debitBalance);
        System.out.println("Кол-во операций\nУспешные: " + successOperation + "\nНеуспешные: " + errorOperation);
    }
}