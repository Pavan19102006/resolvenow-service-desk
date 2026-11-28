package com.resolvenow.notification.service;

import com.resolvenow.notification.dto.NotificationRequest;
import com.resolvenow.notification.dto.NotificationResponse;
import com.resolvenow.notification.entity.Notification;
import com.resolvenow.notification.exception.ResourceNotFoundException;
import com.resolvenow.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pure Unit Test suite for NotificationServiceImpl using Mockito.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService Business Logic Unit Tests")
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(notificationRepository);
    }

    @Nested
    @DisplayName("Create & Retrieve Notification Tests")
    class CreateAndRetrieveTests {

        @Test
        @DisplayName("Should create and return notification")
        void testCreateNotification_Success() {
            NotificationRequest request = new NotificationRequest(1L, 10L, "Ticket Assigned", "ASSIGNMENT");

            Notification saved = new Notification();
            saved.setId(1L);
            saved.setUserId(1L);
            saved.setComplaintId(10L);
            saved.setMessage("Ticket Assigned");
            saved.setType("ASSIGNMENT");
            saved.setRead(false);
            saved.setCreatedAt(LocalDateTime.now());

            when(notificationRepository.save(any(Notification.class))).thenReturn(saved);

            NotificationResponse response = notificationService.createNotification(request);

            assertNotNull(response);
            assertEquals(1L, response.getId());
            assertEquals("Ticket Assigned", response.getMessage());
            assertFalse(response.isRead());
            verify(notificationRepository, times(1)).save(any(Notification.class));
        }

        @Test
        @DisplayName("Should return notification by ID")
        void testGetNotificationById_Found() {
            Notification n = new Notification();
            n.setId(99L);
            n.setUserId(2L);
            n.setMessage("System Notice");
            n.setType("SYSTEM");
            n.setCreatedAt(LocalDateTime.now());

            when(notificationRepository.findById(99L)).thenReturn(Optional.of(n));

            NotificationResponse response = notificationService.getNotificationById(99L);

            assertNotNull(response);
            assertEquals(99L, response.getId());
            verify(notificationRepository, times(1)).findById(99L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when notification not found")
        void testGetNotificationById_NotFound() {
            when(notificationRepository.findById(404L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> notificationService.getNotificationById(404L));
            verify(notificationRepository, times(1)).findById(404L);
        }

        @Test
        @DisplayName("Should return unread notifications by user ID")
        void testGetUnreadNotificationsByUserId() {
            Notification n1 = new Notification();
            n1.setId(1L);
            n1.setUserId(1L);
            n1.setRead(false);
            n1.setMessage("Msg 1");
            n1.setType("INFO");
            n1.setCreatedAt(LocalDateTime.now());

            when(notificationRepository.findByUserIdAndReadFalse(1L)).thenReturn(List.of(n1));

            List<NotificationResponse> unread = notificationService.getUnreadNotificationsByUserId(1L);

            assertEquals(1, unread.size());
            assertFalse(unread.get(0).isRead());
            verify(notificationRepository, times(1)).findByUserIdAndReadFalse(1L);
        }

        @Test
        @DisplayName("Should mark all unread notifications as read")
        void testMarkAllAsRead() {
            Notification n1 = new Notification();
            n1.setId(1L);
            n1.setUserId(1L);
            n1.setRead(false);

            when(notificationRepository.findByUserIdAndReadFalse(1L)).thenReturn(List.of(n1));
            when(notificationRepository.saveAll(anyList())).thenReturn(List.of(n1));

            assertDoesNotThrow(() -> notificationService.markAllAsRead(1L));

            assertTrue(n1.isRead());
            verify(notificationRepository, times(1)).saveAll(anyList());
        }
    }
}
