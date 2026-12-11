package ch.zhaw.cylo.model;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class LogUpdateDTO {

    private Integer day;
    private List<String> moods;
    private String thoughts;
    private Boolean wasActive;
    private String activity;
    private CyclePhase cyclePhase;
    private Integer energyLevel;
    private LocalDate date;

}
