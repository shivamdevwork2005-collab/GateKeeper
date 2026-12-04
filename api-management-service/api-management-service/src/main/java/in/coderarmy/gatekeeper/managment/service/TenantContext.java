package in.coderarmy.gatekeeper.managment.service;

import in.coderarmy.gatekeeper.managment.entity.Organization;
import in.coderarmy.gatekeeper.managment.entity.OrganizationStatus;
import in.coderarmy.gatekeeper.managment.exception.ApiException;
import in.coderarmy.gatekeeper.managment.repository.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {  //helper class to manage tenant context - >to fetch Authenticated user details from Authentication object

    private final OrganizationRepository organizationRepository;

    public TenantContext(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }


    public Organization getCurrentOrganization() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(!(authentication instanceof JwtAuthenticationToken)){
            throw new ApiException(HttpStatus.FORBIDDEN , "Tenant identity is missing");
        }

        Long organizationId = ((JwtAuthenticationToken) authentication).getToken().getClaim("org_id");

        if(organizationId == null){
            throw new ApiException(HttpStatus.FORBIDDEN , "Tenant identity is missing");
        }


        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND , "Organization not found"));

        if(organization.getStatus() != OrganizationStatus.ACTIVE){
            throw new ApiException(HttpStatus.FORBIDDEN,"This organisation is not active");
        }

        return organization;
    }

}
