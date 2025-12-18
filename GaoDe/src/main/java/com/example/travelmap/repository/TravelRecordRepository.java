package com.example.travelmap.repository;

import com.example.travelmap.entity.TravelRecord;
import com.example.travelmap.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravelRecordRepository extends JpaRepository<TravelRecord, Long> {
    List<TravelRecord> findByUserOrderByVisitDateDesc(User user);
    List<TravelRecord> findByUserOrderByCreatedTimeDesc(User user);
    List<TravelRecord> findByUser(User user);
    void deleteByUser(User user);
}