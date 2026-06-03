package com.payment.orchestration.dispute.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.dispute.dto.CreateDisputeRequest;
import com.payment.orchestration.dispute.dto.DisputeResponse;
import com.payment.orchestration.dispute.entity.Dispute;
import com.payment.orchestration.dispute.entity.DisputeEvent;
import com.payment.orchestration.dispute.enums.DisputeActor;
import com.payment.orchestration.dispute.enums.DisputeEventType;
import com.payment.orchestration.dispute.enums.DisputeStatus;
import com.payment.orchestration.dispute.repository.DisputeEventRepository;
import com.payment.orchestration.dispute.repository.DisputeRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.storage.dto.FileUploadResponse;
import com.payment.orchestration.storage.enums.FileReferenceType;
import com.payment.orchestration.storage.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisputeService {

    private final DisputeRepository      disputeRepository;
    private final DisputeEventRepository eventRepository;
    private final PaymentRepository      paymentRepository;
    private final FileStorageService     fileStorageService;

    @Transactional
    public DisputeResponse create(CreateDisputeRequest request, UUID adminUserId) {
        var payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        Dispute dispute = disputeRepository.save(Dispute.builder()
                .payment(payment)
                .shop(payment.getShop())
                .providerCode(request.getProviderCode())
                .providerDisputeRef(request.getProviderDisputeRef())
                .status(DisputeStatus.OPEN)
                .reason(request.getReason())
                .amount(request.getAmount())
                .currency(payment.getCurrency())
                .dueDate(request.getDueDate())
                .notes(request.getNotes())
                .build());

        appendEvent(dispute, DisputeEventType.CREATED, null, DisputeStatus.OPEN,
                DisputeActor.ADMIN, "Dispute created");

        log.info("Dispute created: id={} paymentId={}", dispute.getId(), payment.getId());
        return DisputeResponse.from(dispute);
    }

    @Transactional
    public DisputeResponse updateStatus(UUID id, DisputeStatus newStatus, String notes, UUID adminUserId) {
        Dispute dispute = findOrThrow(id);
        DisputeStatus oldStatus = dispute.getStatus();

        if (oldStatus == DisputeStatus.WON || oldStatus == DisputeStatus.LOST
                || oldStatus == DisputeStatus.CLOSED) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION,
                    "Cannot change status of a " + oldStatus + " dispute");
        }

        dispute.setStatus(newStatus);
        if (notes != null) dispute.setNotes(notes);
        disputeRepository.save(dispute);

        appendEvent(dispute, DisputeEventType.STATUS_CHANGED, oldStatus, newStatus,
                DisputeActor.ADMIN, "Status changed to " + newStatus);

        return DisputeResponse.from(dispute);
    }

    @Transactional
    public FileUploadResponse addEvidence(UUID id, MultipartFile file,
                                           String description, UUID adminUserId) {
        Dispute dispute = findOrThrow(id);

        FileUploadResponse stored = fileStorageService.store(
                file, adminUserId, dispute.getId(), FileReferenceType.DISPUTE_EVIDENCE);

        appendEvent(dispute, DisputeEventType.EVIDENCE_ADDED, null, null,
                DisputeActor.ADMIN,
                "Evidence added: " + file.getOriginalFilename()
                + (description != null ? " — " + description : ""));

        return stored;
    }

    @Transactional(readOnly = true)
    public List<FileUploadResponse> listEvidence(UUID id) {
        findOrThrow(id); // existence check
        return fileStorageService.listByReference(id, FileReferenceType.DISPUTE_EVIDENCE);
    }

    @Transactional(readOnly = true)
    public DisputeResponse getById(UUID id) {
        return DisputeResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<DisputeResponse> list(DisputeStatus status, UUID shopId, Pageable pageable) {
        return PageResponse.from(
                disputeRepository.findWithFilters(status, shopId, pageable)
                        .map(DisputeResponse::from));
    }

    @Transactional(readOnly = true)
    public List<DisputeEvent> getHistory(UUID id) {
        findOrThrow(id);
        return eventRepository.findByDisputeIdOrderByCreatedAtAsc(id);
    }

    // -------------------------------------------------------------------------

    private Dispute findOrThrow(UUID id) {
        return disputeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Dispute not found"));
    }

    private void appendEvent(Dispute dispute, DisputeEventType eventType,
                              DisputeStatus oldStatus, DisputeStatus newStatus,
                              DisputeActor actor, String description) {
        eventRepository.save(DisputeEvent.builder()
                .dispute(dispute)
                .eventType(eventType)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .actor(actor)
                .description(description)
                .build());
    }
}
