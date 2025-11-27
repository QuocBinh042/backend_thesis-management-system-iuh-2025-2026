package vn.iuh.fit.notification_service.service.grpc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import vn.iuh.grpc.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class StudentGrpcClient {

    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    public List<String> getAllStudents() {
        try {
            GetAllStudentsResponse response = studentServiceBlockingStub
                    .getAllStudents(GetAllStudentsRequest.getDefaultInstance());
            return response.getStudentIdsList();
        } catch (Exception ex) {
            log.error("Failed to fetch all students via gRPC: {}", ex.getMessage());
            return Collections.emptyList();
        }
    }

    public List<String> getByFacultyIds(List<String> facultyIds) {
        return fetchByIds(facultyIds, id -> studentServiceBlockingStub.getStudentsByFaculty(
                GetStudentsByFacultyRequest.newBuilder().setFacultyId(id).build()).getStudentIdsList());
    }

    public List<String> getByMajorIds(List<String> majorIds) {
        return fetchByIds(majorIds, id -> studentServiceBlockingStub.getStudentsByMajor(
                GetStudentsByMajorRequest.newBuilder().setMajorId(id).build()).getStudentIdsList());
    }

    public List<String> getByCohortIds(List<String> cohortIds) {
        return fetchByIds(cohortIds, id -> studentServiceBlockingStub.getStudentsByCohort(
                GetStudentsByCohortRequest.newBuilder().setCohortId(id).build()).getStudentIdsList());
    }

    public List<String> getByClassGroupIds(List<String> classGroupIds) {
        return fetchByIds(classGroupIds, id -> studentServiceBlockingStub.getStudentsByClassGroup(
                GetStudentsByClassGroupRequest.newBuilder().setClassGroupId(id).build()).getStudentIdsList());
    }

    public String getEmail(String userId) {
        try {
            GetUserByIdResponse response = studentServiceBlockingStub.getUserById(
                    GetUserByIdRequest.newBuilder().setUserId(userId).build());
            System.out.println("Fetched email for userId " + userId + ": " + response.getEmail());
            return response.getEmail();
        } catch (Exception ex) {
            log.warn("Failed to fetch email for userId {}: {}", userId, ex.getMessage());
            return null;
        }
    }

    public List<String> getByDegreeLevel(String degreeLevel) {
        try {
            GetStudentsByDegreeLevelResponse response = studentServiceBlockingStub
                    .getStudentsByDegreeLevel(GetStudentsByDegreeLevelRequest.newBuilder()
                            .setDegreeLevel(degreeLevel).build());
            return response.getStudentIdsList();
        } catch (Exception ex) {
            log.error("Failed to fetch students by degreeLevel={} via gRPC: {}", degreeLevel, ex.getMessage());
            return Collections.emptyList();
        }
    }

    public List<String> getByMasterTrack(String masterTrack) {
        try {
            GetStudentsByMasterTrackResponse response = studentServiceBlockingStub
                    .getStudentsByMasterTrack(GetStudentsByMasterTrackRequest.newBuilder()
                            .setMasterTrack(masterTrack).build());
            return response.getStudentIdsList();
        } catch (Exception ex) {
            log.error("Failed to fetch students by masterTrack={} via gRPC: {}", masterTrack, ex.getMessage());
            return Collections.emptyList();
        }
    }

    public List<String> getByDegreeLevelAndMasterTrack(String degreeLevel, String masterTrack) {
        try {
            GetStudentsByDegreeLevelAndMasterTrackResponse response = studentServiceBlockingStub
                    .getStudentsByDegreeLevelAndMasterTrack(GetStudentsByDegreeLevelAndMasterTrackRequest.newBuilder()
                            .setDegreeLevel(degreeLevel)
                            .setMasterTrack(masterTrack)
                            .build());
            return response.getStudentIdsList();
        } catch (Exception ex) {
            log.error("Failed to fetch students by degreeLevel={}, masterTrack={} via gRPC: {}", 
                    degreeLevel, masterTrack, ex.getMessage());
            return Collections.emptyList();
        }
    }

    private List<String> fetchByIds(List<String> ids, java.util.function.Function<String, List<String>> fetcher) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> result = new HashSet<>();
        for (String id : ids) {
            try {
                result.addAll(fetcher.apply(id));
            } catch (Exception ex) {
                log.warn("Skip fetching students for id={} due to error: {}", id, ex.getMessage());
            }
        }
        return result.stream().collect(Collectors.toList());
    }
}
