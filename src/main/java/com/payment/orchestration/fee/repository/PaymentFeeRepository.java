package com.payment.orchestration.fee.repository;

import com.payment.orchestration.fee.entity.PaymentFee;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentFeeRepository extends JpaRepository<PaymentFee, UUID> {

    List<PaymentFee> findByReferenceIdAndReferenceType(UUID referenceId, FeeReferenceType referenceType);

    Optional<PaymentFee> findFirstByReferenceIdAndReferenceType(UUID referenceId, FeeReferenceType referenceType);
}
