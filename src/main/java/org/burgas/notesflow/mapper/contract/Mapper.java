package org.burgas.notesflow.mapper.contract;

public interface Mapper {

    default <D> D handleData(D requestData, D entityData) {
        if (requestData == null || (requestData instanceof String str && str.isBlank())) {
            return entityData;
        }
        return requestData;
    }

    default <D> D handleDataException(D requestData, String message) {
        if (requestData == null || (requestData instanceof String str && str.isBlank())) {
            throw new IllegalArgumentException(message);
        }
        return requestData;
    }
}
