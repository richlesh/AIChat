#!/usr/bin/env perl
use utf8;
use Utils;
use strict;
use warnings;

package Account {
	our $ACCOUNT_COUNT = 0;

	our $MINIMUM_DEPOSIT = 1.0;

	sub new {
		my $class = shift @_;
		my $self = {};
		my $owner = shift @_;
		my $opening_balance = shift @_;

		$self->{'owner'} = $owner;
		$self->{'balance'} = $opening_balance;
		$Account::ACCOUNT_COUNT = $Account::ACCOUNT_COUNT + 1;
		bless $self, $class;
		return $self;
	}

	sub get_owner {
		my ($self) = @_;
		return $self->{'owner'};
	}

	sub get_balance {
		my ($self) = @_;
		return $self->{'balance'};
	}

	sub deposit {
		my ($self, $amount) = @_;
		if ($amount >= $Account::MINIMUM_DEPOSIT) {
			$self->{'balance'} = $self->{'balance'} + $amount;
		}
	}

	sub to_string {
		my ($self) = @_;
		return $self->{'owner'} . ": " . Utils::messageFormat("\{0:.2f\}", $self->{'balance'});
	}

	sub get_account_count {
		return $Account::ACCOUNT_COUNT;
	}

	sub get_minimum_deposit {
		return $Account::MINIMUM_DEPOSIT;
	}
}

MAIN:
{
	my $first = new Account("Alice", 100.0);
	my $second = new Account("Bob", 25.5);

	$first->deposit(50.0);
	$second->deposit(0.25);
	print $first->to_string(), "\n";
	print $second->to_string(), "\n";
	print "Owner of first: ", $first->get_owner(), "\n";
	print "Accounts opened: ", Account::get_account_count(), "\n";
	print "Minimum deposit: ", Utils::messageFormat("\{0:.2f\}", Account::get_minimum_deposit()), "\n";
}

