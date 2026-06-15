package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.CountryOfOrigin;
import com.mycompany.myapp.repository.CountryOfOriginRepository;
import com.mycompany.myapp.service.criteria.CountryOfOriginCriteria;
import com.mycompany.myapp.service.dto.CountryOfOriginDTO;
import com.mycompany.myapp.service.mapper.CountryOfOriginMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link CountryOfOrigin} entities in the database.
 * The main input is a {@link CountryOfOriginCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link CountryOfOriginDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class CountryOfOriginQueryService extends QueryService<CountryOfOrigin> {

    private static final Logger LOG = LoggerFactory.getLogger(CountryOfOriginQueryService.class);

    private final CountryOfOriginRepository countryOfOriginRepository;

    private final CountryOfOriginMapper countryOfOriginMapper;

    public CountryOfOriginQueryService(CountryOfOriginRepository countryOfOriginRepository, CountryOfOriginMapper countryOfOriginMapper) {
        this.countryOfOriginRepository = countryOfOriginRepository;
        this.countryOfOriginMapper = countryOfOriginMapper;
    }

    /**
     * Return a {@link List} of {@link CountryOfOriginDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<CountryOfOriginDTO> findByCriteria(CountryOfOriginCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<CountryOfOrigin> specification = createSpecification(criteria);
        return countryOfOriginMapper.toDto(countryOfOriginRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(CountryOfOriginCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<CountryOfOrigin> specification = createSpecification(criteria);
        return countryOfOriginRepository.count(specification);
    }

    /**
     * Function to convert {@link CountryOfOriginCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<CountryOfOrigin> createSpecification(CountryOfOriginCriteria criteria) {
        Specification<CountryOfOrigin> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), CountryOfOrigin_.id),
                buildStringSpecification(criteria.getCode(), CountryOfOrigin_.code),
                buildStringSpecification(criteria.getName(), CountryOfOrigin_.name)
            );
        }
        return specification;
    }
}
