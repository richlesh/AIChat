#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use std::sync::atomic::AtomicIsize;
use std::sync::atomic::{Ordering};

static Account_ACCOUNT_COUNT:AtomicIsize = AtomicIsize::new(0);
const Account_MINIMUM_DEPOSIT:f64 = 1.0f64;

struct Account {
	owner:String,
	balance:f64,

}
impl Account {
	fn new(owner:&str, opening_balance:f64) -> Account {
		let owner:String = owner.to_string();
		let mut balance:f64 = opening_balance;
		Account_ACCOUNT_COUNT.fetch_add(1, Ordering::Relaxed);
		Account {
			balance: balance,
			owner: owner,
		}
	}
	fn get_owner(&mut self) -> String {
		return self.owner.clone();
	}
	fn get_balance(&mut self) -> f64 {
		return self.balance;
	}
	fn deposit(&mut self, amount:f64) -> () {
		if amount >= Account_MINIMUM_DEPOSIT {
			self.balance = self.balance + amount;
		}
	}
	fn to_string(&mut self) -> String {
		return self.owner.clone() + ": " + &format!("{0:.2}", self.balance);
	}
	pub fn get_account_count() -> isize {
		return Account_ACCOUNT_COUNT.load(Ordering::Relaxed);
	}
	pub fn get_minimum_deposit() -> f64 {
		return Account_MINIMUM_DEPOSIT;
	}
}

fn main() {
	let mut first:Account = Account::new("Alice", 100.0f64);
	let mut second:Account = Account::new("Bob", 25.5f64);

	first.deposit(50.0f64);
	second.deposit(0.25f64);
	println!("{}", first.to_string());
	println!("{}", second.to_string());
	println!("Owner of first: {}", first.get_owner());
	println!("Accounts opened: {}", Account::get_account_count());
	println!("Minimum deposit: {}", format!("{0:.2}", Account::get_minimum_deposit()));
}

