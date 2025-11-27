package com.example.resumo.controller;

import com.example.resumo.model.Resumo;
import com.example.resumo.service.ResumoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/")
public class ResumoController {

    @Autowired
    private ResumoService resumoService;

    /**
     * Página inicial - lista todos os resumos
     */
    @GetMapping
    public String index(Model model) {
        List<Resumo> resumos = resumoService.listarTodos();
        model.addAttribute("resumos", resumos);
        return "index";
    }

    /**
     * Página para criar novo resumo
     */
    @GetMapping("/novo")
    public String novoResumo() {
        return "novo";
    }

    /**
     * Processa a geração do resumo com IA
     */
    @PostMapping("/gerar")
    public String gerarResumo(@RequestParam("textoOriginal") String textoOriginal,
                              @RequestParam("titulo") String titulo,
                              Model model) {
        
        if (textoOriginal == null || textoOriginal.trim().isEmpty()) {
            model.addAttribute("erro", "O texto original não pode estar vazio!");
            return "novo";
        }

        // Gera o resumo usando IA
        String textoResumido = resumoService.gerarResumoComIA(textoOriginal);

        // Salva no banco de dados
        Resumo resumo = resumoService.salvarResumo(textoOriginal, textoResumido, titulo);

        // Redireciona para a página de visualização
        return "redirect:/visualizar/" + resumo.getId();
    }

    /**
     * Visualiza um resumo específico
     */
    @GetMapping("/visualizar/{id}")
    public String visualizarResumo(@PathVariable Long id, Model model) {
        Optional<Resumo> resumoOpt = resumoService.buscarPorId(id);
        
        if (resumoOpt.isPresent()) {
            model.addAttribute("resumo", resumoOpt.get());
            return "visualizar";
        } else {
            return "redirect:/";
        }
    }

    /**
     * Deleta um resumo
     */
    @PostMapping("/deletar/{id}")
    public String deletarResumo(@PathVariable Long id) {
        resumoService.deletar(id);
        return "redirect:/";
    }

    /**
     * Busca resumos por título
     */
    @GetMapping("/buscar")
    public String buscarResumos(@RequestParam("titulo") String titulo, Model model) {
        List<Resumo> resumos = resumoService.buscarPorTitulo(titulo);
        model.addAttribute("resumos", resumos);
        model.addAttribute("termoBusca", titulo);
        return "index";
    }
}
