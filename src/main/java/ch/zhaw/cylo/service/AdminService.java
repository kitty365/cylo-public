package ch.zhaw.cylo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.model.User;
import ch.zhaw.cylo.repository.ForumPostRepository;
import ch.zhaw.cylo.repository.UserRepository;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ForumPostRepository postRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Post> getAllPosts() {
        return postRepository.findAll(); // oder sortiert z. B. nach createdAt
    }

    public void deletePostById(String postId) {
        postRepository.deleteById(postId);
    }

    
}