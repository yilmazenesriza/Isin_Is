package com.isininis.auth;

import com.isininis.domain.UserAccount;
import com.isininis.repo.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SubscriptionService {
    public static final BigDecimal MONTHLY_PRICE_TRY = new BigDecimal("49.99");

    private final CurrentUser currentUser;
    private final UserAccountRepository users;

    public SubscriptionService(CurrentUser currentUser, UserAccountRepository users) {
        this.currentUser = currentUser;
        this.users = users;
    }

    public boolean active(UserAccount user) {
        return user != null
                && user.getSubscriptionUntil() != null
                && user.getSubscriptionUntil().isAfter(Instant.now());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> current() {
        return view(currentUser.require());
    }

    @Transactional
    public Map<String, Object> rememberInterest() {
        UserAccount user = currentUser.require();
        if (!active(user) && user.getSubscriptionInterestAt() == null) {
            user.setSubscriptionInterestAt(Instant.now());
            users.save(user);
        }
        return view(user);
    }

    private Map<String, Object> view(UserAccount user) {
        boolean paid = active(user);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("priceTry", MONTHLY_PRICE_TRY);
        body.put("paid", paid);
        body.put("until", paid ? user.getSubscriptionUntil().toString() : null);
        body.put("cancelAtPeriodEnd", paid && user.isSubscriptionCancelAtPeriodEnd());
        body.put("interested", user.getSubscriptionInterestAt() != null);
        body.put("checkoutOpen", false);
        return body;
    }
}
