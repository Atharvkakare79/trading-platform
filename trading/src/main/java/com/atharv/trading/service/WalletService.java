package com.atharv.trading.service;

import com.atharv.trading.model.Order;
import com.atharv.trading.model.User;
import com.atharv.trading.model.Wallet;

public interface WalletService
{
        Wallet getUserWallet(User user);
        Wallet addBalance(Wallet wallet,Long money);
        Wallet findWalletById(Long id) throws Exception;
        Wallet walletToWalletTransfer(User sender,Wallet recieverWallet,Long amount) throws Exception;
        Wallet payOrderPayment(Order order, User user) throws Exception;

}
