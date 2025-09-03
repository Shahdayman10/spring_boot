// Create: src/main/java/edu/iug/shahd/user_service/repository/UserRepository.java
package edu.iug.shahd.user_service.repository;

import edu.iug.shahd.user_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
}
