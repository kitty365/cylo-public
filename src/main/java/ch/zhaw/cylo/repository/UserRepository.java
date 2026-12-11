package ch.zhaw.cylo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import ch.zhaw.cylo.model.User;

public interface UserRepository extends MongoRepository<User, String> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByNickname(String nickname);
    
    Optional<User> findById(String id); // optional – gehört eigentlich zu MongoRepository
    
    boolean existsById(String id); // wichtig für UserService

        List<User> findByNicknameContainingIgnoreCase(String query);

}
