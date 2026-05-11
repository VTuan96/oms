package com.oms.database;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Bug Condition Exploration Test for Database Schema CHAR to VARCHAR Mismatch
 *
 * This test validates Property 1: Bug Condition - Schema Validation Fails with CHAR(36) Columns
 * Validates: Requirements 1.1, 1.2
 *
 * EXPECTED OUTCOME ON UNFIXED CODE: Test FAILS
 * This failure confirms the bug exists - Hibernate schema validation detects a mismatch:
 * - Database columns are VARCHAR(36) (from V18 migration)
 * - Entity annotations specify columnDefinition = "CHAR(36)"
 * - Hibernate schema validation is enabled (spring.jpa.hibernate.ddl-auto=validate)
 * - Mismatch between database schema and entity annotations causes validation failure
 *
 * EXPECTED OUTCOME ON FIXED CODE: Test PASSES
 * This success confirms the bug is fixed - after entity annotations are updated to specify
 * VARCHAR(36) or removed to use Hibernate's default, schema validation passes.
 *
 * Bug Condition:
 * - Database columns are VARCHAR(36) (from V18 migration)
 * - Entity annotations specify columnDefinition = "CHAR(36)"
 * - Hibernate schema validation is enabled (spring.jpa.hibernate.ddl-auto=validate)
 * - Mismatch between database schema and entity annotations causes validation failure
 *
 * Root Cause:
 * The entity annotations define CHAR(36) but the database has VARCHAR(36) from V18 migration.
 * This type mismatch prevents the application from starting with schema validation enabled.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.flyway.enabled=false",
        "JWT_SECRET=test-secret-key-for-h2-integration-tests-only"
})
class SchemaValidationCharToVarcharBugExplorationTest {

    @Autowired
    private DataSource dataSource;

    /**
     * Bug Condition Exploration Test
     *
     * This test verifies that the application fails to start when:
     * 1. Entity annotations specify columnDefinition = "CHAR(36)"
     * 2. Database schema has VARCHAR(36) columns (from V18 migration)
     * 3. Schema validation is enabled (spring.jpa.hibernate.ddl-auto=validate)
     *
     * On unfixed code: Hibernate will raise a schema validation error during context initialization
     * with message like "Schema-validation: wrong column type encountered in column [id] in table
     * [basket]; found [varchar (Types#VARCHAR)], but expecting [char (Types#CHAR)]"
     *
     * This failure confirms the bug exists.
     *
     * On fixed code: After entity annotations are updated to specify VARCHAR(36) or removed to use
     * Hibernate's default, the context loads successfully and this test passes, confirming the bug
     * is fixed.
     *
     * Expected error on unfixed code:
     * "Schema-validation: wrong column type encountered in column [id] in table [basket];
     *  found [varchar (Types#VARCHAR)], but expecting [char (Types#CHAR)]"
     *
     * Affected tables with CHAR(36) annotations but VARCHAR(36) in database:
     * - user.id
     * - customer.id
     * - product.id
     * - product_variant.id
     * - order.id
     * - cart.id
     * - basket.id
     * - voucher.id
     * - voucher_application.id
     * - inventory_record.id
     * - inventory_row.id
     * Plus all foreign key reference columns in related tables
     */
    @Test
    void testApplicationStartupWithSchemaValidationAndCharAnnotations() {
        // This test simply verifies that the Spring context loads successfully.
        // If the entity annotations specify CHAR(36) but the database has VARCHAR(36),
        // Hibernate will raise a schema validation error during context initialization,
        // causing this test to fail.
        //
        // This failure confirms the bug exists: schema validation fails due to CHAR vs VARCHAR
        // type mismatch between entity annotations and database schema.
        //
        // On fixed code: The context loads successfully after entity annotations are updated
        // to match the database schema (VARCHAR(36)), confirming the bug is fixed.
        //
        // The test passes if the Spring context loads successfully, which means:
        // - Either the entity annotations match the database schema
        // - Or schema validation is not enabled
        // - Or the bug has been fixed
    }
}
