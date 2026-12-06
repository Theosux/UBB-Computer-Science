package utils.events;

import domain.Entity;

/**
 * The event sent by a service after it changed the data: what happened and to which entity
 */
public class EntityChangeEvent implements Event {
    // * acelasi eveniment pt toate entitatile, ca la curs

    private final ChangeEventType type;
    private final Entity<?> data;

    /**
     * @param type what happened: ADD, UPDATE or DELETE
     * @param data the entity that was added, updated or deleted
     */
    public EntityChangeEvent(ChangeEventType type, Entity<?> data) {
        this.type = type;
        this.data = data;
    }

    /**
     * @return what happened: ADD, UPDATE or DELETE
     */
    public ChangeEventType getType() {
        return type;
    }

    /**
     * @return the entity that was added, updated or deleted
     */
    public Entity<?> getData() {
        return data;
    }
}
