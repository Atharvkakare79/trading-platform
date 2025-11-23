package com.atharv.trading.controller;

import com.atharv.trading.model.Coin;
import com.atharv.trading.model.User;
import com.atharv.trading.model.Watchlist;
import com.atharv.trading.service.CoinService;
import com.atharv.trading.service.UserService;
import com.atharv.trading.service.WatchListService;
import jdk.jshell.spi.ExecutionControl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

    @Autowired
    private  WatchListService watchListService;
    @Autowired
    private  UserService userService;
    @Autowired
    private CoinService coinService;

    @GetMapping("/users")
    public ResponseEntity<Watchlist>getUserWatchlist(
            @RequestHeader("Authorization")String jwt)throws Exception{

        User user=userService.findUserProfileByJwt(jwt);
        Watchlist watchlist=watchListService.findUserWatchlist(user.getId());
        return ResponseEntity.ok(watchlist);
    }

    @GetMapping("/{watchlistId}")
    public ResponseEntity<Watchlist>getWatchlistById(
            @PathVariable Long watchlistId)throws Exception{

        Watchlist watchlist=watchListService.findById(watchlistId);
        return ResponseEntity.ok(watchlist);
    }

    @PatchMapping("/add/coin/{coinId}")
    public ResponseEntity<Coin>addItemToWatchlist(
            @RequestHeader("Authorization")String jwt,
            @PathVariable String coinId)throws Exception{

        User user=userService.findUserProfileByJwt(jwt);
        Coin coin=coinService.findById(coinId);
        Coin addedCoin=watchListService.addItemToWatchlist(coin,user);
        return ResponseEntity.ok(addedCoin);

    }
}
