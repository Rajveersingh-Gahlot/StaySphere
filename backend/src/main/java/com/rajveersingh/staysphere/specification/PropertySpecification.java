package com.rajveersingh.staysphere.specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.rajveersingh.staysphere.entity.Bed;
import com.rajveersingh.staysphere.entity.PgProperty;
import com.rajveersingh.staysphere.enums.bed.BedStatus;
import com.rajveersingh.staysphere.enums.property.PgType;
import com.rajveersingh.staysphere.enums.property.PropertyStatus;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public final class PropertySpecification {

    private PropertySpecification() {
    }

    public static Specification<PgProperty> search(
            String keyword,
            String city,
            PgType pgType,
            BigDecimal minRent,
            BigDecimal maxRent) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            predicates.add(
                    cb.equal(root.get("status"), PropertyStatus.ACTIVE));

            if (keyword != null && !keyword.isBlank()) {

                String pattern = "%"
                        + keyword.trim().toLowerCase(Locale.ROOT)
                        + "%";

                predicates.add(
                        cb.like(cb.lower(root.get("name")), pattern));
            }

            if (city != null && !city.isBlank()) {

                predicates.add(
                        cb.equal(
                                cb.lower(root.get("city")),
                                city.trim().toLowerCase(Locale.ROOT)));
            }

            if (pgType != null) {

                predicates.add(
                        cb.equal(root.get("pgType"), pgType));
            }

            if (minRent != null || maxRent != null) {

                Subquery<Integer> subquery = query.subquery(Integer.class);

                Root<Bed> bed = subquery.from(Bed.class);

                List<Predicate> bedPredicates = new ArrayList<>();

                bedPredicates.add(
                        cb.equal(bed.get("room").get("property"), root));

                bedPredicates.add(
                        cb.equal(bed.get("status"), BedStatus.AVAILABLE));

                if (minRent != null) {

                    bedPredicates.add(
                            cb.greaterThanOrEqualTo(
                                    bed.<BigDecimal>get("monthlyRent"),
                                    minRent));
                }

                if (maxRent != null) {

                    bedPredicates.add(
                            cb.lessThanOrEqualTo(
                                    bed.<BigDecimal>get("monthlyRent"),
                                    maxRent));
                }

                subquery.select(cb.literal(1))
                        .where(bedPredicates.toArray(new Predicate[0]));

                predicates.add(cb.exists(subquery));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}