package in.coderarmy.gatekeeper.managment.service;

import in.coderarmy.gatekeeper.managment.dto.requestDto.OrganisationRequest;
import in.coderarmy.gatekeeper.managment.dto.requestDto.OrganisationStatusRequest;
import in.coderarmy.gatekeeper.managment.dto.requestDto.TenantAdminRequest;
import in.coderarmy.gatekeeper.managment.dto.requestDto.TenantOrganizationRequest;
import in.coderarmy.gatekeeper.managment.dto.responseDto.OrganisationResponse;
import in.coderarmy.gatekeeper.managment.dto.responseDto.TenantAdminResponse;
import in.coderarmy.gatekeeper.managment.entity.ManagementUser;
import in.coderarmy.gatekeeper.managment.entity.Organization;
import in.coderarmy.gatekeeper.managment.entity.OrganizationStatus;
import in.coderarmy.gatekeeper.managment.entity.Role;
import in.coderarmy.gatekeeper.managment.event.GatewayConfigurationEventService;
import in.coderarmy.gatekeeper.managment.exception.ApiException;
import in.coderarmy.gatekeeper.managment.repository.ManagementUserRepository;
import in.coderarmy.gatekeeper.managment.repository.OrganizationRepository;
import in.coderarmy.gatekeeper.managment.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrganizationService {

        private final OrganizationRepository organizationRepository;
        private final ManagementUserRepository managementUserRepository;
        private final RoleRepository roleRepository;
        private final PasswordEncoder passwordEncoder;
        private final TenantContext tenantContext;
        private final AuditService auditService;
        private final GatewayConfigurationEventService configurationEventService;

        public OrganizationService(OrganizationRepository organizationRepository,
                                   ManagementUserRepository managementUserRepository,
                                   RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                                   TenantContext tenantContext,
                                   AuditService auditService,
                                   GatewayConfigurationEventService configurationEventService) {
            this.organizationRepository = organizationRepository;
            this.managementUserRepository = managementUserRepository;
            this.roleRepository = roleRepository;
            this.passwordEncoder = passwordEncoder;
            this.tenantContext = tenantContext;
            this.auditService = auditService;
            this.configurationEventService = configurationEventService;
        }

    //------------------Platform Admin ---------------------

    @Transactional
    public OrganisationResponse create(OrganisationRequest request) {
        long startedAt = System.nanoTime();

        String normalizedSlug = request.getSlug().toLowerCase();
        checkUnique(request.getName(), normalizedSlug, null);

        Organization organization = new Organization();
        organization.setName(request.getName());
        organization.setSlug(normalizedSlug);
        organization.setStatus(OrganizationStatus.PENDING);
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        organizationRepository.save(organization);

        auditService.record(organization , "CREATED_ORGANIZATION","ORGANIZATION",
                organization.getId().toString(),startedAt,"Organization created in PENDING state");

        return OrganisationResponse.from(organization);
    }


    @Transactional(readOnly = true)
    public List<OrganisationResponse> findAll() {
        List<OrganisationResponse> response = new ArrayList<OrganisationResponse>();

        for(Organization organization :
                organizationRepository.findAllByStatusNot(OrganizationStatus.DELETED)) {
            response.add(OrganisationResponse.from(organization));
        }
        return response;
    }

    @Transactional(readOnly = true)
    public OrganisationResponse findById(Long id) {
        return OrganisationResponse.from(getOrganization(id));
    }

    @Transactional
    public OrganisationResponse update(Long id, OrganisationRequest request) {
        long startedAt = System.nanoTime();
        Organization organization = getOrganization(id);

        String normalizedSlug = request.getSlug().toLowerCase();
        checkUnique(request.getName(), normalizedSlug, id);

        organization.setName(request.getName());
        organization.setSlug(normalizedSlug);
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization , "UPDATED_ORGANIZATION","ORGANIZATION",
                organization.getId().toString(),startedAt,"Organization name and slug updated");

        configurationEventService.publish("ORGANIZATION_UPDATED",
                organization.getId(), null, null);

        return OrganisationResponse.from(organization);
    }

    @Transactional
    public OrganisationResponse changeStatus(Long id, OrganisationStatusRequest request) {

        long startedAt = System.nanoTime();
        Organization organization = getOrganization(id);

        if(request.getStatus() == OrganizationStatus.DELETED) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Use DELETE to soft-delete an organization");
        }

        organization.setStatus(request.getStatus());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization , "CREATED_ORGANIZATION","ORGANIZATION",
                organization.getId().toString(),startedAt,"Status changed to "+request.getStatus());

        configurationEventService.publish("ORGANIZATION_" + request.getStatus(),
                organization.getId(), null, null);

        return OrganisationResponse.from(organization);
    }

    @Transactional
    public void delete(Long id) {
        long startedAt = System.nanoTime();

        Organization organization = getOrganization(id);
        organization.setStatus(OrganizationStatus.DELETED);
        organization.setDeletedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization , "DELETED_ORGANIZATION","ORGANIZATION",
                organization.getId().toString(),startedAt,"Organization soft deleted");

        configurationEventService.publish("ORGANIZATION_DELETED",
                organization.getId(), null, null);

    }


    //-----------------------------------Tenant Admin operations performed by Platform Admin-----------------------------------

    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TenantAdminRequest request) {
        long startedAt = System.nanoTime();
        Organization organization = getOrganization(organizationId);

        if(managementUserRepository.findByOrganisation_Id(organizationId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This organization already has a tenant administrator");
        }

        if(managementUserRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        Role role = roleRepository.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "TENANT_ADMIN role is missing"));

        ManagementUser user = new ManagementUser();
        user.setOrganisation(organization);
        user.setRole(role);
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        managementUserRepository.save(user);

        auditService.record(organization , "CREATED_TENANT_ADMIN","MANAGEMENT_USER",
                user.getId().toString(),startedAt,"Tenant admin created for organization");

        return TenantAdminResponse.from(user);
    }

    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        return TenantAdminResponse.from(getTenantAdminEntity(organizationId));
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, TenantAdminRequest request) {
        long startedAt = System.nanoTime();
        ManagementUser user = getTenantAdminEntity(organizationId);

        if(!user.getUsername().equals(request.getUsername())
                && managementUserRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());
        user.setUpdatedAt(LocalDateTime.now());

        auditService.record(user.getOrganisation() , "UPDATED_TENANT_ADMIN","MANAGEMENT_USER",
                user.getId().toString(),startedAt,"Tenant admin updated for organization");

        return TenantAdminResponse.from(user);
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        long startedAt = System.nanoTime();

        ManagementUser user = getTenantAdminEntity(organizationId);

        managementUserRepository.delete(user);

        auditService.record(user.getOrganisation() , "DELETED_TENANT_ADMIN","MANAGEMENT_USER",
                user.getId().toString(),startedAt,"Tenant admin deleted for organization");
    }

    private ManagementUser getTenantAdminEntity(Long organizationId) {
        getOrganization(organizationId);
        return managementUserRepository.findByOrganisation_Id(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant administrator not found"));
    }

    private Organization getOrganization(Long id) {
        return organizationRepository.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found"));
    }

    private void checkUnique(String name, String slug, Long currentId) {
        if(organizationRepository.existsByNameIgnoreCase(name)) {
            Organization current = currentId == null ? null : organizationRepository.findById(currentId).orElse(null);

            if(current == null || !current.getName().equalsIgnoreCase(name)) {
                throw new ApiException(HttpStatus.CONFLICT, "Organization name already exists");
            }
        }

        if(organizationRepository.existsBySlugIgnoreCase(slug)) {
            Organization current = currentId == null ?
                    null : organizationRepository.findById(currentId).orElse(null);

            if(current == null || !current.getSlug().equalsIgnoreCase(slug)) {
                throw new ApiException(HttpStatus.CONFLICT, "Organization slug already exists");
            }
        }
    }


    //---------------------------------Crud methods done by Tenant Admin-----------------------------------

    @Transactional(readOnly = true)
    public OrganisationResponse getOwnOrganization() {
            Organization organization = tenantContext.getCurrentOrganization();
            return OrganisationResponse.from(organization);
    }

    public OrganisationResponse updateOrganizationName(TenantOrganizationRequest request) {
        long startedAt = System.nanoTime();
        Organization organization = tenantContext.getCurrentOrganization();

        if(!organization.getName().equalsIgnoreCase(request.getName())
            && organizationRepository.existsByNameIgnoreCase(request.getName())){
            throw new ApiException(HttpStatus.CONFLICT , "Organization name already exist");
        }

        organization.setName(request.getName());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization , "UPDATED_ORGANIZATION","ORGANIZATION",
                organization.getId().toString(),startedAt,"Organization name updated");

        return OrganisationResponse.from(organization);
    }
}




//I identified my route by slug not by name.