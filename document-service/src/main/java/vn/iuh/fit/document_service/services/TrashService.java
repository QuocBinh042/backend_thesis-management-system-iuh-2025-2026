package vn.iuh.fit.document_service.services;

import vn.iuh.fit.document_service.dtos.trash.TrashResponse;

public interface TrashService {
    TrashResponse getTrashContents();
}
