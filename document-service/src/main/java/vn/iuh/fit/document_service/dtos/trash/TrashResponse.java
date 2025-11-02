package vn.iuh.fit.document_service.dtos.trash;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TrashResponse {
    private List<TrashFolderResponse> folders;
    private List<TrashDocumentResponse> documents;
}
