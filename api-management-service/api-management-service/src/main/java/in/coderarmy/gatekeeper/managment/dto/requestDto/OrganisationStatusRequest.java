package in.coderarmy.gatekeeper.managment.dto.requestDto;

import in.coderarmy.gatekeeper.managment.entity.OrganizationStatus;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
public class OrganisationStatusRequest {

    @NonNull
    private OrganizationStatus status;

}
