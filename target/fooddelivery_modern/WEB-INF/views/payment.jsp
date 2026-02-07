<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="pageTitle" value="Payment" scope="request" />
<%@ include file="header.jsp" %>

<div class="container" style="max-width: 600px; margin: 40px auto; background: #fff; padding: 30px; border-radius: 8px; box-shadow: 0 4px 6px rgba(0,0,0,0.1);">
    <h1 style="text-align: center; margin-bottom: 30px;">Payment</h1>

    <div style="background: #f8f9fa; padding: 20px; border-radius: 5px; margin-bottom: 25px; text-align: center;">
        <h3 style="margin: 0; color: #555;">Total Amount to Pay</h3>
        <h1 style="margin: 10px 0; color: #2ecc71;">&#8377;${sessionScope.cart.totalPrice}</h1>
    </div>

    <!-- Razorpay Payment Integration -->
    <div id="method-razorpay" style="text-align: center;">
        <p style="margin-bottom:15px;">Pay securely using UPI, Wallets, or Cards via Razorpay.</p>
        
        <div id="payment-status-message" style="display:none; padding: 10px; margin-bottom: 20px; border-radius: 5px;"></div>

        <button id="rzp-button1" class="btn" style="background: #2ecc71; color: white; border: none; padding: 10px 20px; font-size: 16px; cursor: pointer;">Pay Now</button>
        
        <!-- Hidden form to submit to backend after successful payment -->
        <form action="checkout" method="post" id="razorpay-form">
            <input type="hidden" name="paymentMode" value="Razorpay">
            <input type="hidden" name="razorpay_payment_id" id="razorpay_payment_id">
            <input type="hidden" name="razorpay_order_id" id="razorpay_order_id">
            <input type="hidden" name="razorpay_signature" id="razorpay_signature">
        </form>

        <div style="margin-top:20px;">
            <p style="font-size:0.9rem; color:#888;">Secure Payment by Razorpay</p>
            <p style="font-size:0.8rem; color:#aaa;">RBI Compliant &bull; 100% Safe</p>
        </div>
    </div>

</div>

<script src="https://checkout.razorpay.com/v1/checkout.js"></script>
<script>
    var statusDiv = document.getElementById('payment-status-message');
    var payButton = document.getElementById('rzp-button1');
    var isMockMode = ${not empty isMockMode ? isMockMode : false};

    // --- MOCK MODE HANDLING ---
    if (isMockMode) {
        // Overlay a banner
        var banner = document.createElement("div");
        banner.style.background = "#fff3cd";
        banner.style.color = "#856404";
        banner.style.padding = "10px";
        banner.style.marginBottom = "10px";
        banner.style.border = "1px solid #ffeeba";
        banner.style.borderRadius = "5px";
        banner.style.textAlign = "center";
        banner.innerText = "⚠️ Test Mode Active: Payment will be simulated.";
        document.getElementById('method-razorpay').insertBefore(banner, payButton);

        payButton.onclick = function(e) {
            e.preventDefault();
            payButton.disabled = true;
            payButton.innerText = "Processing Mock Payment...";
            
            setTimeout(function(){
                // Simulate Success
                document.getElementById('razorpay_payment_id').value = "pay_mock_" + new Date().getTime();
                document.getElementById('razorpay_order_id').value = "${razorpayOrderId}";
                document.getElementById('razorpay_signature').value = "mock_signature_bypass";
                
                statusDiv.style.display = 'block';
                statusDiv.style.background = '#d4edda';
                statusDiv.style.color = '#155724';
                statusDiv.innerText = "✅ Payment simulated successfully!";
                
                document.getElementById('razorpay-form').submit();
            }, 1000);
        };
        
        // Skip the rest of the Razorpay initialization
        throw new Error("Mock Mode Active - Skipping Razorpay Init"); 
    }

    // --- 1. Script Availability Check ---
    if (typeof Razorpay === 'undefined') {
        payButton.innerText = "Payment service unavailable. Please refresh or try again later.";
        payButton.disabled = true;
        payButton.style.background = "#ccc";
    }

    try {
        var options = {
            // --- 2. Checkout Options ---
            "key": "${razorpayKeyId}", 
            "amount": "${amount}", 
            "currency": "${currency}",
            "name": "FoodLoop",
            "description": "Payment for Order",
            "image": "https://cdn-icons-png.flaticon.com/512/706/706195.png",
            "order_id": "${razorpayOrderId}", 
            
            // --- 3. RBI Compliance: Handled by Razorpay (2FA, Tokenization) ---
            "handler": function (response){
                // --- 6. Success Handling ---
                statusDiv.style.display = 'block';
                statusDiv.style.background = '#d4edda';
                statusDiv.style.color = '#155724';
                statusDiv.innerText = "✅ Payment successful";
                
                payButton.style.display = 'none';

                // Submit to Backend for Signature Verification
                document.getElementById('razorpay_payment_id').value = response.razorpay_payment_id;
                document.getElementById('razorpay_order_id').value = response.razorpay_order_id;
                document.getElementById('razorpay_signature').value = response.razorpay_signature;
                document.getElementById('razorpay-form').submit();
            },
            "prefill": {
                "name": "${sessionScope.user.username}",
                "email": "${sessionScope.user.email}",
                "contact": "${sessionScope.user.mobile}"
            },
            "theme": {
                "color": "#2ecc71"
            },
            "modal": {
                "ondismiss": function(){
                    if (statusDiv.innerText.indexOf("Payment successful") === -1) {
                         console.log('Payment Checkpoint: Modal Dismissed');
                    }
                }
            }
        };
        
        // --- 5. Error Handling: Missing Order ID ---
        if (!options.order_id || options.order_id.trim() === "") {
             statusDiv.style.display = 'block';
             statusDiv.style.background = '#f8d7da';
             statusDiv.style.color = '#721c24';
             statusDiv.innerText = "Payment initialization failed. Please retry.";
             payButton.disabled = true;
             payButton.style.background = "#ccc";
        }

        var rzp1 = new Razorpay(options);
        
        rzp1.on('payment.failed', function (response){
            var msg = "";
            var reason = response.error.reason;
            var step = response.error.step;
            
            // --- 5. Error Handling Mappings ---
            if (reason === 'input_validation_failed' || response.error.code === 'BAD_REQUEST_ERROR') {
                 msg = "Invalid card details.";
            } else if (step === 'payment_authentication' || reason === 'payment_verification_failed') {
                 msg = "Authentication failed. Please retry.";
            } else if (reason === 'payment_declined') {
                 msg = "Bank declined. Check funds or limits.";
            } else {
                 msg = "Payment service error. Please refresh.";
            }
            
            // Log for debugging (Requirement 6)
            console.error("Payment Failed: " + JSON.stringify(response.error));

            statusDiv.style.display = 'block';
            statusDiv.style.background = '#f8d7da';
            statusDiv.style.color = '#721c24';
            statusDiv.innerText = msg;
        });

        // --- 1. Button Binding ---
        payButton.onclick = function(e){
            e.preventDefault();
            // Clear previous messages
            statusDiv.style.display = 'none';
            rzp1.open();
        }

    } catch (err) {
        // --- 5. Error Handling: Initialization Failure ---
        console.error("Razorpay Init Error", err);
        statusDiv.style.display = 'block';
        statusDiv.style.background = '#f8d7da';
        statusDiv.style.color = '#721c24';
        statusDiv.innerText = "Payment service error. Please refresh.";
    }
</script>

<%@ include file="footer.jsp" %>
