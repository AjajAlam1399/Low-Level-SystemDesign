package com.lowLevelDesign.PaymentGateway;

import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Main {
    public static void main(String[] args) {
        Payment payment1 = new Payment("payment1",100.0,PAYMENT_MODE.UPI);
        PaymentService paymentService = new PaymentService();
        paymentService.processPayment(payment1,"http://localhost:3000/dev/paymentStatus");
        paymentService.processPayment(payment1,"http://localhost:3000/dev/paymentStatus");
    }
}

/*
    client -> payment -> paymentProviderRouter -> processPayment -> paymentIdempotency -> processpayment ->
    save paymentInDb -> webhookTrigger -> return response
* */

/*-----------------------------Enum-------------------------*/

enum PAYMENT_STATUS{
    CREATED,
    PROCESSING,
    SUCCESS,
    FAILED,
}

enum PAYMENT_MODE {
    UPI,
    WALLET ,
    CARD
}


/*-----------------------------Entity-------------------------*/

@Getter
class Payment {
    String paymentId;
    PAYMENT_STATUS paymentStatus;
    double paymentAmount;
    PAYMENT_MODE paymentMode;

    public Payment(String paymentId , double paymentAmount, PAYMENT_MODE paymentMode) {
        this.paymentId = paymentId;
        this.paymentAmount = paymentAmount;
        this.paymentMode = paymentMode;
        this.paymentStatus = PAYMENT_STATUS.CREATED;
    }
    public void updatePayment (PAYMENT_STATUS paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}

/*-----------------------------Repository-------------------------*/
interface PaymentHistory {
    public void save(Payment payment);
    public Payment get(String paymentId);
}

class inMemoryPaymentHistory implements PaymentHistory {
    private Map<String, Payment> payments = new ConcurrentHashMap<>();
    @Override
    public void save(Payment payment) {
        payments.put(payment.getPaymentId(), payment);
    }

    @Override
    public Payment get(String paymentId) {
        return payments.get(paymentId);
    }

}

/*-----------------------------Strategy-------------------------*/
interface PaymentProvider{
    boolean processPayment(Payment payment);
}

class RazorPayPaymentProvider implements PaymentProvider{
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("RazorPayPaymentProvider processing payment .......");
        return true;
    }
}

class StripePayPaymentProvider implements PaymentProvider{
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("StripePayPaymentProvider processing payment .......");
        return true;
    }
}

/*-----------------------------utils-------------------------*/
class PaymentProviderRouter{
    int roundRobinTurn;
    List<PaymentProvider> paymentProviders;
    public PaymentProviderRouter(){
        this.roundRobinTurn = 0;
        paymentProviders = List.of(new StripePayPaymentProvider(),new RazorPayPaymentProvider());
    }
    public synchronized PaymentProvider getPaymentProvider(){
        PaymentProvider paymentProvider = paymentProviders.get(roundRobinTurn);
        roundRobinTurn = (roundRobinTurn+1)%paymentProviders.size();
        return paymentProvider;
    }
}
class RetryPaymentHandler {
    private  static final int MAX_RETRY = 3;

    public boolean retryPayment (PaymentProvider paymentProvider,Payment payment){
        for(int i=0;i<MAX_RETRY;i++){
            if(paymentProvider.processPayment(payment)){
                return true;
            }
        }
        return false;
    }
}
class IdempotencyHandler {
    private final Map<String , Payment> idempotencyMap = new ConcurrentHashMap<>();

    public boolean isDuplicateRequest(String key){
        return idempotencyMap.containsKey(key);
    }

    public void register (Payment payment){
        idempotencyMap.put(payment.getPaymentId(),payment);
    }
    public Payment getPayment (String key){
        return idempotencyMap.get(key);
    }
}

class webhookHandler {

    public Payment triggerWebhook (String webhookUrl , Payment payment){
        System.out.println("webhook triggering "+webhookUrl);
        return payment;
    }
}

/*-----------------------------Service-------------------------*/

class PaymentService {

    private final PaymentProviderRouter router =  new PaymentProviderRouter();
    private final IdempotencyHandler idempotencyHandler =  new IdempotencyHandler();
    private final webhookHandler webhookHandler =  new webhookHandler();
    private final RetryPaymentHandler retryPaymentHandler =  new RetryPaymentHandler();
    private PaymentHistory paymentHistory;

    public PaymentService(){
        this.paymentHistory = new inMemoryPaymentHistory();
    }

    public PAYMENT_STATUS processPayment(Payment payment , String webhookUrl){
        if(idempotencyHandler.isDuplicateRequest(payment.getPaymentId())){
            System.out.println("duplicate Payment");
            return idempotencyHandler.getPayment(payment.getPaymentId()).getPaymentStatus();
        }
        idempotencyHandler.register(payment);
        PaymentProvider paymentProvider = router.getPaymentProvider();
        payment.updatePayment(PAYMENT_STATUS.PROCESSING);
        if(retryPaymentHandler.retryPayment(paymentProvider,payment)){
            payment.updatePayment(PAYMENT_STATUS.SUCCESS);
        }
        else{
            payment.updatePayment(PAYMENT_STATUS.FAILED);
        }
        paymentHistory.save(payment);
        webhookHandler.triggerWebhook(webhookUrl,payment);
        return payment.getPaymentStatus();
    }
}