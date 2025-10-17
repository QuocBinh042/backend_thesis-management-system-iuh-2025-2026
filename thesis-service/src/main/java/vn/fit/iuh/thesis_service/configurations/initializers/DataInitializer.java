package vn.fit.iuh.thesis_service.configurations.initializers;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.repositories.academic.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer {
    private final ProgramInitializer programInitializer;
    private final CohortInitializer cohortInitializer;
    private final MajorInitializer majorInitializer;
    private final FacultyInitializer facultyInitializer;
    private final ClassGroupInitializer classGroupInitializer;
    private final TopicInitializer topicInitializer;
    private final CohortRepository cohortRepository;
    private final MajorRepository majorRepository;
    private final FacultyRepository facultyRepository;
    private final ClassGroupRepository classGroupRepository;
    private final TopicRepository topicRepository;
    private final ProgramVersionRepository programVersionRepository;

//    @PostConstruct
//    public void init() {
//        deleteAllData();
//        createAllData();
//    }
//
//    public void deleteAllData() {
//        log.warn("=== XÓA TẤT CẢ DỮ LIỆU ===");
////        topicRepository.deleteAll();
//        classGroupRepository.deleteAll();
//        cohortRepository.deleteAll();
//        majorRepository.deleteAll();
//        facultyRepository.deleteAll();
//        programVersionRepository.deleteAll();
//        log.warn("=== HOÀN THÀNH XÓA DỮ LIỆU ===");
//    }
//
//    public void createAllData() {
//        log.info("=== TẠO MỚI DỮ LIỆU ===");
//        programInitializer.initProgramVersions();
//        facultyInitializer.initFaculties();
//        majorInitializer.initMajors();
//        cohortInitializer.initCohorts();
//        classGroupInitializer.initClassGroups();
//        topicInitializer.initTopics();
//        log.info("=== HOÀN THÀNH TẠO DỮ LIỆU ===");
//    }
}