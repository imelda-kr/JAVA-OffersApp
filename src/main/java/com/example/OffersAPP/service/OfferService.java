package com.example.OffersAPP.service;
import com.example.OffersAPP.model.*;
import com.example.OffersAPP.repository.*;
import com.example.OffersAPP.dto.OfferDTO;
import com.example.OffersAPP.dto.OfferItemDTO;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.util.List;


@Service
public class OfferService {
    private final ClientRepository clientRepository;
    private final OfferRepository offerRepository;
    private final ProductRepository productRepository;
    private final OfferItemRepository offerItemRepository;

    public OfferService(ClientRepository clientRepository, OfferRepository offerRepository,
                        ProductRepository productRepository,
                        OfferItemRepository offerItemRepository) {
        this.clientRepository = clientRepository;
        this.offerRepository = offerRepository;
        this.productRepository = productRepository;
        this.offerItemRepository = offerItemRepository;

    }
    public Offer createOffer(OfferDTO dto) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        OfferStatus status = dto.getStatus() != null
                ? OfferStatus.valueOf(dto.getStatus())
                : OfferStatus.DRAFT;

        // Prvo odredimo valutu iz DTO-a
        Currency selectedCurrency;
        if (dto.getCurrency() != null && !dto.getCurrency().isEmpty()) {
            selectedCurrency = Currency.valueOf(dto.getCurrency());
        } else {
            selectedCurrency = Currency.EUR; // Default
        }

        // Sada kreiramo Offer s ispravnim parametrima (client, status, selectedCurrency)
        Offer offer = new Offer(client, status, selectedCurrency);

        // Spremamo ponudu
        Offer savedOffer = offerRepository.save(offer);

        // Dodajemo stavke
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (OfferItemDTO itemDTO : dto.getItems()) {
                addItemToOffer(savedOffer.getIdOffer(), itemDTO);
            }
        }

        return savedOffer;
    }

    public List<Offer> getAllOffers() {
        return offerRepository.findAll();
    }


    public Offer getOfferById(Long offerId) {
        Offer offer = offerRepository.findById(offerId).orElseThrow(() ->
                new RuntimeException("Offer not found"));
        return offer;
    }



    public OfferItem addItemToOffer(Long offerId, OfferItemDTO dto){
        Offer existingOffer = getOfferById(offerId);
        Product existingProduct = productRepository.findById(dto.getProductId()).orElseThrow(() ->
                new RuntimeException("Product not found"));

        if (dto.getQuantity() <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        if (existingProduct.getPrice().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Product price must be > 0");

        OfferItem item = new OfferItem(existingProduct, existingOffer, dto.getQuantity(), existingProduct.getPrice());
        offerItemRepository.save(item);

        updateOfferTotalPrice(existingOffer);

        return item;


    }
    private void updateOfferTotalPrice(Offer offer) {
        BigDecimal total = offer.getOfferItems().stream()
                .map(OfferItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        offer.setOfferTotalPrice(total);
        offerRepository.save(offer);
    }

    @Transactional
    public OfferItem updateItemQuantity(Long itemId, int newQuantity) {
        OfferItem item = offerItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Offer item not found"));

        if (newQuantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");

        item.updateQuantity(newQuantity);
        offerItemRepository.save(item);

        updateOfferTotalPrice(item.getOffer());

        return item;
    }

    public OfferItem getItemById(Long itemId) {
        return offerItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Offer item not found"));
    }


    @Transactional
    public void removeItemFromOffer(Long offerItemId) {
        OfferItem item = offerItemRepository.findById(offerItemId)
                .orElseThrow(() -> new RuntimeException("Offer item not found"));

        // IZMJENA: Dopušta brisanje samo ako NIJE Accepted i NIJE Rejected
        OfferStatus s = item.getOffer().getStatus();
        if (s == OfferStatus.ACCEPTED || s == OfferStatus.REJECTED) {
            throw new IllegalStateException("Can't erase items when status is ACCEPTED!");
        }

        Offer offer = item.getOffer();
        offer.getOfferItems().remove(item);
        offerItemRepository.delete(item);
        updateOfferTotalPrice(offer);
    }



    @Transactional
    public Offer changeOfferStatus(Long offerId, OfferStatus status) {
        Offer offer = getOfferById(offerId);
        offer.setStatus(status);
        offer.setUpdatedOn(LocalDateTime.now());
        offerRepository.save(offer);
        return offer;
    }

    public List<Offer> getOffers(String clientName, OfferStatus status) {
        boolean hasClientName = clientName != null && !clientName.trim().isEmpty();
        boolean hasStatus = status != null;

        if (hasClientName && hasStatus) {
            return offerRepository
                    .findByClient_NameClientContainingIgnoreCaseAndStatus(clientName, status);
        }

        if (hasClientName) {
            return offerRepository.findByClient_NameClientContainingIgnoreCase(clientName);
        }

        if (hasStatus) {
            return offerRepository.findByStatus(status);
        }

        return offerRepository.findAll();
    }

    @Transactional
    public Offer copyOffer(Long originalId) {
        // 1. Dohvaćanje originala
        Offer original = getOfferById(originalId);

        // 2. Kreiranje nove ponude (konstruktor iz Offer.java)
        // Prima: Client, OfferStatus, Currency
        Offer copy = new Offer(
                original.getClient(),
                OfferStatus.DRAFT,
                original.getCurrency()
        );

        // Postavljanje ukupne cijene (inicijalno nula kao u konstruktoru, pa update)
        copy.setOfferTotalPrice(original.getOfferTotalPrice());

        // Spremanje baze ponude
        Offer savedCopy = offerRepository.save(copy);

        // 3. Kopiranje stavki koristeći specifični konstruktor iz OfferItem.java
        if (original.getOfferItems() != null) {
            for (OfferItem item : original.getOfferItems()) {
                // konstruktor: Product product, Offer offer, int quantity, BigDecimal pricePerUnit
                OfferItem newItem = new OfferItem(
                        item.getProduct(),
                        savedCopy,
                        item.getQuantity(),
                        item.getPricePerUnit()
                );
                offerItemRepository.save(newItem);
            }
        }
        return savedCopy;
    }

    @Transactional
    public void deleteOffer(Long offerId) {

        Offer offer = getOfferById(offerId);

        if (offer.getStatus() != OfferStatus.DRAFT) {
            throw new IllegalStateException("Only draft offers can be deleted.");
        }

        offerRepository.delete(offer);
    }


}
