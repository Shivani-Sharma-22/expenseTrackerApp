package com.spendsmart.notification.service;

import com.spendsmart.notification.entity.Notification;
import com.spendsmart.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotifServiceImplTest {

    private NotificationRepository repository;
    private NotifServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(NotificationRepository.class);
        service = new NotifServiceImpl(repository);
    }

    @Test
    void sendSavesNotification() {
        Notification notification = notification(1L, "INFO", "Hello");

        service.send(notification);

        verify(repository).save(notification);
    }

    @Test
    void sendBudgetAlertCreatesWarningForSmallAmount() {
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        service.sendBudgetAlert(7L, "Budget is close", 900);

        verify(repository).save(captor.capture());
        Notification saved = captor.getValue();
        assertThat(saved.getRecipientId()).isEqualTo(7L);
        assertThat(saved.getType()).isEqualTo("BUDGET_EXCEEDED");
        assertThat(saved.getSeverity()).isEqualTo("WARNING");
        assertThat(saved.getTitle()).isEqualTo("Budget Alert");
        assertThat(saved.getMessage()).isEqualTo("Budget is close");
    }

    @Test
    void sendBudgetAlertCreatesCriticalForLargeAmount() {
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        service.sendBudgetAlert(7L, "Budget exceeded", 1500);

        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getSeverity()).isEqualTo("CRITICAL");
    }

    @Test
    void sendBulkCreatesInfoNotificationForEveryRecipient() {
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        service.sendBulk(List.of(1L, 2L, 3L), "System", "Maintenance tonight");

        verify(repository, times(3)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(Notification::getRecipientId)
                .containsExactly(1L, 2L, 3L);
        assertThat(captor.getAllValues()).allSatisfy(notification -> {
            assertThat(notification.getTitle()).isEqualTo("System");
            assertThat(notification.getMessage()).isEqualTo("Maintenance tonight");
            assertThat(notification.getSeverity()).isEqualTo("INFO");
        });
    }

    @Test
    void markAsReadSetsReadAndSaves() {
        Notification notification = notification(1L, "INFO", "Hello");
        when(repository.findById(10L)).thenReturn(Optional.of(notification));

        service.markAsRead(10L);

        assertThat(notification.isRead()).isTrue();
        verify(repository).save(notification);
    }

    @Test
    void markAsReadThrowsWhenNotificationMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.markAsRead(99L))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void markAllReadUpdatesEveryNotificationForRecipient() {
        Notification first = notification(7L, "INFO", "First");
        Notification second = notification(7L, "INFO", "Second");
        when(repository.findByRecipientId(7L)).thenReturn(List.of(first, second));

        service.markAllRead(7L);

        assertThat(first.isRead()).isTrue();
        assertThat(second.isRead()).isTrue();
        verify(repository).saveAll(List.of(first, second));
    }

    @Test
    void acknowledgeSetsAcknowledgedAndSaves() {
        Notification notification = notification(1L, "INFO", "Hello");
        when(repository.findById(10L)).thenReturn(Optional.of(notification));

        service.acknowledge(10L);

        assertThat(notification.isAcknowledged()).isTrue();
        verify(repository).save(notification);
    }

    @Test
    void getByRecipientDelegatesToRepository() {
        List<Notification> notifications = List.of(notification(1L, "INFO", "Hello"));
        when(repository.findByRecipientId(1L)).thenReturn(notifications);

        List<Notification> result = service.getByRecipient(1L);

        assertThat(result).isEqualTo(notifications);
        verify(repository).findByRecipientId(1L);
    }

    @Test
    void getUnreadCountDelegatesToRepository() {
        when(repository.countByRecipientIdAndIsRead(1L, false)).thenReturn(4);

        int count = service.getUnreadCount(1L);

        assertThat(count).isEqualTo(4);
        verify(repository).countByRecipientIdAndIsRead(1L, false);
    }

    @Test
    void deleteNotificationDeletesById() {
        service.deleteNotification(10L);

        verify(repository).deleteById(10L);
    }

    @Test
    void getAllDelegatesToRepository() {
        List<Notification> notifications = List.of(notification(1L, "INFO", "Hello"));
        when(repository.findAll()).thenReturn(notifications);

        List<Notification> result = service.getAll();

        assertThat(result).isEqualTo(notifications);
        verify(repository).findAll();
    }

    private Notification notification(Long recipientId, String severity, String message) {
        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setType("SYSTEM");
        notification.setSeverity(severity);
        notification.setTitle("Title");
        notification.setMessage(message);
        return notification;
    }
}
