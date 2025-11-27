package com.example.resumo.service;

import com.example.resumo.model.Resumo;
import com.example.resumo.repository.ResumoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.resumo.config.GeminiAPI;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ResumoService {

    @Autowired
    private ResumoRepository resumoRepository;
    private final GeminiAPI geminiAPI;

    public ResumoService(ResumoRepository resumoRepository, GeminiAPI geminiAPI) {
        this.resumoRepository = resumoRepository;
        this.geminiAPI = geminiAPI;
    }

    /**
     * Gera um resumo usando IA Generativa (OpenAI API diretamente)
     */
    public String gerarResumoComIA(String textoOriginal) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // Endpoint do Gemini (usando gemini-2.5-flash)
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            // Adiciona a chave de API no cabeçalho x-goog-api-key (método do projeto de referência)
            headers.set("x-goog-api-key", geminiAPI.getKey());

            String prompt = "Você é um assistente especializado em criar resumos concisos e informativos. " +
                          "Por favor, resuma o seguinte texto de forma clara e objetiva, mantendo as informações mais importantes:\n\n" +
                          textoOriginal;

            // Estrutura de requisição para o Gemini API (removendo "config" que causava erro 400)
            String body = String.format("""
            {
              "contents": [
                {
                  "parts": [
                    {
                      "text": "%s"
                    }
                  ]
                }
              ]
            }
            """, prompt.replace("\"", "\\\"").replace("\n", "\\n")); // Escapa aspas e quebras de linha

            HttpEntity<String> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            String json = response.getBody();
            if (json == null) {
                return "Erro: Resposta da IA vazia.";
            }

            // Extração do texto da resposta JSON (método do projeto de referência)
            ObjectMapper mapper = new ObjectMapper();
            String text = mapper.readTree(json)                 // raiz
                    .path("candidates").get(0)                  // primeiro candidate
                    .path("content").path("parts").get(0)       // primeiro part
                    .path("text")                               // pega text
                    .asText();                                  // converte para String

            return text != null ? text.trim() : "Erro: Texto de resumo vazio.";

        } catch (Exception e) {
            e.printStackTrace();
            return "Erro ao conectar/processar a IA: " + e.getMessage();
        }
    }

    /**
     * Salva um resumo no banco de dados
     */
    public Resumo salvarResumo(String textoOriginal, String textoResumido, String titulo) {
        Resumo resumo = new Resumo(textoOriginal, textoResumido, titulo);
        return resumoRepository.save(resumo);
    }

    /**
     * Lista todos os resumos ordenados por data
     */
    public List<Resumo> listarTodos() {
        return resumoRepository.findAllByOrderByDataCriacaoDesc();
    }

    /**
     * Busca um resumo por ID
     */
    public Optional<Resumo> buscarPorId(Long id) {
        return resumoRepository.findById(id);
    }

    /**
     * Deleta um resumo
     */
    public void deletar(Long id) {
        resumoRepository.deleteById(id);
    }

    /**
     * Busca resumos por título
     */
    public List<Resumo> buscarPorTitulo(String titulo) {
        return resumoRepository.findByTituloContainingIgnoreCase(titulo);
    }
}
