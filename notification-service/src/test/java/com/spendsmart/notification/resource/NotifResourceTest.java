package com.spendsmart.notification.resource;

import com.spendsmart.notification.dto.NotificationRequest;
import com.spendsmart.notification.entity.Notification;
import com.spendsmart.notification.service.NotifService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotifResourceTest {

    private NotifService service;
    private NotifResource resource;

    @BeforeEach
    void setUp() {
        service = mock(NotifService.class);
        resource = new NotifResource(service);
    }

    @Test
    void createMapsRequestToNotificationAndSendsIt() {
        NotificationRequest request = new NotificationRequest(
                7L,
                "SYSTEM",
                "INFO",
                "Welcome",
                "Account created",
                42,
                "USER",
                true,
                false
        );
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        ResponseEntity<?> response = resource.create(request);

        assertThat(response.getBody()).isEqualTo("Sent");
        verify(service).send(captor.capture());
        Notification sent = captor.getValue();
        assertThat(sent.getRecipientId()).isEqualTo(7L);
        assertThat(sent.getType()).isEqualTo("SYSTEM");
        assertThat(sent.getSeverity()).isEqualTo("INFO");
        assertThat(sent.getTitle()).isEqualTo("Welcome");
        assertThat(sent.getMessage()).isEqualTo("Account created");
        assertThat(sent.getRelatedId()).isEqualTo(42);
        assertThat(sent.getRelatedType()).isEqualTo("USER");
        assertThat(sent.isRead()).isTrue();
        assertThat(sent.isAcknowledged()).isFalse();
    }

    @Test
    void getByRecipientReturnsServiceNotifications() {
        Notification notification = new Notification();
        when(service.getByRecipient(7L)).thenReturn(List.of(notification));

        List<Notification> result = resource.getByRecipient(7L);

        assertThat(result).containsExactly(notification);
    }

    @Test
    void markAsReadReturnsConfirmation() {
        ResponseEntity<?> response = resource.markAsRead(10L);

        assertThat(response.getBody()).isEqualTo("Marked as read");
        verify(service).markAsRead(10L);
    }

    @Test
    void sendBulkDelegatesToService() {
        ResponseEntity<?> response = resource.sendBulk(List.of(1L, 2L), "Title", "Message");

        assertThat(response.getBody()).isEqualTo("Bulk sent");
        verify(service).sendBulk(List.of(1L, 2L), "Title", "Message");
    }
}
