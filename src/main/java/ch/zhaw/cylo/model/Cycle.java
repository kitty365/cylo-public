package ch.zhaw.cylo.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.mongodb.lang.NonNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Document("cycle") // Definiert den Namen der Sammlung in MongoDB
public class Cycle {
    @Id
    private String id;
    @NonNull
    private Integer cycleLength;
    @NonNull
    private String startDate; // endDate wird aus startDate und cycleLength berechnet
    @NonNull
    private String userId; // Benutzer-ID, die dem Zyklus zugeordnet wird
    @NonNull
    private List<Log> logs;
    private CycleState cycleState;
    @NonNull
    private CyclePhase currentPhase;
}
