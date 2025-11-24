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
        if (scope == null) {
            return Collections.emptyList();
        }
        Set<String> ids = new HashSet<>();
        switch (scope) {
            case ALL_STUDENTS -> ids.addAll(studentGrpcClient.getAllStudents());
            case FACULTY -> ids.addAll(studentGrpcClient.getByFacultyIds(scopeIds));
            case MAJOR -> ids.addAll(studentGrpcClient.getByMajorIds(scopeIds));
            case COHORT -> ids.addAll(studentGrpcClient.getByCohortIds(scopeIds));
            case CLASS_GROUP -> ids.addAll(studentGrpcClient.getByClassGroupIds(scopeIds));
            case USER_LIST -> {
                if (scopeIds != null) {
                    ids.addAll(scopeIds);
                }
            }
            case GLOBAL -> {
                // no specific IDs, fall back to all students
                ids.addAll(studentGrpcClient.getAllStudents());
            }
            default -> log.warn("Unknown audience scope {}", scope);
        }
        return ids.stream().toList();
    }
}
