package vn.iuh.fit.identity.services;

import org.springframework.data.domain.Sort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.request.ReqSaveStudentsDTO;
import vn.iuh.fit.identity.domain.response.PaginationResponse;
import vn.iuh.fit.identity.domain.response.ResCreateUserDto;
import vn.iuh.fit.identity.domain.response.ResStudentDTO;
import vn.iuh.fit.identity.domain.response.ResStudentFindByIdDTO;

import java.util.List;
import java.util.Map;

/**
 * Service for student-related operations
 */
public interface StudentService {
    
    Mono<ResCreateUserDto> saveStudent(ReqCreateUserDto reqCreateUserDto);
    
    Mono<Boolean> saveStudents(List<ReqSaveStudentsDTO> reqList);
    
    Flux<ResStudentDTO> getAllStudents(String sortBy, Sort.Direction direction);
    
    Mono<PaginationResponse<ResStudentDTO>> filterStudents(
            Map<String, String> filters,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size);
    
    Mono<ResStudentFindByIdDTO> updateStudent(String studentId, ReqCreateUserDto reqUpdateStudentDto);
    
    Mono<ResStudentFindByIdDTO> getStudentById(String id);
}

