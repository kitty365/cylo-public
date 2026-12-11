package ch.zhaw.cylo.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Post {
    @Id
    private String id;
    private String text;
    private String nickname;
    private String userId;
    private int cycleDay;
    private CyclePhase cyclePhase;
    private LocalDateTime createdAt;


    private List<Comment> comments = new ArrayList<>();

}
