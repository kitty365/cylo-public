package ch.zhaw.cylo.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class CycleCreateDTO {
    private Integer cycleLength;
    private String startDate;
    private String userId;
    private List<Log> logs;
    private CycleState cycleState;
    private CyclePhase currentPhase;
}
