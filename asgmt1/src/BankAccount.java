

import java.util.Calendar;

interface IBankAccount {

}

abstract class ABankAccount implements IBankAccount {
	double balance;
	int id;
	Customer customer;

	ABankAccount(double balance, int id, Customer customer) {
		this.balance = balance;
		this.id = id;
		this.customer = customer;
	}
}

abstract class ASavingsAccount extends ABankAccount {
	double interestRate;

	ASavingsAccount(double balance, int id, Customer customer, double interestRate) {
		super(balance, id, customer);

		this.interestRate = interestRate;
	}
}

class CheckingAccount extends ABankAccount {
	int minimumBalance;

	CheckingAccount(double balance, int id, Customer customer, int minimumBalance) {
		super(balance, id, customer);

		this.minimumBalance = minimumBalance;
	}
}

class SavingsAccount extends ASavingsAccount {
	SavingsAccount(double balance, int id, Customer customer, double interestRate) {
		super(balance, id, customer, interestRate);
	}
}

class CertificateDepositeAccount extends ASavingsAccount {
	Calendar.Builder maturityDate;

	CertificateDepositeAccount(double balance, int id, Customer customer, double interestRate,
			Calendar.Builder maturityDate) {
		super(balance, id, customer, interestRate);

		this.maturityDate = maturityDate;
	}
}

class Customer {
	String firstName;
	String lastName;

	Customer(String firstName, String lastName) {
		this.firstName = firstName;
		this.lastName = lastName;
	}
}

class ExamplesAccounts {
	IBankAccount earlgrey = new CheckingAccount(1250, 1729, new Customer("Earl", "Grey"), 500);
	IBankAccount imaflatt = new CertificateDepositeAccount(10123, 4104, new Customer("Ima", "Flatt"), 0.04,
			new Calendar.Builder().setDate(2005, 6, 1));
	IBankAccount anniproulx = new SavingsAccount(800, 2992, new Customer("Annie", "Proulx"), 0.035);
}
