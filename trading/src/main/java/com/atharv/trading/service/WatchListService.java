package com.atharv.trading.service;

import com.atharv.trading.model.Coin;
import com.atharv.trading.model.User;
import com.atharv.trading.model.Watchlist;

public interface WatchListService {

    Watchlist findUserWatchlist(Long userId) throws Exception;
    Watchlist createWatchlist(User user);
    Watchlist findById(Long id) throws Exception;

    Coin addItemToWatchlist(Coin coin,User user) throws Exception;
}
