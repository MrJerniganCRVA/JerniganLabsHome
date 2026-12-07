package com.jerniganlabs.site

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.data.repository.CrudRepository
import java.time.Instant

// Column names are spelled out in lower case so the same mapping works on H2 (local, tests) and Postgres.
@Table("contact_submission")
data class ContactSubmission(
    @Id @Column("id") val id: Long? = null,
    @Column("name") val name: String,
    @Column("email") val email: String,
    @Column("school") val school: String,
    @Column("role") val role: String?,
    @Column("interests") val interests: String?,
    @Column("message") val message: String?,
    @Column("created_at") val createdAt: Instant = Instant.now(),
)

interface ContactSubmissionRepository : CrudRepository<ContactSubmission, Long>
