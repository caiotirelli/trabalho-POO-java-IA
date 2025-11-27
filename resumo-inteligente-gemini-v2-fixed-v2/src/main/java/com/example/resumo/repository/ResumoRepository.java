package com.example.resumo.repository;

import com.example.resumo.model.Resumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumoRepository extends JpaRepository<Resumo, Long> {
    
    // Buscar resumos ordenados por data de criação (mais recentes primeiro)
    List<Resumo> findAllByOrderByDataCriacaoDesc();
    
    // Buscar resumos por título contendo texto
    List<Resumo> findByTituloContainingIgnoreCase(String titulo);
}
