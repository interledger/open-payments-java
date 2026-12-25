package org.interledger.openpayments.util.testing;

import org.interledger.openpayments.model.common.Amount;
import org.interledger.openpayments.model.grant.*;
import org.interledger.openpayments.model.incomingpayment.IncomingPayment;
import org.interledger.openpayments.model.key.Ed25519Keys;
import org.interledger.openpayments.model.key.Ed25519PublicKey;
import org.interledger.openpayments.model.outgoingpayment.OutgoingPayment;
import org.interledger.openpayments.model.outgoingpayment.OutgoingPaymentGrantSpentAmounts;
import org.interledger.openpayments.model.payment.Payment;
import org.interledger.openpayments.model.quote.Quote;
import org.interledger.openpayments.model.walletaddress.WalletAddress;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.Set;

/**
 * TestModels - Shared test data factory for Open Payments objects.
 *
 * <p>Provides reusable, pre-configured model instances and constant URLs used across unit tests.
 * All created objects reflect valid, realistic structures as expected by the Open Payments API.</p>
 *
 * <p>Centralizes test data to ensure consistency, avoid duplication, and make test intent clearer.</p>
 */
public final class TestModels {
    public static final String TEST_URL = "https://api.example.com/";
    private static final String AUTH_URL = "https://api.example.com/auth";
    private static final String WALLET_ADDRESS_URL = TEST_URL + "johndoe";
    private static final String OUTGOING_PAYMENT_URL = TEST_URL + "outgoing-payment/1";
    private static final String INCOMING_PAYMENT_URL = TEST_URL + "incoming-payment/1";

    public static WalletAddress createWalletAddress() {
        var walletAddress = new WalletAddress();
        walletAddress.setId(WALLET_ADDRESS_URL);
        walletAddress.setResourceServer(TEST_URL);
        walletAddress.setAuthServer(AUTH_URL);
        walletAddress.setAssetScale(1);
        walletAddress.setAssetCode("USD");
        return walletAddress;
    }

    public static Ed25519Keys createKeys() {
        var keys = new Ed25519Keys();
        var key = new Ed25519PublicKey();
        key.setAlg("EdDSA");
        key.setX("X");
        key.setKid("kid");
        key.setCrv("Ed25519");
        key.setUse("sig");
        key.setKty("OKP");
        keys.setKeys(Set.of(key));
        return keys;
    }

    public static Quote createQuote() {
        var quote = new Quote();
        quote.setDebitAmount(Amount.build(BigDecimal.valueOf(100), "USD"));
        return quote;
    }

    public static OutgoingPayment createOutgoingPayment() {
        var outgoingPayment = new OutgoingPayment();
        var accessContinue = new AccessContinue();
        accessContinue.setUri(URI.create(OUTGOING_PAYMENT_URL));
        var accessToken = new AccessToken();
        accessToken.setToken("token");
        accessContinue.setAccess(accessToken);
        outgoingPayment.setPaymentContinue(accessContinue);
        outgoingPayment.setToken("token");
        var interact = new InteractContinue();
        interact.setRedirect(URI.create(AUTH_URL + "/interact/1"));
        interact.setToken("finish");
        outgoingPayment.setInteract(interact);
        return outgoingPayment;
    }

    public static IncomingPayment createIncomingPayment() {
        var incomingPayment = new IncomingPayment();
        incomingPayment.setId(URI.create(INCOMING_PAYMENT_URL));
        incomingPayment.setCreatedAt(Instant.now());
        return incomingPayment;
    }

    public static Grant createGrantForQuote() {
        return createGrant(AccessItemType.quote, Set.of(AccessAction.read, AccessAction.create));
    }

    public static Grant createGrantForIncomingPayment() {
        return createGrant(AccessItemType.incomingPayment, Set.of(AccessAction.read, AccessAction.complete, AccessAction.create));
    }

    public static Grant createGrant(AccessItemType type, Set<AccessAction> actions) {
        var grant = new Grant();
        var access = new AccessToken();
        access.setToken("token");
        var accessItem = new AccessItem();
        accessItem.setAccessType(type);
        accessItem.setActions(actions);
        access.setAccess(Set.of(accessItem));
        grant.setAccess(access);
        grant.setAccessContinue(new AccessContinue());
        return grant;
    }

    public static PendingGrant createPendingGrant() {
        var pendingGrant = new PendingGrant();
        var accessContinue = new AccessContinue();
        accessContinue.setUri(URI.create(AUTH_URL + "/continue/1"));
        var accessToken = new AccessToken();
        accessToken.setToken("continue-token");
        accessContinue.setAccess(accessToken);
        pendingGrant.setGrantContinue(accessContinue);
        var interact = new InteractContinue();
        interact.setRedirect(URI.create(AUTH_URL + "/interact/1"));
        interact.setToken("finish");
        pendingGrant.setInteract(interact);
        return pendingGrant;
    }

    public static Grant createGrantForSubject() {
        var grant = new Grant();
        grant.setSubject(Subject.walletAddress(URI.create(WALLET_ADDRESS_URL)));
        grant.setAccessContinue(new AccessContinue());
        return grant;
    }

    public static Grant createGrantForOutgoingPayment() {
        return createGrant(AccessItemType.outgoingPayment, Set.of(AccessAction.read, AccessAction.create));
    }

    public static OutgoingPaymentGrantSpentAmounts createGrantSpentAmounts() {
        var spent = new OutgoingPaymentGrantSpentAmounts();
        spent.setSpentDebitAmount(Amount.build(BigDecimal.valueOf(26), "USD"));
        spent.setSpentReceiveAmount(Amount.build(BigDecimal.valueOf(25), "USD"));
        return spent;
    }

    public static Payment createPayment() {
        var payment = new Payment();
        payment.setCreatedAt(Instant.now());
        payment.setId(URI.create(TEST_URL));
        return payment;
    }
}
