package com.javatraining.weekone.wallet.controller;

import com.javatraining.weekone.wallet.dto.*;
import com.javatraining.weekone.wallet.entity.WalletAccount;
import com.javatraining.weekone.wallet.entity.WalletTransaction;
import com.javatraining.weekone.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    private String currentUsername(Authentication auth) {
        return auth != null ? auth.getName() : null;
    }

    private boolean isAdmin(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) return false;
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    @PostMapping
    public ResponseEntity<WalletResponse> createWallet(
            @Valid @RequestBody CreateWalletRequest request,
            Authentication auth
    ) {
        WalletAccount wallet = walletService.createWallet(currentUsername(auth), request.walletNumber());
        return ResponseEntity.status(201).body(toResponse(wallet));
    }

    @GetMapping
    public ResponseEntity<List<WalletResponse>> listWallets(Authentication auth) {
        List<WalletAccount> wallets = walletService.getWalletsByOwner(currentUsername(auth));
        return ResponseEntity.ok(wallets.stream().map(this::toResponse).toList());
    }

    @GetMapping("/{walletNumber}")
    public ResponseEntity<WalletResponse> getWallet(
            @PathVariable String walletNumber,
            Authentication auth
    ) {
        String username = currentUsername(auth);
        WalletAccount wallet = isAdmin(auth)
                ? walletService.getWalletByNumber(walletNumber)
                : walletService.getWalletForUser(walletNumber, username);
        return ResponseEntity.ok(toResponse(wallet));
    }

    @PostMapping("/{walletNumber}/deposit")
    public ResponseEntity<WalletResponse> deposit(
            @PathVariable String walletNumber,
            @Valid @RequestBody AmountRequest request,
            Authentication auth
    ) {
        WalletAccount wallet = walletService.deposit(
                walletNumber,
                request.amount(),
                request.reference(),
                currentUsername(auth)
        );
        return ResponseEntity.ok(toResponse(wallet));
    }

    @PostMapping("/{walletNumber}/withdraw")
    public ResponseEntity<WalletResponse> withdraw(
            @PathVariable String walletNumber,
            @Valid @RequestBody AmountRequest request,
            Authentication auth
    ) {
        WalletAccount wallet = walletService.withdraw(
                walletNumber,
                request.amount(),
                request.reference(),
                currentUsername(auth)
        );
        return ResponseEntity.ok(toResponse(wallet));
    }

    @PostMapping("/{walletNumber}/transfer")
    public ResponseEntity<Void> transfer(
            @PathVariable String walletNumber,
            @Valid @RequestBody TransferRequest request,
            Authentication auth
    ) {
        walletService.transfer(
                walletNumber,
                request.targetWalletNumber(),
                request.amount(),
                request.reference(),
                currentUsername(auth)
        );
        return ResponseEntity.noContent().build();
    }

    private static final List<String> TRANSACTION_SORT_FIELDS = List.of("id", "occurredAt", "amount", "type", "balanceAfter", "reference");

    @GetMapping("/{walletNumber}/transactions")
    public ResponseEntity<Page<TransactionLogResponse>> getTransactions(
            @PathVariable String walletNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "occurredAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Authentication auth
    ) {
        String safeSortBy = TRANSACTION_SORT_FIELDS.contains(sortBy) ? sortBy : "occurredAt";
        Sort sort = "asc".equalsIgnoreCase(sortDir)
                ? Sort.by(safeSortBy).ascending()
                : Sort.by(safeSortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<WalletTransaction> result = walletService.getTransactionLog(walletNumber, currentUsername(auth), pageable);
        return ResponseEntity.ok(result.map(this::toLogResponse));
    }

    private WalletResponse toResponse(WalletAccount w) {
        return new WalletResponse(w.getId(), w.getWalletNumber(), w.getBalance(), w.getVersion());
    }

    private TransactionLogResponse toLogResponse(WalletTransaction t) {
        return new TransactionLogResponse(
                t.getId(),
                t.getType().name(),
                t.getAmount(),
                t.getBalanceAfter(),
                t.getOccurredAt(),
                t.getReference()
        );
    }
}
