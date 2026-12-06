import Foundation

class Account {
	private var owner:String
	private var balance:Double
	private static var accountCount:Int = 0

	public static let minimumDeposit:Double = 1.0

	public init(_ owner:String, _ openingBalance:Double) {
		self.owner = owner
		self.balance = openingBalance
		Account.accountCount = Account.accountCount + 1
	}

	public func getOwner() -> String {
		return self.owner
	}

	public func getBalance() -> Double {
		return self.balance
	}

	public func deposit(_ amount:Double) -> Void {
		if amount >= Account.minimumDeposit {
			self.balance = self.balance + amount
		}
	}

	public func toString() -> String {
		return self.owner + ": " + Utils.format("{0:.2f}", self.balance)
	}

	public static func getAccountCount() -> Int {
		return Account.accountCount
	}

	public static func getMinimumDeposit() -> Double {
		return Account.minimumDeposit
	}
}

@main struct App {
	static func main() {
		var first:Account = Account("Alice", 100.0)
		var second:Account = Account("Bob", 25.5)

		first.deposit(50.0)
		second.deposit(0.25)
		print(first.toString())
		print(second.toString())
		print("Owner of first: " + first.getOwner())
		print("Accounts opened: " + String(Account.getAccountCount()))
		print("Minimum deposit: " + Utils.format("{0:.2f}", Account.getMinimumDeposit()))
		exit(EXIT_SUCCESS)
	}
}

