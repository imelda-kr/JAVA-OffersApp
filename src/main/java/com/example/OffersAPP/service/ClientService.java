package com.example.OffersAPP.service;

import com.example.OffersAPP.model.Client;
import com.example.OffersAPP.repository.ClientRepository;
import com.example.OffersAPP.repository.OfferRepository;
import org.springframework.stereotype.Service;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final OfferRepository offerRepository;

    public ClientService(ClientRepository clientRepository,
                         OfferRepository offerRepository) {
        this.clientRepository = clientRepository;
        this.offerRepository = offerRepository;
    }

    /* READ */

    public Iterable<Client> getAllClients() {
        return clientRepository.findAll();
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
    }

    /* SAVE (CREATE + UPDATE) */

    public void saveClient(Client client) {

        validateClient(client);

        if (client.getIdClient() == null &&
                clientRepository.existsByEmail(client.getEmail())) {

            throw new IllegalArgumentException(
                    "Client with this email already exists");
        }

        clientRepository.save(client);
    }

    /* DELETE */

    public void deleteClient(Long clientId) {

        if (offerRepository.existsByClient_IdClient(clientId)) {
            throw new IllegalArgumentException(
                    "Client cannot be deleted because offers exist");
        }

        clientRepository.deleteById(clientId);
    }

    /* VALIDATION */

    private void validateClient(Client client) {

        if (client.getNameClient() == null ||
                client.getNameClient().isBlank()) {
            throw new IllegalArgumentException("Client name is required");
        }

        if (client.getEmail() == null ||
                client.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (client.getPhone() == null ||
                client.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone is required");
        }

        if (client.getAddress() == null ||
                client.getAddress().isBlank()) {
            throw new IllegalArgumentException("Address is required");
        }

        if (client.getCity() == null ||
                client.getCity().isBlank()) {
            throw new IllegalArgumentException("City is required");
        }

        if (client.getPostalCode() == null ||
                client.getPostalCode().isBlank()) {
            throw new IllegalArgumentException("Postal code is required");
        }
    }
}