package com.OneIndiaPay.repository;

import com.OneIndiaPay.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserIdOrderByTransactionDateDesc(Long userId);
    List<Transaction> findByTransactionRefId(String transactionRefId);
    List<Transaction> findByUserIdAndBillerIdContainingOrderByTransactionDateDesc(Long userId, String billerIdPattern);
    List<Transaction> findByUserIdAndTransactionRefIdContainingOrderByTransactionDateDesc(Long userId, String transactionRefId);
    List<Transaction> findByUserIdAndRequestIdContainingOrderByTransactionDateDesc(Long userId, String requestId);
}
