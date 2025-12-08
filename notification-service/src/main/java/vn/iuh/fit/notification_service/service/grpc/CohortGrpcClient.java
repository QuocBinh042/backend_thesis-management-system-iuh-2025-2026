package vn.iuh.fit.notification_service.service.grpc;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import vn.iuh.grpc.CohortFindByIdRequest;
import vn.iuh.grpc.CohortFindByIdResponse;
import vn.iuh.grpc.CohortServiceGrpc;
import vn.iuh.grpc.StageTimingEntry;

@Slf4j
@Component
@RequiredArgsConstructor
public class CohortGrpcClient {

    @GrpcClient("thesis-service")
    private CohortServiceGrpc.CohortServiceBlockingStub cohortStub;

    public Optional<CohortFindByIdResponse> findById(String cohortId) {
        try {
            CohortFindByIdResponse response = cohortStub.findById(
                    CohortFindByIdRequest.newBuilder().setId(cohortId).build());
            return Optional.ofNullable(response);
        } catch (Exception ex) {
            log.warn("Failed to fetch cohort {} via gRPC: {}", cohortId, ex.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Lấy map stageKey -> StageDeadlineInfo (label, dueDate) từ cohort.
     * Ưu tiên endDate, nếu thiếu fallback startDate.
     */
    public Map<String, StageDeadlineInfo> getStageDeadlines(String cohortId) {
        Optional<CohortFindByIdResponse> responseOpt = findById(cohortId);
        if (responseOpt.isEmpty() || responseOpt.get().getProgramVersionInfoCount() == 0) {
            return Map.of();
        }

        // Tạm thời lấy stageTimings của programVersion đầu tiên của cohort.
        var programInfo = responseOpt.get().getProgramVersionInfo(0);
        Map<String, StageDeadlineInfo> result = new LinkedHashMap<>();
        for (StageTimingEntry entry : programInfo.getStageTimingsList()) {
            LocalDate dueDate = parseDate(entry.getValue().getEndDate());
            if (dueDate == null) {
                dueDate = parseDate(entry.getValue().getStartDate());
            }
            String label = entry.getValue().getLabel().isBlank()
                    ? entry.getKey()
                    : entry.getValue().getLabel();
            result.put(entry.getKey(), new StageDeadlineInfo(
                    entry.getKey(),
                    label,
                    dueDate,
                    entry.getValue().getNote()));
        }
        return result;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (Exception ex) {
            log.warn("Cannot parse date {}: {}", value, ex.getMessage());
            return null;
        }
    }

    public record StageDeadlineInfo(String stageKey, String label, LocalDate dueDate, String note) {
    }
}
