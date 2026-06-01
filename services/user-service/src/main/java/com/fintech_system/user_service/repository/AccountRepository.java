package com.fintech_system.user_service.repository;

import com.fintech_system.user_service.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface AccountRepository  extends JpaRepository<Account, UUID> {

    List<Account> findByUserUserId(UUID userId);

    Optional<Account> findByAccountNumber(String accountNumber);

    @Query("SELECT a FROM Account a WHERE a.user.userId = :userId AND a.status = 'ACTIVE'")
    List<Account> findActiveAccountsByUserId(@Param("userId") UUID userId);

    @Query("SELECT a FROM Account a WHERE a.status = 'FROZEN'")
    List<Account> findFrozenAccounts();

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Account a " +
            "WHERE a.user.userId = :userId AND a.accountId = :accountId")
    boolean userOwnsAccount(@Param("userId") UUID userId, @Param("accountId") UUID accountId);
}
