package com.resolvenow.assignment.service;

import com.resolvenow.assignment.dto.AssignmentRequest;
import com.resolvenow.assignment.dto.AssignmentResponse;
import com.resolvenow.assignment.entity.Assignment;
import com.resolvenow.assignment.exception.ResourceNotFoundException;
import com.resolvenow.assignment.repository.AssignmentRepository;
import com.resolvenow.assignment.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pure Unit Test suite for AssignmentServiceImpl using Mockito.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AssignmentService Business Logic Unit Tests")
class AssignmentServiceImplTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private RestTemplate restTemplate;

    private AssignmentServiceImpl assignmentService;

    @BeforeEach
    void setUp() {
        assignmentService = new AssignmentServiceImpl(
                assignmentRepository,
                departmentRepository,
                restTemplate,
                "http://localhost:8084/notifications"
        );
    }

    @Nested
    @DisplayName("Create Assignment Tests")
    class CreateAssignmentTests {

        @Test
        @DisplayName("Should create assignment with auto-generated agent tag and send notification")
        void testCreateAssignment_Success() {
            AssignmentRequest request = new AssignmentRequest();
            request.setComplaintId(10L);
            request.setDepartment("TECHNICAL");
            request.setPriority("HIGH");

            Assignment saved = new Assignment();
            saved.setId(1L);
            saved.setComplaintId(10L);
            saved.setDepartment("TECHNICAL");
            saved.setAssignedTo("Agent-TEC-101");
            saved.setStatus("ASSIGNED");
            saved.setAssignedAt(LocalDateTime.now());

            when(assignmentRepository.save(any(Assignment.class))).thenReturn(saved);

            AssignmentResponse response = assignmentService.createAssignment(request);

            assertNotNull(response);
            assertEquals(1L, response.getId());
            assertEquals(10L, response.getComplaintId());
            assertEquals("TECHNICAL", response.getDepartment());
            assertEquals("ASSIGNED", response.getStatus());
            assertNotNull(response.getAssignedTo());

            verify(assignmentRepository, times(1)).save(any(Assignment.class));
            verify(restTemplate, times(1)).postForObject(eq("http://localhost:8084/notifications"), any(), eq(Object.class));
        }
    }

    @Nested
    @DisplayName("Query Assignment Tests")
    class QueryAssignmentTests {

        @Test
        @DisplayName("Should return assignment by ID when exists")
        void testGetAssignmentById_Success() {
            Assignment assignment = new Assignment();
            assignment.setId(5L);
            assignment.setComplaintId(20L);
            assignment.setDepartment("BILLING");
            assignment.setAssignedTo("Agent-BIL-005");
            assignment.setStatus("ASSIGNED");

            when(assignmentRepository.findById(5L)).thenReturn(Optional.of(assignment));

            AssignmentResponse response = assignmentService.getAssignmentById(5L);

            assertNotNull(response);
            assertEquals(5L, response.getId());
            assertEquals("BILLING", response.getDepartment());
            verify(assignmentRepository, times(1)).findById(5L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when assignment not found")
        void testGetAssignmentById_NotFound() {
            when(assignmentRepository.findById(404L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> assignmentService.getAssignmentById(404L));
            verify(assignmentRepository, times(1)).findById(404L);
        }

        @Test
        @DisplayName("Should return assignments by department")
        void testGetAssignmentsByDepartment() {
            Assignment a1 = new Assignment();
            a1.setId(1L);
            a1.setComplaintId(11L);
            a1.setDepartment("TECHNICAL");

            Assignment a2 = new Assignment();
            a2.setId(2L);
            a2.setComplaintId(12L);
            a2.setDepartment("TECHNICAL");

            when(assignmentRepository.findByDepartment("TECHNICAL")).thenReturn(List.of(a1, a2));

            List<AssignmentResponse> results = assignmentService.getAssignmentsByDepartment("TECHNICAL");

            assertEquals(2, results.size());
            verify(assignmentRepository, times(1)).findByDepartment("TECHNICAL");
        }

        @Test
        @DisplayName("Should update assignment status to RESOLVED")
        void testUpdateAssignmentStatus() {
            Assignment assignment = new Assignment();
            assignment.setId(1L);
            assignment.setComplaintId(10L);
            assignment.setDepartment("GENERAL_SUPPORT");
            assignment.setStatus("ASSIGNED");

            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
            when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));

            AssignmentResponse response = assignmentService.updateAssignmentStatus(1L, "RESOLVED");

            assertEquals("RESOLVED", response.getStatus());
            verify(assignmentRepository, times(1)).save(assignment);
        }
    }
}
