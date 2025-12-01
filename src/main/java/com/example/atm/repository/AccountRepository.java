package com.example.atm.repository;

import com.example.atm.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Account entity.
 * Provides data access operations for bank accounts.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    /**
     * Find an account by its account number.
     *
     * @param accountNumber the account number to search for
     * @return an Optional containing the account if found, empty otherwise
     */
    Optional<Account> findByAccountNumber(String accountNumber);
}
