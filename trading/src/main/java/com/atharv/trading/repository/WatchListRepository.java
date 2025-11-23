package com.atharv.trading.repository;

import com.atharv.trading.model.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchListRepository extends JpaRepository<Watchlist,Long> {
    Watchlist findByUserId(Long userId);
}
