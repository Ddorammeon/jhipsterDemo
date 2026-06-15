package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.CountryOfOrigin;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CountryOfOrigin entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CountryOfOriginRepository extends JpaRepository<CountryOfOrigin, Long>, JpaSpecificationExecutor<CountryOfOrigin> {
    java.util.Optional<CountryOfOrigin> findByCode(String code);
}
