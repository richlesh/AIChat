#!/usr/bin/env python3;
import Utils

class Account :
	ACCOUNT_COUNT = 0

	MINIMUM_DEPOSIT = 1.0

	def __init__(self, owner, opening_balance) :
		self.owner = owner
		self.balance = opening_balance
		Account.ACCOUNT_COUNT = Account.ACCOUNT_COUNT + 1

	def get_owner(self) :
		return self.owner

	def get_balance(self) :
		return self.balance

	def deposit(self, amount) :
		if (amount >= Account.MINIMUM_DEPOSIT) :
			self.balance = self.balance + amount

	def to_string(self) :
		return self.owner + ": " + "{0:.2f}".format(self.balance)

	def get_account_count() :
		return Account.ACCOUNT_COUNT

	def get_minimum_deposit() :
		return Account.MINIMUM_DEPOSIT

# Begin Main
first = Account("Alice", 100.0)
second = Account("Bob", 25.5)

first.deposit(50.0)
second.deposit(0.25)
print(first.to_string())
print(second.to_string())
print("Owner of first: " + first.get_owner())
print("Accounts opened: " + str(Account.get_account_count()))
print("Minimum deposit: " + "{0:.2f}".format(Account.get_minimum_deposit()))

