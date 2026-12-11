package ch.zhaw.cylo.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
@Document("user")
public class User {

    @NonNull
    @Id // Auth0-User-ID, z. B. "auth0|abc123"
    private String id;

    @NonNull
    @Indexed(unique = true)
    private String nickname;

    @NonNull
    @Indexed(unique = true)
    private String email;

    private String avatar;

    private List<String> followedByMe = new ArrayList<>();
    private List<String> followers = new ArrayList<>();

    private String status;

    private String role;

}
