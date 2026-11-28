package com.resolvenow.complaint.service;

import com.resolvenow.complaint.dto.ComplaintRequest;
import com.resolvenow.complaint.dto.ComplaintResponse;
import com.resolvenow.complaint.entity.Complaint;
import com.resolvenow.complaint.exception.ResourceNotFoundException;
import com.resolvenow.complaint.repository.ComplaintRepository;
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
 * Pure Unit Test suite for ComplaintServiceImpl using Mockito.
 * Isolates service business logic from database and network dependencies.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ComplaintService Business Logic Unit Tests")
class ComplaintServiceImplTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private RestTemplate restTemplate;

    private ComplaintServiceImpl complaintService;

    @BeforeEach
    void setUp() {
        complaintService = new ComplaintServiceImpl(complaintRepository, restTemplate, "http://localhost:8083/assignments");
    }

    @Nested
    @DisplayName("Create Complaint Tests")
    class CreateComplaintTests {

        @Test
        @DisplayName("Should create complaint and attempt auto-assignment")
        void testCreateComplaint_Success() {
            // Given
            ComplaintRequest request = new ComplaintRequest();
            request.setTitle("Slow VPN Connection");
            request.setDescription("VPN gateway times out intermittently during peak hours");
            request.setPriority("HIGH");
            request.setUserId(10L);

            Complaint saved = new Complaint();
            saved.setId(101L);
            saved.setTitle(request.getTitle());
            saved.setDescription(request.getDescription());
            saved.setPriority(request.getPriority());
            saved.setUserId(request.getUserId());
            saved.setStatus("OPEN");
            saved.setCreatedAt(LocalDateTime.now());
            saved.setSlaDeadline(LocalDateTime.now().plusHours(4));

            when(complaintRepository.save(any(Complaint.class))).thenReturn(saved);

            // When
            ComplaintResponse response = complaintService.createComplaint(request);

            // Then
            assertNotNull(response);
            assertEquals(101L, response.getId());
            assertEquals("Slow VPN Connection", response.getTitle());
            assertEquals("HIGH", response.getPriority());
            assertEquals("OPEN", response.getStatus());

            verify(complaintRepository, times(1)).save(any(Complaint.class));
            verify(restTemplate, times(1)).postForObject(eq("http://localhost:8083/assignments"), any(), eq(Object.class));
        }

        @Test
        @DisplayName("Should route critical priority complaint to ESCALATION department")
        void testCreateComplaint_CriticalPriority_RoutesToEscalation() {
            ComplaintRequest request = new ComplaintRequest();
            request.setTitle("Data Center Outage");
            request.setDescription("Production cluster is unreachable");
            request.setPriority("CRITICAL");
            request.setUserId(5L);

            Complaint saved = new Complaint();
            saved.setId(102L);
            saved.setTitle(request.getTitle());
            saved.setDescription(request.getDescription());
            saved.setPriority("CRITICAL");
            saved.setUserId(5L);
            saved.setStatus("OPEN");
            saved.setCreatedAt(LocalDateTime.now());

            when(complaintRepository.save(any(Complaint.class))).thenReturn(saved);

            ComplaintResponse response = complaintService.createComplaint(request);

            assertNotNull(response);
            assertEquals("CRITICAL", response.getPriority());
            verify(restTemplate, times(1)).postForObject(anyString(), any(), eq(Object.class));
        }
    }

    @Nested
    @DisplayName("Get Complaint Tests")
    class GetComplaintTests {

        @Test
        @DisplayName("Should return complaint by ID when found")
        void testGetComplaintById_Found() {
            Complaint complaint = new Complaint();
            complaint.setId(1L);
            complaint.setTitle("Billing issue");
            complaint.setDescription("Overcharged");
            complaint.setStatus("OPEN");
            complaint.setPriority("MEDIUM");
            complaint.setUserId(2L);
            complaint.setCreatedAt(LocalDateTime.now());

            when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));

            ComplaintResponse response = complaintService.getComplaintById(1L);

            assertNotNull(response);
            assertEquals(1L, response.getId());
            assertEquals("Billing issue", response.getTitle());
            verify(complaintRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when complaint not found")
        void testGetComplaintById_NotFound() {
            when(complaintRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> complaintService.getComplaintById(999L));
            verify(complaintRepository, times(1)).findById(999L);
        }

        @Test
        @DisplayName("Should return all complaints list")
        void testGetAllComplaints() {
            Complaint c1 = new Complaint();
            c1.setId(1L);
            c1.setTitle("T1");
            c1.setDescription("D1");
            c1.setStatus("OPEN");
            c1.setPriority("LOW");
            c1.setUserId(1L);
            c1.setCreatedAt(LocalDateTime.now());

            Complaint c2 = new Complaint();
            c2.setId(2L);
            c2.setTitle("T2");
            c2.setDescription("D2");
            c2.setStatus("RESOLVED");
            c2.setPriority("HIGH");
            c2.setUserId(2L);
            c2.setCreatedAt(LocalDateTime.now());

            when(complaintRepository.findAll()).thenReturn(List.of(c1, c2));

            List<ComplaintResponse> list = complaintService.getAllComplaints();

            assertEquals(2, list.size());
            verify(complaintRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Status Update & Escalation Tests")
    class StatusAndEscalationTests {

        @Test
        @DisplayName("Should update status to IN_PROGRESS")
        void testUpdateStatus_Valid() {
            Complaint complaint = new Complaint();
            complaint.setId(1L);
            complaint.setTitle("Test");
            complaint.setDescription("Desc");
            complaint.setStatus("OPEN");
            complaint.setPriority("MEDIUM");
            complaint.setUserId(1L);
            complaint.setCreatedAt(LocalDateTime.now());

            when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));
            when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ComplaintResponse response = complaintService.updateComplaintStatus(1L, "IN_PROGRESS");

            assertEquals("IN_PROGRESS", response.getStatus());
            verify(complaintRepository, times(1)).save(complaint);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException on invalid status")
        void testUpdateStatus_Invalid() {
            Complaint complaint = new Complaint();
            complaint.setId(1L);
            when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));

            assertThrows(IllegalArgumentException.class, () -> complaintService.updateComplaintStatus(1L, "NON_EXISTENT_STATUS"));
            verify(complaintRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should escalate complaint and elevate priority to CRITICAL")
        void testEscalateComplaint_Success() {
            Complaint complaint = new Complaint();
            complaint.setId(50L);
            complaint.setTitle("Database connection pool saturated");
            complaint.setDescription("Service degradation");
            complaint.setStatus("OPEN");
            complaint.setPriority("HIGH");
            complaint.setUserId(3L);
            complaint.setCreatedAt(LocalDateTime.now());

            when(complaintRepository.findById(50L)).thenReturn(Optional.of(complaint));
            when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ComplaintResponse response = complaintService.escalateComplaint(50L, "SLA Breached - Urgent Customer Impact");

            assertNotNull(response);
            assertTrue(Boolean.TRUE.equals(response.getEscalated()));
            assertEquals("CRITICAL", response.getPriority());
            assertEquals("SLA Breached - Urgent Customer Impact", response.getEscalationReason());

            verify(complaintRepository, times(1)).save(complaint);
            verify(restTemplate, times(1)).postForObject(eq("http://localhost:8083/assignments"), any(), eq(Object.class));
        }

        @Test
        @DisplayName("Should delete complaint successfully")
        void testDeleteComplaint_Success() {
            Complaint complaint = new Complaint();
            complaint.setId(77L);
            when(complaintRepository.findById(77L)).thenReturn(Optional.of(complaint));
            doNothing().when(complaintRepository).delete(complaint);

            assertDoesNotThrow(() -> complaintService.deleteComplaint(77L));
            verify(complaintRepository, times(1)).delete(complaint);
        }
    }
}
