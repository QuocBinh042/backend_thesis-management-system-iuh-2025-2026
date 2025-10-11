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
    Optional<CommitteeMember> findByMemberId(String memberId);
    List<CommitteeMember> findByCommitteeId(String committeeId);
    Optional<CommitteeMember> findByCommitteeIdAndMemberId(String committeeId, String memberId);
    List<CommitteeMember> findByCommitteeIdAndStatus(String committeeId, MemberStatus status);
    
    @Query("{ 'memberId': ?0 }")
    @Update("{ '$set': { 'status': ?1 } }")
    void updateStatusByMemberId(String memberId, MemberStatus status);
    
    @Query("{ 'memberId': ?0 }")
    @Update("{ '$set': { 'status': ?1, 'committeeId': ?2 } }")
    void updateStatusAndCommitteeIdByMemberId(String memberId, MemberStatus status, String committeeId);
}
