package vn.iuh.fit.notification_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.iuh.fit.notification_service.enums.AudienceScope;
import vn.iuh.fit.notification_service.service.grpc.StudentGrpcClient;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecipientResolver {

    private final StudentGrpcClient studentGrpcClient;

    public List<String> resolve(AudienceScope scope, List<String> scopeIds) {
        return resolve(scope, scopeIds, null, null);
    }

    public List<String> resolve(AudienceScope scope, List<String> scopeIds, String degreeLevel, String masterTrack) {
        if (scope == null) {
            return Collections.emptyList();
        }
        Set<String> ids = new HashSet<>();
        List<String> baseIds = Collections.emptyList();
        
        switch (scope) {
            case ALL_STUDENTS -> baseIds = studentGrpcClient.getAllStudents();
            case FACULTY -> baseIds = studentGrpcClient.getByFacultyIds(scopeIds);
            case MAJOR -> baseIds = studentGrpcClient.getByMajorIds(scopeIds);
            case COHORT -> baseIds = studentGrpcClient.getByCohortIds(scopeIds);
            case CLASS_GROUP -> baseIds = studentGrpcClient.getByClassGroupIds(scopeIds);
            case USER_LIST -> {
                if (scopeIds != null) {
                    ids.addAll(scopeIds);
                }
            }
            case GLOBAL -> baseIds = studentGrpcClient.getAllStudents();
            default -> log.warn("Unknown audience scope {}", scope);
        }
        
        ids.addAll(baseIds);
        
        // Apply degree level and master track filters
        if (degreeLevel != null && !degreeLevel.isBlank()) {
            if (masterTrack != null && !masterTrack.isBlank() && "MASTER".equalsIgnoreCase(degreeLevel)) {
                List<String> filtered = studentGrpcClient.getByDegreeLevelAndMasterTrack(degreeLevel, masterTrack);
                ids.retainAll(filtered);
            } else {
                List<String> filtered = studentGrpcClient.getByDegreeLevel(degreeLevel);
                ids.retainAll(filtered);
            }
        } else if (masterTrack != null && !masterTrack.isBlank()) {
            List<String> filtered = studentGrpcClient.getByMasterTrack(masterTrack);
            ids.retainAll(filtered);
        }
        
        return ids.stream().toList();
    }
}





