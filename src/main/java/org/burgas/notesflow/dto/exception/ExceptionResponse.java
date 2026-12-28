package org.burgas.notesflow.dto.exception;

import lombok.Data;
import org.burgas.notesflow.dto.contract.Response;

@Data
public class ExceptionResponse implements Response {

    private String status;
    private Integer code;
    private String message;
}
