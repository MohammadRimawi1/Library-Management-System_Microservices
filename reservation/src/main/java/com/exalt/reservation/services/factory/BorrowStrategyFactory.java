package com.exalt.reservation.services.factory;

import com.exalt.reservation.services.borrowtype.InHandBorrowStrategyService;
import com.exalt.reservation.services.borrowtype.OnlineBorrowStrategyService;
import com.exalt.reservation.services.strategies.BorrowStrategy;
import org.springframework.stereotype.Component;

/**
 * a class representing the borrow strategy factory which uses the factory design pattern
 * @author Mohammad Rimawi
 */
@Component
public class BorrowStrategyFactory {
    private final BorrowStrategy inHandStrategy;
    private final BorrowStrategy onlineStrategy;

    /**
     * constructor injection
     * @param inHandStrategy
     * @param onlineStrategy
     */
    public BorrowStrategyFactory(InHandBorrowStrategyService inHandStrategy, OnlineBorrowStrategyService onlineStrategy) {
        this.inHandStrategy = inHandStrategy;
        this.onlineStrategy = onlineStrategy;
    }

    /**
     * a method for choosing between the strategies
     * @param online
     * @return
     */
    public BorrowStrategy resolve(boolean online) {
        return online ? onlineStrategy : inHandStrategy;
    }
}