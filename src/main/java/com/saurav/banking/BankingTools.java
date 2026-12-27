package com.saurav.banking;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class BankingTools {
    @Tool(description="Get the only fictional account's available balance in INR")
    public String balance() {
        return "Demo account 0042: INR 12500.00 available";
    }

    @Tool(description="List the last two transactions for the fictional account")
    public String transactions() {
        return "2026-01-12 Grocery debit INR 450; 2026-01-11 Payroll credit INR 5000";
    }
}
