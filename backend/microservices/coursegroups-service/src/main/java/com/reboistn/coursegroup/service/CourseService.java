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
public class CourseService {

    private final CourseRepository courses;
    private final ClassRoomRepository classes;

    public CourseService(CourseRepository courses, ClassRoomRepository classes) {
        this.courses = courses;
        this.classes = classes;
    }

    public Course trouver(UUID id) {
        return courses.findById(id).orElseThrow(() -> new NotFoundException("Cours introuvable : " + id));
    }

    public List<CourseResponse> lister() { return courses.findAll().stream().map(CourseResponse::from).toList(); }

    public CourseResponse lire(UUID id) { return CourseResponse.from(trouver(id)); }

    public void supprimer(UUID id) {
        Course e = trouver(id);
        if (classes.existsByCourseId(id)) throw new ConflictException("Ce cours contient des classes");
        courses.delete(e);
    }

    public CourseResponse creer(CourseRequest r) {
        if (courses.existsByCode(r.code())) throw new ConflictException("Code de cours déjà utilisé");
        return CourseResponse.from(courses.save(remplir(new Course(), r)));
    }

    public CourseResponse modifier(UUID id, CourseRequest r) {
        Course c = trouver(id);
        if (!c.getCode().equals(r.code()) && courses.existsByCode(r.code())) {
            throw new ConflictException("Code de cours déjà utilisé");
        }
        return CourseResponse.from(remplir(c, r));
    }

    private Course remplir(Course c, CourseRequest r) {
        c.setCode(r.code());
        c.setNom(r.nom());
        c.setEnseignantId(r.enseignantId());
        return c;
    }
}
