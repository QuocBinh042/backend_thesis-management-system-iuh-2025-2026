package vn.iuh.fit.identity.services;

import org.springframework.data.domain.Sort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.request.ReqUpdateCommitteeMemberDTO;
import vn.iuh.fit.identity.domain.response.ResCommitteeMemberDTO;
import vn.iuh.fit.identity.domain.response.ResGetAllInstructorsDTO;
import vn.iuh.fit.identity.domain.response.ResInstructorByIdDTO;
import vn.iuh.fit.identity.domain.response.ResUserByIdDTO;

public interface CommitteeMemberService {
    
    Flux<ResGetAllInstructorsDTO> getCommitteeMembers(
            String facultyId, 
            String sortBy, 
            Sort.Direction direction, 
            String keyword, 
            String degrees);
    
    Flux<ResGetAllInstructorsDTO> getAvailableCommitteeMembersByFaculty(
            String facultyId, 
            String sortBy, 
            Sort.Direction direction, 
            String keyword, 
            String degrees);
    
    Flux<ResCommitteeMemberDTO> getAvailableCommitteeMembers(
            String facultyId, 
            String committeeId, 
            String sortBy, 
            Sort.Direction direction, 
            String keyword, 
            String degrees);
    
    Mono<Boolean> updateCommitteeMemberStatus(ReqUpdateCommitteeMemberDTO request);
    
    Mono<ResInstructorByIdDTO> getCommitteeMemberById(String committeeMemberId);
}

