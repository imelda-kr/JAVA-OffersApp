package com.example.OffersAPP.repository;

import com.example.OffersAPP.model.Client;
import com.example.OffersAPP.model.Offer;
import com.example.OffersAPP.model.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    // filtriranje po nazivu klijenta
    List<Offer> findByClient_NameClientContainingIgnoreCase(String nameClient);

    // filtriranje po statusu
    List<Offer> findByStatus(OfferStatus status);

    // filtriranje po nazivu klijenta I statusu
    List<Offer> findByClient_NameClientContainingIgnoreCaseAndStatus(
            String nameClient,
            OfferStatus status
    );

    // provjera postoji li ponuda za klijenta
    boolean existsByClient_IdClient(Long idClient);



}
