package com.atharv.trading.service;

import com.atharv.trading.model.User;
import com.atharv.trading.model.Withdrawal;

import java.util.List;

public interface WithdrawalService {

    Withdrawal requestWithdrawal(Long amount, User user);
    Withdrawal proceedWithWithdrawal(Long withdrawalId,boolean accept) throws Exception;

    List<Withdrawal>getUsersWithdrawalHistory(User user);

    List<Withdrawal> getAllWithdrawalRequest();
}
