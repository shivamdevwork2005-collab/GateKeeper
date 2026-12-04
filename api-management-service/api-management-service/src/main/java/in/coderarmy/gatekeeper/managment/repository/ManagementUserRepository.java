package in.coderarmy.gatekeeper.managment.repository;

import in.coderarmy.gatekeeper.managment.entity.ManagementUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ManagementUserRepository extends JpaRepository<ManagementUser,Long> {

    Optional<ManagementUser> findByUsername(String username);

    Optional<ManagementUser> findByOrganisation_Id(Long organizationId);

    boolean existsByUsername(String username);

}
