package com.javatraining.weekone.wallet.repository;

import com.javatraining.weekone.wallet.entity.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    Page<WalletTransaction> findByWallet_WalletNumber(String walletNumber, Pageable pageable);
}
