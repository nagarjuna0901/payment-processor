package com.lbg.payment.processor.repository;

import com.lbg.payment.processor.model.PaymentStatus;
import com.lbg.payment.processor.model.PaymentStatusAgg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface PaymentStatusRepository extends JpaRepository<PaymentStatus, String> {


    @Query("""
    SELECT p.status AS status,
           COUNT(p) AS totalCount,
           SUM(p.amount) AS totalAmount
    FROM PaymentStatus p
    WHERE p.lastUpdated BETWEEN :start AND :end
    GROUP BY p.status
""")
    List<PaymentStatusAgg> getAggregates(LocalDateTime start, LocalDateTime end);


    @Query("select p from PaymentStatus p where p.debitAccountId = :accountId or p.creditAccountId = :accountId order by p.lastUpdated desc")
    List<PaymentStatus> findByAccountId(String accountId);

    @Query("SELECT p FROM PaymentStatus p WHERE (:status IS NULL OR p.status = :status) AND (p.debitAccountId = :accountId OR p.creditAccountId = :accountId)")
    Page<PaymentStatus> findByStatusAndAccountId(String status, String accountId, Pageable pageable);
}

