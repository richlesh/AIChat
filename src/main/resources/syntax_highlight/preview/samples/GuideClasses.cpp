#undef NDEBUG

#include "Utils.hpp"
#include <format>
#include <iostream>
#include <memory>
#include <string>

using namespace Utils;
using namespace std;

class Account {
private:
	string owner;
	double balance;
	static int ACCOUNT_COUNT;

public:
	static double const MINIMUM_DEPOSIT;

	Account(string owner, double opening_balance) noexcept {
		this->owner = owner;
		this->balance = opening_balance;
		Account::ACCOUNT_COUNT = Account::ACCOUNT_COUNT + 1;
	}

	string get_owner() noexcept {
		return this->owner;
	}

	double get_balance() noexcept {
		return this->balance;
	}

	void deposit(double amount) noexcept {
		if (amount >= Account::MINIMUM_DEPOSIT) {
			this->balance = this->balance + amount;
		}
	}

	string to_string() noexcept {
		return this->owner + string(": ") + format("{0:.2f}", this->balance);
	}

	static int get_account_count() noexcept {
		return Account::ACCOUNT_COUNT;
	}

	static double get_minimum_deposit() noexcept {
		return Account::MINIMUM_DEPOSIT;
	}
};
int Account::ACCOUNT_COUNT = 0;
const double Account::MINIMUM_DEPOSIT = 1.0;

int main(int argc, char **argv) {
	shared_ptr<Account> first(new Account("Alice", 100.0));
	shared_ptr<Account> second(new Account("Bob", 25.5));

	first->deposit(50.0);
	second->deposit(0.25);
	cout << first->to_string() << endl;
	cout << second->to_string() << endl;
	cout << "Owner of first: " << first->get_owner() << endl;
	cout << "Accounts opened: " << Account::get_account_count() << endl;
	cout << "Minimum deposit: " << format("{0:.2f}", Account::get_minimum_deposit()) << endl;
	return 0;
}

