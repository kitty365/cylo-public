package ch.zhaw.cylo.model;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.annotation.Id;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Log {
    @Id
    private String id;

    @NonNull
    private List<MoodState> moods;

    @NonNull
    private Integer energyLevel;

    @NonNull
    private String thoughts;

    @NonNull
    private Boolean wasActive;

    @NonNull
    private String activity;

    private CyclePhase cyclePhase;

    @NonNull
    private Integer day;

    @NonNull
private LocalDate date;
}
