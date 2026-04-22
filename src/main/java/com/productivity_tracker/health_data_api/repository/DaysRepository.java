package com.productivity_tracker.health_data_api.repository;

import com.productivity_tracker.health_data_api.model.Days;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DaysRepository extends JpaRepository<Days, String> {
    Days findByDate(String date);
}