package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.domain.SupervisorConstraint;
import vn.fit.iuh.thesis_service.repositories.SupervisorConstraintRepository;
import vn.fit.iuh.thesis_service.services.SupervisorConstraintService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupervisorConstraintServiceImpl implements SupervisorConstraintService {
    private final SupervisorConstraintRepository repository;

    @Override
    @Transactional
    public SupervisorConstraint create(SupervisorConstraint constraint) {
        return repository.save(constraint);
    }

    @Override
    @Transactional
    public SupervisorConstraint update(String id, SupervisorConstraint constraint) {
        constraint.setId(id);
        return repository.save(constraint);
    }

    @Override
    @Transactional
    public void delete(String id) {
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public SupervisorConstraint findById(String id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupervisorConstraint> findAll() {
        return repository.findAll();
    }
}
