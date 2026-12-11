package ch.zhaw.cylo.model;

import java.util.List;

import com.mongodb.lang.NonNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Tipps {
    @NonNull
    private List<Tipp> tipps; // list of tipps
    @NonNull
    private CyclePhase cyclePhase;
    @NonNull
    private Integer cycleLength;
    @NonNull
    private int currentDay;

    public Tipps(List<Tipp> tipps, CyclePhase cyclePhase, int cycleLength) {
        this.tipps = tipps;
        this.cyclePhase = cyclePhase;
        this.cycleLength = cycleLength;
    }

}
