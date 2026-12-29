package tn.esprit.skillexchange.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tn.esprit.skillexchange.entity.*;
import tn.esprit.skillexchange.repository.QuestionQuizRepository;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuestionGenerator {

    private final QuestionQuizRepository repository;
    private final ObjectMapper mapper;

    @Value("${groq.api.key}")
    private String key;

    record Q(String enonce, List<String> options, int indexBonneReponse) {}

    public void generer(Quiz quiz) {
        try {
            String prompt = "Write 5 multiple-choice questions for a beginner on: "
                    + quiz.getCompetenceTestee() + ". Return only a JSON array of objects "
                    + "with: enonce (string, max 200 characters), options (4 short strings), "
                    + "indexBonneReponse (0 to 3).";

            JsonNode response = RestClient.create().post()
                    .uri("https://api.groq.com/openai/v1/chat/completions")
                    .header("Authorization", "Bearer " + key)
                    .body(Map.of(
                            "model", "openai/gpt-oss-120b",
                            "messages", List.of(Map.of("role", "user", "content", prompt))))
                    .retrieve()
                    .body(JsonNode.class);

            String json = response.at("/choices/0/message/content").asText();
            // keep only the array, in case the model adds text around it
            json = json.substring(json.indexOf('['), json.lastIndexOf(']') + 1);

            for (Q q : mapper.readValue(json, new TypeReference<List<Q>>() {})) {
                QuestionQuiz question = new QuestionQuiz();
                question.setQuiz(quiz);
                question.setEnonce(q.enonce());
                question.setOptions(q.options());
                question.setIndexBonneReponse(q.indexBonneReponse());
                repository.save(question);
            }
        } catch (Exception e) {
            System.out.println("Question generation failed: " + e.getMessage());
        }
    }
}