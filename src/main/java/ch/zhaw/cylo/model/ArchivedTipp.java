package ch.zhaw.cylo.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document("archived_tipps")
public class ArchivedTipp {

    @Id
    private String id;

    private String userId;
    private String date; // LocalDate.now().toString()
    private CyclePhase cyclePhase;
    private String category;
    private String title;
    private String description;
}

