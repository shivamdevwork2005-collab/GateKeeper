package in.coderarmy.gatekeeper.managment.dto.responseDto;

import in.coderarmy.gatekeeper.managment.entity.Organization;
import in.coderarmy.gatekeeper.managment.entity.OrganizationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class OrganisationResponse {

    private Long id;
    private String name;
    private String slug;
    private OrganizationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static OrganisationResponse from(Organization organisation){  //model mapper jaisa. ->Industry practice.
        return new OrganisationResponse(
                organisation.getId(),
                organisation.getName(),
                organisation.getSlug(),
                organisation.getStatus(),
                organisation.getCreatedAt(),
                organisation.getUpdatedAt()
        );
    }

}
