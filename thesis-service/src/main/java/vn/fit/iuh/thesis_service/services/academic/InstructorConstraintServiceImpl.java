package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.domain.academic.InstructorConstraint;
import vn.fit.iuh.thesis_service.repositories.academic.InstructorConstraintRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InstructorConstraintServiceImpl implements InstructorConstraintService {
    private final InstructorConstraintRepository repository;

    @Override
    @Transactional
    public InstructorConstraint create(InstructorConstraint constraint) {
        return repository.save(constraint);
    }

    @Override
    @Transactional
    public InstructorConstraint update(String id, InstructorConstraint constraint) {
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
    public InstructorConstraint findById(String id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorConstraint> findAll() {
        return repository.findAll();
    }
}
