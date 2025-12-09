package com.review360.repository;

import com.review360.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, String> {
    
    List<Answer> findBySubmissionId(String submissionId);
    
    List<Answer> findByQuestionId(String questionId);
}
