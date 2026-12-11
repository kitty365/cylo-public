package ch.zhaw.cylo.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import ch.zhaw.cylo.model.Post;

public interface ForumPostRepository extends MongoRepository<Post, String> {
    // get all posts from a user
    List<Post> findByUserId(String userId);

    List<Post> findByUserIdIn(List<String> userIds);
    List<Post> findByUserIdInOrderByCreatedAtDesc(List<String> userIds);


}