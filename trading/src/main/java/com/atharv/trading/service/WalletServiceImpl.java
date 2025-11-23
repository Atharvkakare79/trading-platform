package com.atharv.trading.service;

import com.atharv.trading.domain.OrderType;
import com.atharv.trading.model.Order;
import com.atharv.trading.model.User;
import com.atharv.trading.model.Wallet;
import com.atharv.trading.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class WalletServiceImpl implements WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Override
    public Wallet getUserWallet(User user) {
        Wallet wallet = walletRepository.findByUserId(user.getId());
        if (wallet == null) {
            wallet = new Wallet();
            wallet.setUser(user);
            wallet.setBalance(BigDecimal.ZERO);
            wallet = walletRepository.save(wallet);
        }
        return wallet;
    }

    @Override
    public Wallet addBalance(Wallet wallet, Long money) {
        if (wallet.getBalance() == null) {
            wallet.setBalance(BigDecimal.ZERO);
        }
        BigDecimal newBalance = wallet.getBalance().add(BigDecimal.valueOf(money));
        wallet.setBalance(newBalance);
        return walletRepository.save(wallet);
    }

    @Override
    public Wallet findWalletById(Long id) throws Exception {
        Optional<Wallet> wallet = walletRepository.findById(id);
        if (wallet.isPresent()) {
            return wallet.get();
        }
        throw new Exception("Wallet not found");
    }

    @Override
    @Transactional
    public Wallet walletToWalletTransfer(User sender, Wallet receiverWallet, Long amount) throws Exception {
        if (amount == null || amount <= 0) {
            throw new Exception("Invalid transfer amount");
        }

        Wallet senderWallet = getUserWallet(sender);

        if (senderWallet.getBalance().compareTo(BigDecimal.valueOf(amount)) < 0) {
            throw new Exception("Insufficient balance");
        }

        // Deduct from sender
        senderWallet.setBalance(senderWallet.getBalance().subtract(BigDecimal.valueOf(amount)));
        walletRepository.save(senderWallet);

        // Add to receiver
        if (receiverWallet.getBalance() == null) {
            receiverWallet.setBalance(BigDecimal.ZERO);
        }
        receiverWallet.setBalance(receiverWallet.getBalance().add(BigDecimal.valueOf(amount)));
        walletRepository.save(receiverWallet);

        return senderWallet;
    }

    @Override
    @Transactional
    public Wallet payOrderPayment(Order order, User user) throws Exception {
        Wallet wallet = getUserWallet(user);

        if (wallet.getBalance() == null) {
            wallet.setBalance(BigDecimal.ZERO);
        }

        // Use OrderItem’s buy/sell price instead of getPrice()
        if (order.getOrderType().equals(OrderType.BUY)) {
            double buyPrice = order.getOrderItem().getBuyPrice();

            if (wallet.getBalance().compareTo(BigDecimal.valueOf(buyPrice)) < 0) {
                throw new Exception("Insufficient funds for this transaction");
            }

            wallet.setBalance(wallet.getBalance().subtract(BigDecimal.valueOf(buyPrice)));

        } else if (order.getOrderType().equals(OrderType.SELL)) {
            double sellPrice = order.getOrderItem().getSellPrice();
            wallet.setBalance(wallet.getBalance().add(BigDecimal.valueOf(sellPrice)));
        } else {
            throw new Exception("Unknown order type");
        }

        return walletRepository.save(wallet);
    }
}
