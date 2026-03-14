package com.javatraining.weekone.wallet.service;

import com.javatraining.weekone.exception.InsufficientBalanceException;
import com.javatraining.weekone.exception.ResourceNotFoundException;
import com.javatraining.weekone.wallet.entity.TransactionType;
import com.javatraining.weekone.wallet.entity.WalletAccount;
import com.javatraining.weekone.wallet.entity.WalletTransaction;
import com.javatraining.weekone.wallet.repository.WalletAccountRepository;
import com.javatraining.weekone.wallet.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Separate service so balance updates run in their own transaction when called from
 * WalletService (avoids self-invocation and gives each retry its own transaction boundary).
 */
@Service
public class WalletBalanceUpdateService {

    private final WalletAccountRepository walletAccountRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    public WalletBalanceUpdateService(
            WalletAccountRepository walletAccountRepository,
            WalletTransactionRepository walletTransactionRepository
    ) {
        this.walletAccountRepository = walletAccountRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public WalletAccount doUpdateBalance(
            String walletNumber,
            BigDecimal amountDelta,
            TransactionType type,
            String reference,
            boolean allowNegative
    ) {
        WalletAccount wallet = walletAccountRepository.findByWalletNumber(walletNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", walletNumber));
        BigDecimal newBalance = wallet.getBalance().add(amountDelta);
        if (!allowNegative && newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientBalanceException(walletNumber, wallet.getBalance(), amountDelta.abs());
        }
        wallet.setBalance(newBalance);
        wallet = walletAccountRepository.save(wallet);

        WalletTransaction log = new WalletTransaction(
                wallet,
                type,
                amountDelta.abs(),
                newBalance,
                OffsetDateTime.now(),
                reference != null ? reference : type.name()
        );
        walletTransactionRepository.save(log);
        return wallet;
    }
}
