package com.polycafe.api.repository;

import com.polycafe.api.entity.Shift;
import com.polycafe.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {
    Optional<Shift> findByUserAndStatus(User user, String status);
    List<Shift> findAllByOrderByStartTimeDesc();
    List<Shift> findByUserOrderByStartTimeDesc(User user);
}
