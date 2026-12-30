package com.reboistn.coursegroup.service;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.entity.*;
import com.reboistn.coursegroup.exception.*;
import com.reboistn.coursegroup.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class ClassRoomService {

    private final ClassRoomRepository classes;
    private final ProjectRepository projets;
    private final AffectationRepository affectations;
    private final CourseService courses;
    private final ProfilingVerificateur profiling;

    public ClassRoomService(ClassRoomRepository classes, ProjectRepository projets, AffectationRepository affectations,
                            CourseService courses, ProfilingVerificateur profiling) {
        this.classes = classes;
        this.projets = projets;
        this.affectations = affectations;
        this.courses = courses;
        this.profiling = profiling;
    }

    public ClassRoom trouver(UUID id) {
        return classes.findById(id).orElseThrow(() -> new NotFoundException("Classe introuvable : " + id));
    }

    public List<ClassRoomResponse> lister() { return classes.findAll().stream().map(ClassRoomResponse::from).toList(); }

    public ClassRoomResponse lire(UUID id) { return ClassRoomResponse.from(trouver(id)); }

    public void supprimer(UUID id) {
        ClassRoom e = trouver(id);
        if (projets.existsByClasseId(id)) throw new ConflictException("Cette classe porte des projets");
        classes.delete(e);
    }

    public ClassRoomResponse creer(ClassRoomRequest r) {
        return ClassRoomResponse.from(classes.save(remplir(new ClassRoom(), r)));
    }

    public ClassRoomResponse modifier(UUID id, ClassRoomRequest r) {
        return ClassRoomResponse.from(remplir(trouver(id), r));
    }

    public ClassRoomResponse ajouterEtudiant(UUID id, String idEtudiant) {
        ClassRoom c = trouver(id);
        if (c.getEtudiantIds().contains(idEtudiant)) throw new ConflictException("Étudiant déjà dans la classe");
        profiling.verifierEtudiant(idEtudiant);
        c.getEtudiantIds().add(idEtudiant);
        return ClassRoomResponse.from(c);
    }

    public ClassRoomResponse retirerEtudiant(UUID id, String idEtudiant) {
        ClassRoom c = trouver(id);
        if (affectations.existsByIdEtudiantAndEquipeVersionDemandeProjetClasseId(idEtudiant, id)) {
            throw new ConflictException("Étudiant présent dans une version de groupes de cette classe");
        }
        if (!c.getEtudiantIds().remove(idEtudiant)) throw new NotFoundException("Étudiant absent de la classe");
        return ClassRoomResponse.from(c);
    }

    private ClassRoom remplir(ClassRoom c, ClassRoomRequest r) {
        c.setNom(r.nom());
        c.setAnneeUniversitaire(r.anneeUniversitaire());
        c.setCourse(courses.trouver(r.courseId()));
        return c;
    }
}