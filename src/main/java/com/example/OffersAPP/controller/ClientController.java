package com.example.OffersAPP.controller;

import com.example.OffersAPP.dto.ClientDTO;
import com.example.OffersAPP.model.Client;
import com.example.OffersAPP.service.ClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    /* LIST */

    @GetMapping
    public String listClients(Model model) {

        model.addAttribute("clients", clientService.getAllClients());

        return "clients/list";
    }

    /* NEW */

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("client", new ClientDTO());

        return "clients/form";
    }

    /* SAVE */

    @PostMapping("/save")
    public String saveClient(@ModelAttribute("client") ClientDTO dto) {

        Client client = new Client();

        client.setNameClient(dto.getName());
        client.setEmail(dto.getEmail());
        client.setPhone(dto.getPhone());
        client.setAddress(dto.getAddress());
        client.setCity(dto.getCity());
        client.setPostalCode(dto.getPostalCode());

        clientService.saveClient(client);

        return "redirect:/clients";
    }

    /* EDIT */

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {

        Client client = clientService.getClientById(id);

        ClientDTO dto = new ClientDTO();

        dto.setIdClient(client.getIdClient());
        dto.setName(client.getNameClient());
        dto.setEmail(client.getEmail());
        dto.setPhone(client.getPhone());
        dto.setAddress(client.getAddress());
        dto.setCity(client.getCity());
        dto.setPostalCode(client.getPostalCode());

        model.addAttribute("client", dto);

        return "clients/form";
    }

    /* UPDATE */

    @PostMapping("/update/{id}")
    public String updateClient(@PathVariable Long id,
                               @ModelAttribute("client") ClientDTO dto) {

        Client client = new Client();

        client.setIdClient(id);
        client.setNameClient(dto.getName());
        client.setEmail(dto.getEmail());
        client.setPhone(dto.getPhone());
        client.setAddress(dto.getAddress());
        client.setCity(dto.getCity());
        client.setPostalCode(dto.getPostalCode());

        clientService.saveClient(client);

        return "redirect:/clients";
    }

    /* DELETE */

    @PostMapping("/delete/{id}")
    public String deleteClient(@PathVariable Long id) {

        clientService.deleteClient(id);

        return "redirect:/clients";
    }
}