package com.finpay.service;

import com.finpay.entity.*;
import com.finpay.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(WalletRepository walletRepository,
                         TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public String transfer(Long fromId, Long toId, Double amount, String referenceId) {

        if (transactionRepository.findByReferenceId(referenceId).isPresent()) {
            return "Duplicate transaction prevented (Idempotent)";
        }

        Wallet from = walletRepository.findById(fromId).orElseThrow();
        Wallet to = walletRepository.findById(toId).orElseThrow();

        if (from.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        walletRepository.save(from);
        walletRepository.save(to);

        TransactionRecord tr = new TransactionRecord();
        tr.setReferenceId(referenceId);
        transactionRepository.save(tr);

        return "Transfer successful";
    }
}
