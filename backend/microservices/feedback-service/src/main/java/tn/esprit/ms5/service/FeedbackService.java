
package tn.esprit.ms5.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.ms5.dto.Etudiant;
import tn.esprit.ms5.dto.FeedbackStatistics;
import tn.esprit.ms5.dto.StudentRanking;

import tn.esprit.ms5.entity.Feedback;

import tn.esprit.ms5.feignClient.EtudiantClient;
import tn.esprit.ms5.repository.FeedbackRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService implements IfeedbackService {

    private final FeedbackRepository FR;
    private final EtudiantClient etudiantClient;

    @Override
    public List<Feedback> retrieveAllFeedbacks() {
        return (List<Feedback>) FR.findAll();
    }

    @Override
    public Feedback addFeedback(Feedback f) {

        if (f.getStudentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID is required"
            );
        }

        // Verify that the student exists in Profiling Service
        Etudiant etudiant = etudiantClient.getEtudiant(f.getStudentId());

        return FR.save(f);
    }

    @Override
    public Feedback updateFeedback(Feedback f) {
        return FR.save(f);
    }

    @Override
    public Feedback retrieveFeedback(Long idFeedback) {
        return FR.findById(idFeedback).orElse(null);
    }

    @Override
    public void removeFeedback(Long idFeedback) {
        FR.deleteById(idFeedback);
    }

    private double calculateScore(Feedback f) {

        return (
                f.getCommunication()
                        + f.getParticipation()
                        + f.getResponsibility()
                        + f.getMutualHelp()
                        + f.getGroupAtmosphere()
        ) / 5.0;
    }

    @Override
    public Double calculateFeedbackScore(Long feedbackId) {

        Feedback f = FR.findById(feedbackId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Feedback not found"
                ));

        return calculateScore(f);
    }

    @Override
    public Double getStudentAverage(UUID studentId) {

        List<Feedback> feedbacks =
                FR.findByStudentIdOrderByCreatedAtDesc(studentId);

        if (feedbacks.isEmpty()) {
            return 0.0;
        }

        return feedbacks.stream()
                .mapToDouble(this::calculateScore)
                .average()
                .orElse(0.0);
    }

    @Override
    public Double getGroupAverage(UUID groupId) {

        List<Feedback> feedbacks = FR.findByGroupId(groupId);

        if (feedbacks.isEmpty()) {
            return 0.0;
        }

        return feedbacks.stream()
                .mapToDouble(this::calculateScore)
                .average()
                .orElse(0.0);
    }

    @Override
    public List<Feedback> getFeedbackHistory(UUID studentId) {

        return FR.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    private FeedbackStatistics calculateStatistics(
            List<Feedback> feedbacks) {

        if (feedbacks.isEmpty()) {
            return new FeedbackStatistics(
                    0L, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0
            );
        }

        double communication = feedbacks.stream()
                .mapToInt(Feedback::getCommunication)
                .average()
                .orElse(0.0);

        double participation = feedbacks.stream()
                .mapToInt(Feedback::getParticipation)
                .average()
                .orElse(0.0);

        double responsibility = feedbacks.stream()
                .mapToInt(Feedback::getResponsibility)
                .average()
                .orElse(0.0);

        double mutualHelp = feedbacks.stream()
                .mapToInt(Feedback::getMutualHelp)
                .average()
                .orElse(0.0);

        double groupAtmosphere = feedbacks.stream()
                .mapToInt(Feedback::getGroupAtmosphere)
                .average()
                .orElse(0.0);

        double overall = feedbacks.stream()
                .mapToDouble(this::calculateScore)
                .average()
                .orElse(0.0);

        return new FeedbackStatistics(
                (long) feedbacks.size(),
                communication,
                participation,
                responsibility,
                mutualHelp,
                groupAtmosphere,
                overall
        );
    }

    @Override
    public FeedbackStatistics getStudentFeedbackStatistics(UUID studentId) {

        List<Feedback> feedbacks =
                FR.findByStudentIdOrderByCreatedAtDesc(studentId);

        return calculateStatistics(feedbacks);
    }

    @Override
    public FeedbackStatistics getGroupFeedbackStatistics(UUID groupId) {

        List<Feedback> feedbacks = FR.findByGroupId(groupId);

        return calculateStatistics(feedbacks);
    }

    @Override
    public List<StudentRanking> compareGroupPerformance(UUID groupId) {

        List<Feedback> feedbacks = FR.findByGroupId(groupId);

        Map<UUID, List<Feedback>> groupedFeedbacks =
                feedbacks.stream()
                        .collect(Collectors.groupingBy(Feedback::getStudentId));

        return groupedFeedbacks.entrySet().stream()

                .map(entry -> {

                    UUID studentId = entry.getKey();

                    List<Feedback> studentFeedbacks = entry.getValue();

                    double average = studentFeedbacks.stream()
                            .mapToDouble(this::calculateScore)
                            .average()
                            .orElse(0.0);

                    return new StudentRanking(
                            studentId,
                            average,
                            (long) studentFeedbacks.size()
                    );
                })

                .sorted(Comparator.comparing(
                        StudentRanking::getAverageScore
                ).reversed())

                .collect(Collectors.toList());
    }

    @Override
    public boolean checkDuplicateFeedback(
            UUID evaluatorStudentId,
            UUID studentId,
            UUID groupId) {

        return FR.existsByEvaluatorStudentIdAndStudentIdAndGroupId(evaluatorStudentId, studentId, groupId);
    }
}
