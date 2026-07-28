package com.testnexus.repository;

import com.testnexus.entity.Question;
import com.testnexus.entity.Question.QuestionType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByType(QuestionType type);
    List<Question> findByTopicContainingIgnoreCase(String topic);
    List<Question> findByTypeAndTopicContainingIgnoreCase(QuestionType type, String topic);
}
