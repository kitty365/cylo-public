package ch.zhaw.cylo.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
public class Tipp {
    @NonNull
    private String title; // title of the tipp
    @NonNull
    private String description; // description of the tipp

    public Tipp(String title, String description) {
        this.title = title;
        this.description = description;
    }
}
