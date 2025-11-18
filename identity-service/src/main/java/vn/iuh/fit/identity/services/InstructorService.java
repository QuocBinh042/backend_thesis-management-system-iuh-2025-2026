package vn.iuh.fit.identity.services;

import com.mongodb.lang.Nullable;
import org.springframework.data.domain.Sort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateInstructor;
import vn.iuh.fit.identity.domain.request.ReqSaveInstructorsDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDegreesInstructorDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDetailsInstructorDTO;
import vn.iuh.fit.identity.domain.response.PaginationResponse;
import vn.iuh.fit.identity.domain.response.ResGetAllInstructorsDTO;
import vn.iuh.fit.identity.domain.response.ResInstructorByIdDTO;
import vn.iuh.fit.identity.domain.response.ResUserFindByIdDTO;

import java.util.List;
import java.util.Map;

public interface InstructorService {
    
    Mono<Boolean> saveInstructors(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS);

    Mono<Boolean> saveCommitteeMembers(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS);
    
    Flux<ResGetAllInstructorsDTO> getAllInstructors(String sortBy, Sort.Direction direction, @Nullable String facultyId);
    
    Mono<PaginationResponse<ResGetAllInstructorsDTO>> filterInstructors(
            Map<String, String> filters,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size);
    
    Mono<List<String>> findExistingUserIds(List<String> ids);
    
    Flux<ResGetAllInstructorsDTO> getAllInstructorsRegistrationPeriod(@Nullable String facultyId);
    
    Mono<ResUserFindByIdDTO> findById(String id);
    
    Mono<Boolean> incrementInstructorStudentCount(String instructorId, double addValue, boolean isDoctoral);
    
    Flux<ResGetAllInstructorsDTO> getInstructorsNotInRegistrationPeriod(
            String periodId,
            String facultyId,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size,
            String keyword,
            String degrees);
    
    Mono<User> createInstructor(ReqCreateInstructor reqCreateInstructor);

    Mono<User> createCommitteeMember(ReqCreateInstructor reqCreateInstructor);

    Mono<User> createExternalInstructor(ReqCreateInstructor reqCreateInstructor);
    
    Mono<ResInstructorByIdDTO> getInstructorById(String instructorId);
    
    Mono<ResInstructorByIdDTO> updateInstructor(String instructorId, ReqUpdateDetailsInstructorDTO reqUpdateDetailsInstructorDTO);
    
    Mono<ResInstructorByIdDTO> updateDegreesInstructor(String instructorId, ReqUpdateDegreesInstructorDTO reqUpdateDegreesInstructorDTO);
}

