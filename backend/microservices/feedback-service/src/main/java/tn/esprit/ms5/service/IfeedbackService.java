package tn.esprit.ms5.service;
import tn.esprit.ms5.dto.FeedbackStatistics;
import tn.esprit.ms5.dto.StudentRanking;
import tn.esprit.ms5.entity.Feedback;
import java.util.List;
import java.util.UUID;

public interface IfeedbackService
{
    List<Feedback> retrieveAllFeedbacks();
    Feedback addFeedback(Feedback f);
    Feedback updateFeedback(Feedback f);
    Feedback retrieveFeedback(Long idFeedback);
    void removeFeedback(Long idFeedback);
    Double calculateFeedbackScore(Long feedbackId);
    Double getStudentAverage(UUID studentId);
    Double getGroupAverage(UUID groupId);
    List<Feedback> getFeedbackHistory(UUID studentId);
    FeedbackStatistics getStudentFeedbackStatistics(UUID studentId);
    FeedbackStatistics getGroupFeedbackStatistics(UUID groupId);
    List<StudentRanking> compareGroupPerformance(UUID groupId);
    boolean checkDuplicateFeedback(UUID evaluatorStudentId, UUID studentId, UUID groupId);

}
