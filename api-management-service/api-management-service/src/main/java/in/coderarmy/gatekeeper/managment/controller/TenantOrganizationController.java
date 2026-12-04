package in.coderarmy.gatekeeper.managment.controller;

import in.coderarmy.gatekeeper.managment.dto.requestDto.TenantOrganizationRequest;
import in.coderarmy.gatekeeper.managment.dto.responseDto.OrganisationResponse;
import in.coderarmy.gatekeeper.managment.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant/organization")
public class TenantOrganizationController {

    private final OrganizationService organizationService;

    public TenantOrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    //1.get

    @GetMapping
    public ResponseEntity<OrganisationResponse> getOwnOrganization(){
        return ResponseEntity.ok(organizationService.getOwnOrganization());
    }

    //2.update organization name
    @PutMapping
    public ResponseEntity<OrganisationResponse> updateOrganizationName(
            @Valid @RequestBody TenantOrganizationRequest tenantOrganizationRequest){
        return ResponseEntity.ok(organizationService.updateOrganizationName(tenantOrganizationRequest));
    }


}
