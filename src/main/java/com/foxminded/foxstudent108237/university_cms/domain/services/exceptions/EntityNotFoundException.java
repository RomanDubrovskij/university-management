package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;


public class EntityNotFoundException extends DomainException {

    private final String entityName;
    private final Object id;

    public EntityNotFoundException(String entityName, Object id) {
        this(entityName, id, null);
    }

    public EntityNotFoundException(String entityName, Object id, Throwable cause) {
        super("%s with id: %s is not found".formatted(entityName, id), cause);
        this.entityName = entityName;
        this.id = id;
    }
    public String getEntityName() {
        return entityName;
    }

    public Object getId() {
        return id;
    }
}
