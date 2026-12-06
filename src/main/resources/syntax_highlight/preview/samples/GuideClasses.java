import org.pureprogrammer.Utils;

public class GuideClasses {

	static class Account {
		private String owner;
		private double balance;
		private static int ACCOUNT_COUNT = 0;

		public static final double MINIMUM_DEPOSIT = 1.0;

		public Account(String owner, double openingBalance) {
			this.owner = owner;
			this.balance = openingBalance;
			Account.ACCOUNT_COUNT = Account.ACCOUNT_COUNT + 1;
		}

		public String getOwner() {
			return this.owner;
		}

		public double getBalance() {
			return this.balance;
		}

		public void deposit(double amount) {
			if (amount >= Account.MINIMUM_DEPOSIT) {
				this.balance = this.balance + amount;
			}
		}

		public String toString() {
			return Utils.join("", this.owner, ": ", Utils.format("{0:.2f}", this.balance));
		}

		public static int getAccountCount() {
			return Account.ACCOUNT_COUNT;
		}

		public static double getMinimumDeposit() {
			return Account.MINIMUM_DEPOSIT;
		}
	}

	public static void main(String[] args) {
		Account first = new Account("Alice", 100.0);
		Account second = new Account("Bob", 25.5);

		first.deposit(50.0);
		second.deposit(0.25);
		System.out.println(first.toString());
		System.out.println(second.toString());
		System.out.println(Utils.join("", "Owner of first: ", first.getOwner()));
		System.out.println(Utils.join("", "Accounts opened: ", Account.getAccountCount()));
		System.out.println(Utils.join("", "Minimum deposit: ", Utils.format("{0:.2f}", Account.getMinimumDeposit())));
	}
}

