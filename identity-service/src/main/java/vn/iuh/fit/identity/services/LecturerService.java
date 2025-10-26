package vn.iuh.fit.identity.services;

import org.springframework.data.domain.Sort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateInstructor;
import vn.iuh.fit.identity.domain.request.ReqSaveLecturesDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDetailsInstructorDTO;
import vn.iuh.fit.identity.domain.response.ResAssignInstructorRoleToLecturerDTO;
import vn.iuh.fit.identity.domain.response.ResGetAllInstructorsDTO;
import vn.iuh.fit.identity.domain.response.ResInstructorByIdDTO;
import vn.iuh.fit.identity.domain.response.ResUserByIdDTO;

import java.util.List;

public interface LecturerService {
    
    Mono<Boolean> saveLecturers(List<ReqSaveLecturesDTO> request);
    
    Mono<ResAssignInstructorRoleToLecturerDTO> assignInstructorRoleToLecturer(String lecturerId);
    
    Flux<ResGetAllInstructorsDTO> getByLecturer(
            String facultyId, 
            String sortBy, 
            Sort.Direction direction, 
            String keyword, 
            String degrees);
    
    Flux<ResGetAllInstructorsDTO> getAvailableLecturersForInstructor(
            String facultyId, 
            String sortBy, 
            Sort.Direction direction, 
            String keyword, 
            String degrees);
    
    Flux<ResGetAllInstructorsDTO> getAvailableLecturersForCommitteeMember(
            String facultyId, 
            String sortBy, 
            Sort.Direction direction, 
            String keyword, 
            String degrees);
    
    Mono<ResInstructorByIdDTO> getLecturerById(String lecturerId);
    
    Mono<User> createLecturer(ReqCreateInstructor reqCreateLecturer);
    
    Mono<ResInstructorByIdDTO> updateLecturer(String lecturerId, ReqUpdateDetailsInstructorDTO reqUpdateDetailsInstructorDTO);
}

