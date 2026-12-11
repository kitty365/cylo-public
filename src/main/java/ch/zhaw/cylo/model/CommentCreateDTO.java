package ch.zhaw.cylo.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CommentCreateDTO {
    private String text;
    private String nickname;
    private String userId;
    private Integer cycleDay;
    private CyclePhase cyclePhase;
    private LocalDateTime createdAt;
}
