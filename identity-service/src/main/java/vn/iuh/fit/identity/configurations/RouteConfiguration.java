package vn.iuh.fit.identity.configurations;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import vn.iuh.fit.identity.handlers.AuthHandler;
import vn.iuh.fit.identity.handlers.KafkaTestHandler;
import vn.iuh.fit.identity.handlers.PermissionHanler;
import vn.iuh.fit.identity.handlers.RoleHandle;
import vn.iuh.fit.identity.handlers.UserHandler;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RouteConfiguration.java
 * @date 5/7/2025 5:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
@RequiredArgsConstructor
public class RouteConfiguration {
        private final AuthHandler authHandler;
        private final PermissionHanler permissionHanler;
        private final RoleHandle roleHandle;
        private final UserHandler userHandler;
        private final KafkaTestHandler kafkaTestHandler;

        @SneakyThrows
        @Bean
        public RouterFunction<ServerResponse> userRoutes() {
                return RouterFunctions.nest(
                                path("/api/v1/auth"),
                                RouterFunctions
                                                .route(GET(""), authHandler::homeController)
                                                .andRoute(POST("/signIn"), authHandler::signIn)
                                                .andRoute(POST("/introspect"), authHandler::introspect)
                                                .andRoute(GET("/account"), authHandler::getAccount)
                                                .andRoute(POST("/signOut"), authHandler::signOut)
                                                .andRoute(POST("/refresh"), authHandler::refreshToken)
                                                .andRoute(POST("/activation/otp/send"), authHandler::sendActivationOtp)
                                                .andRoute(POST("/activation/otp/verify"),
                                                                authHandler::verifyActivationOtp)
                                                .andRoute(POST("/forgot-password/otp/send"),
                                                                authHandler::sendForgotPasswordOtp)
                                                .andRoute(GET("/forgot-password/otp/resend-cooldown"),
                                                                authHandler::getResendCooldown)
                                                .andRoute(GET("/forgot-password/otp/verified-status"),
                                                                authHandler::checkVerifiedStatus)
                                                .andRoute(POST("/forgot-password/otp/verify"),
                                                                authHandler::verifyForgotPasswordOtp)
                                                .andRoute(POST("/forgot-password/reset"), authHandler::resetPassword)
                                                .andRoute(POST("/change-password"), authHandler::changePassword)
                                                .andRoute(GET("/roles-to-permissions"),
                                                                authHandler::getRolesToPermissions));
        }

        @SneakyThrows
        @Bean
        public RouterFunction<ServerResponse> kafkaTestRoutes() {
                return RouterFunctions.nest(
                                path("/api/v1/kafka-test"),
                                RouterFunctions
                                                .route(POST("/send-email"), kafkaTestHandler::sendTestEmail));
        }

        @SneakyThrows
        @Bean
        public RouterFunction<ServerResponse> permissionRoutes() {
                return RouterFunctions.nest(
                                path("/api/v1/permissions"),
                                RouterFunctions
                                                .route(GET(""), permissionHanler::getPermissions)
                                                .andRoute(GET("/all-permissions-roles"),
                                                                permissionHanler::getAllPermissionsAndRoles));
        }

        @SneakyThrows
        @Bean
        public RouterFunction<ServerResponse> rolesRoutes() {
                return RouterFunctions.nest(
                                path("/api/v1/roles"),
                                RouterFunctions
                                                .route(GET(""), roleHandle::getAllRoles)
                                                .andRoute(POST("/assignable"), roleHandle::assignPermissions)
                                                .andRoute(GET("/{id}"), roleHandle::finById));
        }

        @SneakyThrows
        @Bean
        public RouterFunction<ServerResponse> fileRoutes() {
                return RouterFunctions.nest(
                                path("/api/v1/users"),
                                RouterFunctions
                                                .route(POST(""), userHandler::saveStudent)
                                                .andRoute(GET("/getAllUser"), userHandler::getAllUsers)
                                                .andRoute(DELETE("/deleteUser/{id}"), userHandler::deleteUser)
                                                .andRoute(PUT("/updateUser/{id}"), userHandler::updateUser)
                                                .andRoute(PUT("/student/{id}"), userHandler::updateStudent)
                                                .andRoute(POST("/saveStudents"), userHandler::saveStudents)
                                                .andRoute(GET("/getAllStudent"), userHandler::getAllStudents)
                                                .andRoute(GET("/filter"), userHandler::filterUsers)
                                                .andRoute(POST("/saveInstructors"), userHandler::saveInstructors)
                                                .andRoute(POST("/save-committee-members"),
                                                                userHandler::saveCommitteeMembers)
                                                .andRoute(POST("/save-lecturers"), userHandler::saveLecturers)
                                                .andRoute(PUT("/{id}/roles/instructors"),
                                                                userHandler::assignInstructorRoleToLecturer)
                                                .andRoute(GET("/getAllInstructors"), userHandler::getAllInstructors)
                                                .andRoute(GET("/lecturers"), userHandler::getByLecturer)
                                                .andRoute(GET("/lecturers/available-for-instructor"),
                                                                userHandler::getAvailableLecturersForInstructor)
                                                .andRoute(GET("/lecturers/available-for-committee-member"),
                                                                userHandler::getAvailableLecturersForCommitteeMember)
                                                .andRoute(GET("/lecturers/{id}"), userHandler::getLecturerById)
                                                .andRoute(POST("/lecturers"), userHandler::createLecturer)
                                                .andRoute(PUT("/lecturers/{id}"), userHandler::updateLecturer)
                                                .andRoute(GET("/committee-members/faculty/{facultyId}"),
                                                                userHandler::getCommitteeMembers)
                                                .andRoute(GET("/committee-members/available/{committeeId}"),
                                                                userHandler::getAvailableCommitteeMembers)
                                                .andRoute(GET("/committee-members/faculty/{facultyId}/available"),
                                                                userHandler::getAvailableCommitteeMembersByFaculty)
                                                .andRoute(GET("/committee-members/{id}"),
                                                                userHandler::getCommitteeMemberById)
                                                .andRoute(GET("/filter-instructors"), userHandler::filterInstructors)
                                                .andRoute(GET("/getAllInstructorsRegistrationPeriod"),
                                                                userHandler::getAllInstructorsRegistrationPeriod)
                                                .andRoute(GET("/instructors/not-in-period/{periodId}"),
                                                                userHandler::getInstructorsNotInPeriod)
                                                .andRoute(POST("/create-account-departments"),
                                                                userHandler::createAccountDepartments)
                                                .andRoute(GET("/student/{id}"), userHandler::getStudentById)
                                                .andRoute(POST("/create-instructor"), userHandler::createInstructor)
                                                .andRoute(POST("/create-committee-member"),
                                                                userHandler::createCommitteeMember)
                                                .andRoute(POST("/external-instructors"),
                                                                userHandler::createExternalInstructor)
                                                .andRoute(GET("/instructor/{id}"), userHandler::getInstructorById)
                                                .andRoute(PUT("/update-instructor/{id}"), userHandler::updateInstructor)
                                                .andRoute(PUT("/update-instructor/{id}/degrees"),
                                                                userHandler::updateDegreesInstructor)
                                                .andRoute(PUT("/committee-members/status"),
                                                                userHandler::updateCommitteeMemberStatus)
                                                .andRoute(DELETE("/{id}"), userHandler::deleteUserById)
                                                .andRoute(GET("/{id}"), userHandler::getUserById));
        }
}
