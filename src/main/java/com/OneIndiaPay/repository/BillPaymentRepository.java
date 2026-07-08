package com.OneIndiaPay.repository;

import com.OneIndiaPay.entity.BillPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillPaymentRepository extends JpaRepository<BillPayment, Long> {
    List<BillPayment> findByUserId(Long userId);
    Optional<BillPayment> findByTxnRefId(String txnRefId);
    List<BillPayment> findByCustomerMobileOrderByCreatedAtDesc(String customerMobile);
}
