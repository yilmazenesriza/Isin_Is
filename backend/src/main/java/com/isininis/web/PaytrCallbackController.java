package com.isininis.web;

import com.isininis.auth.SubscriptionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaytrCallbackController {
    private final SubscriptionService subscriptions;

    public PaytrCallbackController(SubscriptionService subscriptions) {
        this.subscriptions = subscriptions;
    }

    @PostMapping(value = "/api/paytr/bildirim", produces = MediaType.TEXT_PLAIN_VALUE)
    public String notify(@RequestParam(value = "merchant_oid", required = false) String merchantOid,
                         @RequestParam(value = "status", required = false) String status,
                         @RequestParam(value = "total_amount", required = false) String totalAmount,
                         @RequestParam(value = "hash", required = false) String hash) {
        return subscriptions.handleCallback(
                merchantOid == null ? "" : merchantOid,
                status == null ? "" : status,
                totalAmount == null ? "" : totalAmount,
                hash == null ? "" : hash);
    }
}
