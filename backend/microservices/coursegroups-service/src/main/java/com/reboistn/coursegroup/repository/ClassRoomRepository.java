package com.reboistn.coursegroup.repository;

import com.reboistn.coursegroup.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ClassRoomRepository extends JpaRepository<ClassRoom, UUID> {
    boolean existsByCourseId(UUID courseId);
}
