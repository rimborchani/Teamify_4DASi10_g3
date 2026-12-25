package com.reboistn.coursegroup.repository;

import com.reboistn.coursegroup.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    boolean existsByCode(String code);
}
