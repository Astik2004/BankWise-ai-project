package com.bankwise.modules.user.domain;

import com.bankwise.common.model.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents a security role stored in the {@code roles} collection and linked
 * many-to-many with {@link User} documents.
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(of = "name", callSuper = false)
@Document(collection = "roles")
public class Role extends BaseEntity {

    public static final String USER = "USER";
    public static final String ADMIN = "ADMIN";

    @Indexed(unique = true)
    private String name;

    private String description;

    public Role(String name) {
        this.name = name;
    }

    public Role(String name, String description) {
        this.name = name;
        this.description = description;
    }
}