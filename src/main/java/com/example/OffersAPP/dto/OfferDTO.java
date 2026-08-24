package com.example.OffersAPP.dto;


import com.example.OffersAPP.model.Currency;

import java.util.List;

public class OfferDTO {
    private Long clientId;
    private String status; // DRAFT, SENT, ACCEPTED, REJECTED
    private List<OfferItemDTO> items;
    private String currency;

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }


    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<OfferItemDTO> getItems() {
        return items;
    }

    public void setItems(List<OfferItemDTO> items) {
        this.items = items;
    }
}
