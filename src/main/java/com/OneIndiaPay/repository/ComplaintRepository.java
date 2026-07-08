package com.OneIndiaPay.repository;

import com.OneIndiaPay.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByCustomerMobile(String customerMobile);
    List<Complaint> findByTxnRefId(String txnRefId);
}