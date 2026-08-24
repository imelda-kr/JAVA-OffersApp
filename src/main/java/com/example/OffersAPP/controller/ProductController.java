package com.example.OffersAPP.controller;

import com.example.OffersAPP.dto.ProductDTO;
import com.example.OffersAPP.model.Product;
import com.example.OffersAPP.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String listProducts(Model model) {

        model.addAttribute("products", productService.getAllProducts());

        return "products/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("product", new ProductDTO());

        return "products/form";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute ProductDTO dto) {

        Product product = new Product();

        product.setIdProduct(dto.getIdProduct());
        product.setProductName(dto.getProductName());
        product.setMeasureUnit(dto.getMeasureUnit());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());

        productService.saveProduct(product);

        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {

        Product product = productService.getProductById(id);

        ProductDTO dto = new ProductDTO();

        dto.setIdProduct(product.getIdProduct());
        dto.setProductName(product.getProductName());
        dto.setMeasureUnit(product.getMeasureUnit());
        dto.setPrice(product.getPrice());
        dto.setCategory(product.getCategory());

        model.addAttribute("product", dto);

        return "products/form";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {

        productService.deleteProduct(id);

        return "redirect:/products";
    }
}