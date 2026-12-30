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

    record Q(String enonce, List<String> options, int indexBonneReponse) {

        boolean valide() {
            return enonce != null && !enonce.isBlank()
                    && options != null && options.size() == 4
                    && indexBonneReponse >= 0 && indexBonneReponse <= 3;
        }
    }

    public void generer(Quiz quiz) {
        int niveau = quiz.getNiveauVise() == null ? 1 : quiz.getNiveauVise();

        String prompt = "Write 5 multiple-choice questions of difficulty " + niveau
                + " on a scale of 1 to 5 about the skill: " + quiz.getCompetenceTestee()
                + ". Reply with a JSON object of this exact shape: "
                + "{\"questions\":[{\"enonce\":\"question under 200 characters\","
                + "\"options\":[\"a\",\"b\",\"c\",\"d\"],\"indexBonneReponse\":0}]}. "
                + "indexBonneReponse is the position (0 to 3) of the correct option.";

        for (int essai = 1; essai <= 3; essai++) {
            String reply = "";
            try {
                JsonNode response = RestClient.create().post()
                        .uri("https://api.groq.com/openai/v1/chat/completions")
                        .header("Authorization", "Bearer " + key)
                        .body(Map.of(
                                "model", "openai/gpt-oss-120b",
                                "response_format", Map.of("type", "json_object"),
                                "messages", List.of(Map.of("role", "user", "content", prompt))))
                        .retrieve()
                        .body(JsonNode.class);

                reply = response.at("/choices/0/message/content").asText();

                List<Q> questions = mapper.convertValue(
                        mapper.readTree(reply).path("questions"),
                        new TypeReference<List<Q>>() {});

                if (questions == null || questions.isEmpty()
                        || !questions.stream().allMatch(Q::valide))
                    throw new IllegalStateException("Invalid questions");

                for (Q q : questions) {
                    QuestionQuiz question = new QuestionQuiz();
                    question.setQuiz(quiz);
                    question.setEnonce(q.enonce());
                    question.setOptions(q.options());
                    question.setIndexBonneReponse(q.indexBonneReponse());
                    repository.save(question);
                }
                return;   // success

            } catch (Exception e) {
                System.out.println("Question generation failed (try " + essai + "): "
                        + e.getMessage());
                System.out.println("Groq reply: " + reply);
            }
        }
    }
}