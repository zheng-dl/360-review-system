package com.review360.repository;

import com.review360.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, String> {
    
    List<Question> findByQuestionnaireIdOrderByOrderNumAsc(String questionnaireId);
    
    List<Question> findByDimension(String dimension);
}
