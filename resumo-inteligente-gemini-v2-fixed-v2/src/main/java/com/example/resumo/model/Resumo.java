package com.example.resumo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resumos")
public class Resumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "texto_original", columnDefinition = "TEXT", nullable = false)
    private String textoOriginal;

    @Column(name = "texto_resumido", columnDefinition = "TEXT", nullable = false)
    private String textoResumido;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "titulo")
    private String titulo;

    public Resumo() {
        this.dataCriacao = LocalDateTime.now();
    }

    public Resumo(String textoOriginal, String textoResumido, String titulo) {
        this.textoOriginal = textoOriginal;
        this.textoResumido = textoResumido;
        this.titulo = titulo;
        this.dataCriacao = LocalDateTime.now();
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTextoOriginal() {
        return textoOriginal;
    }

    public void setTextoOriginal(String textoOriginal) {
        this.textoOriginal = textoOriginal;
    }

    public String getTextoResumido() {
        return textoResumido;
    }

    public void setTextoResumido(String textoResumido) {
        this.textoResumido = textoResumido;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
}
