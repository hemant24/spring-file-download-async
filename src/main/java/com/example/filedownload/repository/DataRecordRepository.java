package com.example.filedownload.repository;

import com.example.filedownload.model.DataRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.stream.Stream;

public interface DataRecordRepository extends JpaRepository<DataRecord, Long> {

    @Query("select d from DataRecord d order by d.id")
    Stream<DataRecord> streamAllByOrderById();
}
