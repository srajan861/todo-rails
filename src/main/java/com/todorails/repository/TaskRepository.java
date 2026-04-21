package com.todorails.repository;

import com.todorails.model.Task;
import com.todorails.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserOrderByPriorityAsc(User user);
    List<Task> findByUserOrderByDueDateAsc(User user);
}