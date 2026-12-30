
package tn.esprit.ms5.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.ms5.dto.FeedbackStatistics;
import tn.esprit.ms5.dto.StudentRanking;
import tn.esprit.ms5.entity.Feedback;
import tn.esprit.ms5.service.IfeedbackService;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    final IfeedbackService ifeedback;

    @PostMapping("/AddFeedback")
    public Feedback AddFeedback(@RequestBody Feedback f) {
        return ifeedback.addFeedback(f);
    }

    @GetMapping("/listFeedbacks")
    public List<Feedback> getFeedbacks() {
        return ifeedback.retrieveAllFeedbacks();
    }

    @GetMapping("/retrieveFeedback/{idF}")
    public Feedback retrieveFeedback(@PathVariable Long idF) {
        return ifeedback.retrieveFeedback(idF);
    }

    @PostMapping("/DeleteFeedback/{idF}")
    public void DeleteFeedback(@PathVariable Long idF) {
        ifeedback.removeFeedback(idF);
    }

    @PutMapping("/UpdateFeedback")
    public Feedback UpdateFeedback(@RequestBody Feedback f) {
        return ifeedback.updateFeedback(f);
    }


    @GetMapping("/{idF}/score")
    public Double calculateFeedbackScore(@PathVariable Long idF) {
        return ifeedback.calculateFeedbackScore(idF);
    }

    @GetMapping("/student/{studentId}/average")
    public Double getStudentAverage(@PathVariable UUID studentId) {
        return ifeedback.getStudentAverage(studentId);
    }

    @GetMapping("/group/{groupId}/average")
    public Double getGroupAverage(@PathVariable UUID groupId) {
        return ifeedback.getGroupAverage(groupId);
    }

    @GetMapping("/student/{studentId}/history")
    public List<Feedback> getFeedbackHistory(
            @PathVariable UUID studentId) {

        return ifeedback.getFeedbackHistory(studentId);
    }

    @GetMapping("/student/{studentId}/statistics")
    public FeedbackStatistics getStudentFeedbackStatistics(
            @PathVariable UUID studentId) {

        return ifeedback.getStudentFeedbackStatistics(studentId);
    }


    @GetMapping("/group/{groupId}/statistics")
    public FeedbackStatistics getGroupFeedbackStatistics(
            @PathVariable UUID groupId) {

        return ifeedback.getGroupFeedbackStatistics(groupId);
    }


    @GetMapping("/group/{groupId}/ranking")
    public List<StudentRanking> compareGroupPerformance(
            @PathVariable UUID groupId) {

        return ifeedback.compareGroupPerformance(groupId);
    }


    @GetMapping("/check-duplicate")
    public boolean checkDuplicateFeedback(@RequestParam UUID evaluatorStudentId, @RequestParam UUID studentId, @RequestParam UUID groupId) {

        return ifeedback.checkDuplicateFeedback(
                evaluatorStudentId,
                studentId,
                groupId
        );
    }

}
