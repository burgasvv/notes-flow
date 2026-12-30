package org.burgas.notesflow.filter;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.filter.contract.OwnershipFilter;
import org.burgas.notesflow.repository.FileRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public final class FileFilter implements OwnershipFilter {

    private final FileRepository fileRepository;

    @Override
    public @NonNull ServerResponse filter(@NonNull ServerRequest request, @NonNull HandlerFunction<ServerResponse> next) throws Exception {
        //noinspection SwitchStatementWithTooFewBranches
        return switch (request.path()) {

            case "/api/v1/files/by-id" -> {

                UUID fileId = UUID.fromString(
                        request.param("fileId").orElseThrow(() -> new IllegalArgumentException("fileId is null"))
                );
                UUID ownerId = fileRepository.findOwnerIdByFileId(fileId)
                        .orElseThrow(() -> new IllegalArgumentException("File or owner not found"));

                verifyOwnership(request, ownerId);
                yield next.handle(request);
            }

            default -> next.handle(request);
        };
    }
}
