package com.OneIndiaPay.repository;

import com.OneIndiaPay.entity.BillerInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BillerInfoRepository extends JpaRepository<BillerInfo, String> {
    Optional<BillerInfo> findByBillerId(String billerId);
}
