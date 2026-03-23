package com.polycafe.api.repository;

import com.polycafe.api.entity.SalaryTransaction;
import com.polycafe.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalaryTransactionRepository extends JpaRepository<SalaryTransaction, Long> {
    List<SalaryTransaction> findByUserOrderByCreatedAtDesc(User user);
    List<SalaryTransaction> findAllByOrderByCreatedAtDesc();
}
