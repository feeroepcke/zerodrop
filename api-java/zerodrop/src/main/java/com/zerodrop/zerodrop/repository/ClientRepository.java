package com.zerodrop.zerodrop.repository;

import com.zerodrop.zerodrop.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, String> {
}
