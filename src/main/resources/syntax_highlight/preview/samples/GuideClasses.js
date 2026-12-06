#!/usr/bin/env node;
const Utils = require('./Utils');

class Account {
	#owner;
	#balance;
	static #ACCOUNT_COUNT = 0;

	static MINIMUM_DEPOSIT = 1.0;

	constructor(owner, openingBalance) {
		this.#owner = owner;
		this.#balance = openingBalance;
		Account.#ACCOUNT_COUNT = Account.#ACCOUNT_COUNT + 1;
	}

	getOwner() {
		return this.#owner;
	}

	getBalance() {
		return this.#balance;
	}

	deposit(amount) {
		if (amount >= Account.MINIMUM_DEPOSIT) {
			this.#balance = this.#balance + amount;
		}
	}

	toString() {
		return [this.#owner, ": ", Utils.format("{0:.2f}", this.#balance)].join('');
	}

	static getAccountCount() {
		return Account.#ACCOUNT_COUNT;
	}

	static getMinimumDeposit() {
		return Account.MINIMUM_DEPOSIT;
	}
}

const main = async () => {
	let first = new Account("Alice", 100.0);
	let second = new Account("Bob", 25.5);

	first.deposit(50.0);
	second.deposit(0.25);
	process.stdout.write(first.toString() + '\n');
	process.stdout.write(second.toString() + '\n');
	process.stdout.write(["Owner of first: ", first.getOwner()].join('') + '\n');
	process.stdout.write(["Accounts opened: ", Account.getAccountCount()].join('') + '\n');
	process.stdout.write(["Minimum deposit: ", Utils.format("{0:.2f}", Account.getMinimumDeposit())].join('') + '\n');
	process.exit(0);
}
main().catch( e => { console.error(e) } );

