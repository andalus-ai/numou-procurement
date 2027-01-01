package tech.kayys.numou.purchasing.domain.event.procurement;

import tech.kayys.numou.foundation.domain.event.DomainEvent;

/** Versioned contract shared by procurement domain events. */
public interface ProcurementDomainEvent extends DomainEvent {
    /** Serialized payload schema version; distinct from aggregate revision. */
    default int schemaVersion() {
        return 1;
    }
}
