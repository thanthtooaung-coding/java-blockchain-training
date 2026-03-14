package com.javatraining.weekone.wallet.service;

import com.javatraining.weekone.exception.BadRequestException;
import com.javatraining.weekone.exception.ResourceNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import com.javatraining.weekone.wallet.entity.TransactionType;
import com.javatraining.weekone.wallet.entity.WalletAccount;
import com.javatraining.weekone.wallet.entity.WalletTransaction;
import com.javatraining.weekone.wallet.repository.UserAccountRepository;
import com.javatraining.weekone.wallet.repository.WalletAccountRepository;
import com.javatraining.weekone.wallet.repository.WalletTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    private static final int OPTIMISTIC_LOCK_RETRIES = 3;

    private final WalletAccountRepository walletAccountRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final UserAccountRepository userAccountRepository;
    private final WalletBalanceUpdateService walletBalanceUpdateService;

    public WalletService(
            WalletAccountRepository walletAccountRepository,
            WalletTransactionRepository walletTransactionRepository,
            UserAccountRepository userAccountRepository,
            WalletBalanceUpdateService walletBalanceUpdateService
    ) {
        this.walletAccountRepository = walletAccountRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.userAccountRepository = userAccountRepository;
        this.walletBalanceUpdateService = walletBalanceUpdateService;
    }

    @Transactional
    public WalletAccount createWallet(String username, String walletNumber) {
        var owner = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
        if (walletAccountRepository.findByWalletNumber(walletNumber).isPresent()) {
            throw new BadRequestException("Wallet number already exists: " + walletNumber);
        }
        return walletAccountRepository.save(new WalletAccount(null, owner, walletNumber, BigDecimal.ZERO, null));
    }

    public List<WalletAccount> getWalletsByOwner(String username) {
        return walletAccountRepository.findByOwner_UsernameOrderByWalletNumber(username);
    }

    public WalletAccount getWalletByNumber(String walletNumber) {
        return walletAccountRepository.findByWalletNumber(walletNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", walletNumber));
    }

    public WalletAccount getWalletForUser(String walletNumber, String username) {
        WalletAccount wallet = getWalletByNumber(walletNumber);
        if (!wallet.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Wallet does not belong to user");
        }
        return wallet;
    }

    private void ensureWalletOwnedBy(String walletNumber, String username) {
        getWalletForUser(walletNumber, username);
    }

    @Transactional
    public WalletAccount deposit(String walletNumber, BigDecimal amount, String reference, String username) {
        ensureWalletOwnedBy(walletNumber, username);
        return updateBalanceWithRetry(walletNumber, amount, TransactionType.DEPOSIT, reference, true);
    }

    @Transactional
    public WalletAccount withdraw(String walletNumber, BigDecimal amount, String reference, String username) {
        ensureWalletOwnedBy(walletNumber, username);
        return updateBalanceWithRetry(walletNumber, amount.negate(), TransactionType.WITHDRAW, reference, false);
    }

    @Transactional
    public void transfer(String fromWalletNumber, String toWalletNumber, BigDecimal amount, String reference, String username) {
        if (fromWalletNumber.equals(toWalletNumber)) {
            throw new BadRequestException("Source and target wallet must be different");
        }
        ensureWalletOwnedBy(fromWalletNumber, username);
        walletAccountRepository.findByWalletNumber(toWalletNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", toWalletNumber));

        String refOut = reference != null ? reference : "Transfer to " + toWalletNumber;
        String refIn = reference != null ? reference : "Transfer from " + fromWalletNumber;
        updateBalanceWithRetry(fromWalletNumber, amount.negate(), TransactionType.TRANSFER_OUT, refOut, false);
        updateBalanceWithRetry(toWalletNumber, amount, TransactionType.TRANSFER_IN, refIn, true);
    }

    public Page<WalletTransaction> getTransactionLog(String walletNumber, String username, Pageable pageable) {
        ensureWalletOwnedBy(walletNumber, username);
        return walletTransactionRepository.findByWallet_WalletNumber(walletNumber, pageable);
    }

    private WalletAccount updateBalanceWithRetry(
            String walletNumber,
            BigDecimal amountDelta,
            TransactionType type,
            String reference,
            boolean allowNegative
    ) {
        ObjectOptimisticLockingFailureException lastFailure = null;
        for (int i = 0; i < OPTIMISTIC_LOCK_RETRIES; i++) {
            try {
                return walletBalanceUpdateService.doUpdateBalance(walletNumber, amountDelta, type, reference, allowNegative);
            } catch (ObjectOptimisticLockingFailureException e) {
                lastFailure = e;
            }
        }
        throw lastFailure;
    }
}
