package com.raphael.billingmanager.dtos;

public record InvoiceRequest(String description, Double amount, String buyerName, String email) {
}
