package com.alerthub.metricservice.repository;

import com.alerthub.metricservice.model.Metric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetricRepository extends JpaRepository<Metric, Long> {


    List<Metric> findByUserId(Integer userId);


}
