package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.committee.CommitteeMapper;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeServiceImpl.java
 * @date 8/12/2025 8:06 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeServiceImpl implements CommitteeService {

    private final CommitteeRepository committeeRepository;
    private final CommitteeMapper committeeMapper;
    private final PaginationService paginationService;

    @Override
    @Transactional
    public CommitteeResponse create(CommitteeRequest request) {
        log.info("[CREATE-COMMITTEE] Creating committee, period={}, type={}, facultyId={}",
                request.getPeriod(), request.getType(), request.getFacultyId());

        Committee committee = committeeMapper.toEntity(request);
        Committee saved = committeeRepository.save(committee);

        log.info("[CREATE-COMMITTEE] Successfully created committee, committeeId={}, status={}",
                saved.getId(), saved.getStatus());

        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CommitteeResponse update(String id, CommitteeRequest request) {
        log.info("[UPDATE-COMMITTEE] Updating committee, committeeId={}", id);

        Committee existingCommittee = committeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", id));

        Committee updatedCommittee = committeeMapper.toEntity(request);
        updatedCommittee.setId(existingCommittee.getId());
        updatedCommittee.setCreatedAt(existingCommittee.getCreatedAt());
        updatedCommittee.setCreatedBy(existingCommittee.getCreatedBy());

        Committee saved = committeeRepository.save(updatedCommittee);

        log.info("[UPDATE-COMMITTEE] Successfully updated committee, committeeId={}", id);
        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE-COMMITTEE] Deleting committee, committeeId={}", id);

        if (!committeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Committee", "id", id);
        }

        committeeRepository.deleteById(id);
        log.info("[DELETE-COMMITTEE] Successfully deleted committee, committeeId={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeResponse findById(String id) {
        log.info("[FIND-COMMITTEE-BY-ID] Finding committee, committeeId={}", id);

        Committee committee = committeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", id));

        return committeeMapper.toResponse(committee);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CommitteeResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-COMMITTEES] Finding all committees, page={}, pageSize={}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Committee> committees = committeeRepository.findAll(pageable);

        return paginationService.paginate(
                committees.map(committeeMapper::toResponse)
        );
    }
}
