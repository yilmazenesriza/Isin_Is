package com.isininis.auth;

import com.isininis.domain.UserAccount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SignupNotifyServiceTest {
    @Mock
    private JavaMailSender sender;

    @Mock
    private ObjectProvider<JavaMailSender> provider;

    @Test
    void sendsNewSignupToNotifyAddress() {
        when(provider.getIfAvailable()).thenReturn(sender);
        when(provider.getObject()).thenReturn(sender);
        SignupNotifyService service = new SignupNotifyService(
                provider, "isinis@isinis.com.tr", "secret", "yilmazenesriza@gmail.com");
        UserAccount account = new UserAccount();
        account.setEmail("yeni@example.com");

        service.registered(account, "E-posta");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(captor.capture());
        SimpleMailMessage mail = captor.getValue();
        assertEquals("yilmazenesriza@gmail.com", mail.getTo()[0]);
        assertEquals("İşin İş: yeni kayıt", mail.getSubject());
        assertTrue(mail.getText().contains("yeni@example.com"));
        assertTrue(mail.getText().contains("E-posta"));
    }

    @Test
    void skipsWhenMailPasswordMissing() {
        SignupNotifyService service = new SignupNotifyService(
                provider, "isinis@isinis.com.tr", "", "yilmazenesriza@gmail.com");
        UserAccount account = new UserAccount();
        account.setEmail("yeni@example.com");

        service.registered(account, "Google");

        verifyNoInteractions(provider);
        verify(sender, never()).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));
    }

    @Test
    void mailFailureDoesNotThrow() {
        when(provider.getIfAvailable()).thenReturn(sender);
        when(provider.getObject()).thenReturn(sender);
        doThrow(new IllegalStateException("smtp down")).when(sender).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));
        SignupNotifyService service = new SignupNotifyService(
                provider, "isinis@isinis.com.tr", "secret", "yilmazenesriza@gmail.com");
        UserAccount account = new UserAccount();
        account.setEmail("yeni@example.com");

        assertDoesNotThrow(() -> service.registered(account, "Google"));
    }
}
