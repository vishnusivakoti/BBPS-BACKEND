package com.OneIndiaPay.repository;

import com.OneIndiaPay.entity.BillFetch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BillFetchRepository extends JpaRepository<BillFetch, Long> {
    List<BillFetch> findByUserId(Long userId);
}
