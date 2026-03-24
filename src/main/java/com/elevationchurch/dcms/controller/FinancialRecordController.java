package com.elevationchurch.dcms.controller;

import com.elevationchurch.dcms.model.FinancialRecord;
import com.elevationchurch.dcms.repository.FinancialRecordRepository;
import com.elevationchurch.dcms.service.MpesaService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finances")
public class FinancialRecordController {

    @Autowired
    private FinancialRecordRepository financeRepository;

    @Autowired
    private MpesaService mpesaService;

    // --- STANDARD CRUD ENDPOINTS ---
    @PostMapping("/log")
    public String logTransaction(@RequestBody FinancialRecord newRecord) {
        financeRepository.save(newRecord);
        return "{\"message\": \"Transaction successfully logged!\"}";
    }

    @GetMapping("/all")
    public List<FinancialRecord> getAllTransactions() {
        return financeRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public String deleteTransaction(@PathVariable Long id) {
        financeRepository.deleteById(id);
        return "{\"message\": \"Transaction successfully removed.\"}";
    }

    // --- M-PESA ENDPOINTS ---
    @PostMapping("/mpesa/pay")
    public String initiateMpesaPayment(@RequestBody Map<String, String> requestData) {
        String phone = requestData.get("phone");
        String amount = requestData.get("amount");
        String reference = requestData.get("reference");
        return mpesaService.sendStkPush(phone, amount, reference);
    }

    // The Catcher's Mitt + Database Auto-Saver
    @PostMapping("/mpesa-callback")
    public String handleMpesaCallback(@RequestBody String mpesaResponse) {
        System.out.println("🚨 URGENT: M-PESA RECEIPT RECEIVED FROM SAFARICOM! 🚨");
        
        try {
            // 1. Set up the JSON reader
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(mpesaResponse);
            JsonNode stkCallback = rootNode.path("Body").path("stkCallback");

            // 2. Check if the payment was actually successful (ResultCode 0)
            int resultCode = stkCallback.path("ResultCode").asInt();

            if (resultCode == 0) {
                JsonNode items = stkCallback.path("CallbackMetadata").path("Item");

                double amount = 0;
                String receiptNumber = "";
                String phoneNumber = "";

                // 3. Dig through the JSON to pluck out the details we want
                for (JsonNode item : items) {
                    String name = item.path("Name").asText();
                    if (name.equals("Amount")) {
                        amount = item.path("Value").asDouble();
                    } else if (name.equals("MpesaReceiptNumber")) {
                        receiptNumber = item.path("Value").asText();
                    } else if (name.equals("PhoneNumber")) {
                        phoneNumber = item.path("Value").asText();
                    }
                }

                // 4. Automatically save it to the MySQL database!
                FinancialRecord newRecord = new FinancialRecord();
                newRecord.setContributorName("M-Pesa: +" + phoneNumber);
                newRecord.setAmount(amount);
                newRecord.setPaymentMethod("M-Pesa API");
                newRecord.setFundType("General Offering"); 
                newRecord.setTransactionReference(receiptNumber);

                financeRepository.save(newRecord);
                System.out.println("✅ SUCCESSFULLY AUTOMATED RECEIPT: " + receiptNumber + " INTO DATABASE!");
            } else {
                System.out.println("❌ M-PESA PAYMENT CANCELLED OR FAILED.");
            }
        } catch (Exception e) {
            System.out.println("Error reading JSON receipt: " + e.getMessage());
        }

        // 5. Always tell Safaricom we received the message
        return "{\"ResultCode\": 0, \"ResultDesc\": \"Accepted\"}";
    }
}