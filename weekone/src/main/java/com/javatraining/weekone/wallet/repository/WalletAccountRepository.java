package com.javatraining.weekone.wallet.repository;

import com.javatraining.weekone.wallet.entity.WalletAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WalletAccountRepository extends JpaRepository<WalletAccount, Long> {

    Optional<WalletAccount> findByWalletNumber(String walletNumber);

    List<WalletAccount> findByOwner_UsernameOrderByWalletNumber(String username);
}
