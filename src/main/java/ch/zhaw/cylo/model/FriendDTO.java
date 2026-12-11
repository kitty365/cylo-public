package ch.zhaw.cylo.model;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FriendDTO {
    private String id;
    private String nickname;
    private String avatar;
    private String status;
    private Integer cycleLength;
    private CyclePhase cyclePhase;
}
