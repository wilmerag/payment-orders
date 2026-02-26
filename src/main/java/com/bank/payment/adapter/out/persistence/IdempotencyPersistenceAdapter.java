package com.bank.payment.adapter.out.persistence;

import com.bank.payment.adapter.out.persistence.mapper.IdempotencyRecordEntityMapper;
import com.bank.payment.domain.model.IdempotencyRecord;
import com.bank.payment.domain.port.out.IdempotencyPersistencePort;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Persistence Adapter for IdempotencyRecord.
 * Implements the output port for idempotency persistence operations.
 * This is the outbound adapter in hexagonal architecture.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Repository is a Spring-managed bean")
public class IdempotencyPersistenceAdapter implements IdempotencyPersistencePort {

    private final IdempotencyRecordRepository repository;
    private final IdempotencyRecordEntityMapper mapper;

    @Override
    @Transactional
    public IdempotencyRecord save(IdempotencyRecord record) {
        log.debug("Saving idempotency record: {}", record.getIdempotencyKey());
        
        var entity = mapper.toEntity(record);
        var savedEntity = repository.save(entity);
        var saved = mapper.toDomain(savedEntity);
        
        log.debug("Idempotency record saved successfully: {}", saved.getIdempotencyKey());
        return saved;
    }

    @Override
    public IdempotencyRecord findByKey(String idempotencyKey) {
        log.debug("Finding idempotency record by key: {}", idempotencyKey);
        
        var found = repository.findById(idempotencyKey)
                .map(mapper::toDomain)
                .orElse(null);
        
        if (found != null) {
            log.debug("Idempotency record found: {}", idempotencyKey);
        } else {
            log.debug("Idempotency record not found: {}", idempotencyKey);
        }
        
        return found;
    }

    @Override
    @Transactional
    public void deleteByKey(String idempotencyKey) {
        log.debug("Deleting idempotency record by key: {}", idempotencyKey);
        repository.deleteById(idempotencyKey);
        log.debug("Idempotency record deleted: {}", idempotencyKey);
    }

    @Override
    @Transactional
    public void deleteExpired() {
        log.debug("Deleting expired idempotency records");
        repository.deleteByExpiresAtBefore(LocalDateTime.now());
        log.debug("Expired idempotency records deleted");
    }
}
