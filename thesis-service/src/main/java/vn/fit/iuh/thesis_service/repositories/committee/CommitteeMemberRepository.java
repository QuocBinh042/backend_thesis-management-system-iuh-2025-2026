package vn.fit.iuh.thesis_service.repositories.committee;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeMember;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommitteeMemberRepository extends MongoRepository<CommitteeMember, String> {
    List<CommitteeMember> findByUserId(String userId);
    List<CommitteeMember> findByCommitteeId(String committeeId);
    Optional<CommitteeMember> findByCommitteeIdAndUserId(String committeeId, String userId);
    List<CommitteeMember> findByCommitteeIdAndStatus(String committeeId, MemberStatus status);
    
    @Query("{ 'userId': ?0 }")
    @Update("{ '$set': { 'status': ?1 } }")
    void updateStatusByUserId(String userId, MemberStatus status);
    
    @Query("{ 'userId': ?0 }")
    @Update("{ '$set': { 'status': ?1, 'committeeId': ?2 } }")
    void updateStatusAndCommitteeIdByUserId(String userId, MemberStatus status, String committeeId);
}
