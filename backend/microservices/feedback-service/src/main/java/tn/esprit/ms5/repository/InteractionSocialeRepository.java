package tn.esprit.ms5.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.esprit.ms5.entity.InteractionSociale;
import tn.esprit.ms5.entity.InteractionStatus;

import java.util.List;
import java.util.UUID;

@Repository
public interface InteractionSocialeRepository
        extends CrudRepository<InteractionSociale, Long> {


    List<InteractionSociale>
    findByGroupIdAndParentInteractionIdIsNullAndStatusNotOrderByCreatedAtDesc(
            UUID groupId, InteractionStatus status);

    List<InteractionSociale>
    findByParentInteractionIdAndStatusNotOrderByCreatedAtAsc(
            Long parentInteractionId, InteractionStatus status);


    List<InteractionSociale>
    findByStudentIdAndStatusNotOrderByCreatedAtDesc(
            UUID studentId, InteractionStatus status);

    @Query("""
        SELECT i FROM InteractionSociale i
        WHERE i.groupId = :groupId
        AND i.status <> :hiddenStatus
        AND (
            LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(COALESCE(i.content, ''))
                LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        ORDER BY i.createdAt DESC
    """)
    List<InteractionSociale> searchInteractions(
            @Param("groupId") UUID groupId,
            @Param("keyword") String keyword,
            @Param("hiddenStatus") InteractionStatus hiddenStatus
    );
}