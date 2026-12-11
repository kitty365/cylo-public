package ch.zhaw.cylo.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Document("friendship")
public class Friendship {
    @Id
    private String id;

    private String followerUserId;  // ID des Users, der folgt
    private String followedUserId;  // ID des Users, dem gefolgt wird
}

