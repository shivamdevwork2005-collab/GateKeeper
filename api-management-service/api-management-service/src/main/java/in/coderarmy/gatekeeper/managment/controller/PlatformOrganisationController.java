package in.coderarmy.gatekeeper.managment.controller;

import in.coderarmy.gatekeeper.managment.dto.requestDto.OrganisationRequest;
import in.coderarmy.gatekeeper.managment.dto.requestDto.OrganisationStatusRequest;
import in.coderarmy.gatekeeper.managment.dto.requestDto.TenantAdminRequest;
import in.coderarmy.gatekeeper.managment.dto.responseDto.OrganisationResponse;
import in.coderarmy.gatekeeper.managment.dto.responseDto.TenantAdminResponse;
import in.coderarmy.gatekeeper.managment.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/platform/organizations")
public class PlatformOrganisationController {

    private final OrganizationService organizationService;

    @Autowired
    public PlatformOrganisationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    //CRUD -->organisation & tenant admin .

    //-----------------------Organisation--------------------------

    //1. Create organisation

    @PostMapping
    public ResponseEntity<OrganisationResponse> create(
            @Valid @RequestBody OrganisationRequest request){

        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.create(request));

    }

    //2. Read all organisation

    @GetMapping
    public ResponseEntity<List<OrganisationResponse>> findAll() {
        return ResponseEntity.ok(organizationService.findAll());
    }

    //3. Read one organisation

    @GetMapping("/{id}")
    public ResponseEntity<OrganisationResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(organizationService.findById(id));
    }

    //4. Update organisation

    @PutMapping("/{id}")
    public ResponseEntity<OrganisationResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody OrganisationRequest request) {
        return ResponseEntity.ok(organizationService.update(id, request));
    }

    //5. patch

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrganisationResponse> changeStatus(@PathVariable Long id,
                                                      @Valid @RequestBody OrganisationStatusRequest request) {
        return ResponseEntity.ok(organizationService.changeStatus(id, request));
    }

    //6. Delete organisation(soft delete)

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        organizationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    //-----------Crud performed over -> Tenant Admin  by Platform Admin--------------------

    @PostMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> createTenantAdmin(@PathVariable Long organizationId,
                                                                 @Valid @RequestBody TenantAdminRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(organizationService.createTenantAdmin(organizationId, request));
    }

    @GetMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> getTenantAdmin(@PathVariable Long organizationId) {
        return ResponseEntity.ok(organizationService.getTenantAdmin(organizationId));
    }

    @PutMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> updateTenantAdmin(@PathVariable Long organizationId,
                                                                 @Valid @RequestBody TenantAdminRequest request) {
        return ResponseEntity.ok(organizationService.updateTenantAdmin(organizationId, request));
    }

    @DeleteMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<Void> deleteTenantAdmin(@PathVariable Long organizationId) {
        organizationService.deleteTenantAdmin(organizationId);
        return ResponseEntity.noContent().build();
    }


}










































































