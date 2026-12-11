package ch.zhaw.cylo.model;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class CycleShortInfo {
    private String id; 
    private Integer cycleLength;
    private String startDate; 
    private CycleState cycleState; 

    public CycleShortInfo(String id, Integer cycleLength, String startDate, CycleState cycleState) {
        this.id = id;
        this.cycleLength = cycleLength;
        this.startDate = startDate;
    }
}
