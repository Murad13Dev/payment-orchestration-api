package com.payment.orchestration.scheduler.repository;

import com.payment.orchestration.scheduler.entity.JobExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JobExecutionLogRepository extends JpaRepository<JobExecutionLog, UUID> {}
