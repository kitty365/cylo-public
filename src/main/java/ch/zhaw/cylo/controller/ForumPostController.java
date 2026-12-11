package ch.zhaw.cylo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.zhaw.cylo.model.CommentCreateDTO;
import ch.zhaw.cylo.model.Post;
import ch.zhaw.cylo.model.PostCreateDTO;
import ch.zhaw.cylo.service.ForumPostService;
import ch.zhaw.cylo.service.UserService;

@RestController
@RequestMapping("/api/forum")
public class ForumPostController {

    @Autowired
    private ForumPostService postService;

    @Autowired
    private UserService userService;

    /**
     * Gibt Beiträge von Freunden und eigene zurück
     */
    @GetMapping("/posts")
    public ResponseEntity<List<Post>> getFriendPosts() {
        String currentUserId = userService.getCurrentUserId();
        if (currentUserId == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(postService.getFriendPosts(currentUserId));
    }

    /**
     * Erstellt einen neuen Beitrag
     */
    @PostMapping("/posts")
    public ResponseEntity<Post> createPost(@RequestBody PostCreateDTO dto) {
        String currentUserId = userService.getCurrentUserId();
        if (currentUserId == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        dto.setUserId(currentUserId);
        Post created = postService.createPost(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * Fügt einem Beitrag einen Kommentar hinzu
     */
    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<Void> addComment(@PathVariable String postId, @RequestBody CommentCreateDTO dto) {
        String currentUserId = userService.getCurrentUserId();
        if (currentUserId == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        dto.setUserId(currentUserId);
        Optional<Post> updated = postService.addComment(postId, dto);

        return updated.isPresent()
                ? new ResponseEntity<>(HttpStatus.OK)
                : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable String postId) {
        String currentUserId = userService.getCurrentUserId();
        if (currentUserId == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        Optional<Post> postOpt = postService.getPostById(postId);
        if (postOpt.isPresent() && postOpt.get().getUserId().equals(currentUserId)) {
            postService.deletePost(postId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }

    @DeleteMapping("/posts/{postId}/comments/{index}")
public ResponseEntity<Void> deleteComment(
        @PathVariable String postId,
        @PathVariable int index) {

    String currentUserId = userService.getCurrentUserId();
    if (currentUserId == null) {
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }

    Optional<Post> postOpt = postService.getPostById(postId);
    if (postOpt.isPresent()) {
        boolean removed = postService.deleteComment(postOpt.get(), index, currentUserId);
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    return ResponseEntity.notFound().build();
}

}
