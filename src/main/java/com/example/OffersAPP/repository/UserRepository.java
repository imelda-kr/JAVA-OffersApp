package com.example.OffersAPP.repository;

import com.example.OffersAPP.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    /*
    KORIGIRAJ OVAJ KOD ZA PROVJERU DA LI MAIL VEC POSTOJI
    boolean existsByEmail(String email);
    if(User.existsByEmail(email)){
        throw new RuntimeException("Email already exists");
    }*/

}