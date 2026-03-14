package com.financeapp.repository;

import com.financeapp.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

    List<Bill> findByUserIdOrderByDueDateAsc(Long userId);

    List<Bill> findByUserIdAndIsPaidFalseOrderByDueDateAsc(Long userId);

    @Query("SELECT b FROM Bill b WHERE b.user.id = :userId AND b.isPaid = false AND b.dueDate BETWEEN :start AND :end ORDER BY b.dueDate ASC")
    List<Bill> findUpcomingBills(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT b FROM Bill b WHERE b.user.id = :userId AND b.isPaid = false AND b.dueDate < :today")
    List<Bill> findOverdueBills(@Param("userId") Long userId, @Param("today") LocalDate today);
}
