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

public class Comment {
    private String text;
    private String nickname;
    private String userId;
    private int cycleDay;
    private CyclePhase cyclePhase;
    private LocalDateTime createdAt;

}
