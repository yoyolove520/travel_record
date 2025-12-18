package com.example.travelmap.service;

import com.example.travelmap.entity.TravelRecord;
import com.example.travelmap.entity.User;
import com.example.travelmap.repository.TravelRecordRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class TravelRecordService {

    private final TravelRecordRepository travelRecordRepository;

    public TravelRecordService(TravelRecordRepository travelRecordRepository) {
        this.travelRecordRepository = travelRecordRepository;
    }

    public List<TravelRecord> getUserTravelRecords(User user) {
        try {
            List<TravelRecord> records = travelRecordRepository.findByUserOrderByVisitDateDesc(user);
            return records != null ? records : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public TravelRecord saveTravelRecord(TravelRecord travelRecord) {
        return travelRecordRepository.save(travelRecord);
    }

    public TravelRecord findById(Long id) {
        Optional<TravelRecord> record = travelRecordRepository.findById(id);
        return record.orElse(null);
    }

    public void deleteTravelRecord(Long id) {
        travelRecordRepository.deleteById(id);
    }

    public boolean isRecordOwner(Long recordId, String username) {
        TravelRecord record = findById(recordId);
        return record != null && record.getUser().getUsername().equals(username);
    }
}