# Migration Standards

All database changes must be introduced through Flyway migrations.

## Naming

Use the format:

```text
V{number}__short_description.sql
```

## Required Entity Columns

All primary keys use UUID.

Auditable tables should include:

```sql
id uuid primary key,
created_at timestamptz not null,
created_by uuid,
updated_at timestamptz,
updated_by uuid,
is_deleted boolean not null default false,
deleted_at timestamptz,
deleted_by uuid
```

Tenant-owned tables must also include:

```sql
college_id uuid not null
```

## Required Indexes

Add indexes for:

- `college_id`
- workflow/status columns
- foreign keys
- `created_at` when used for sorting/filtering

## Rules

- Never manually edit production databases.
- Never mutate old migrations after they have been shared or deployed.
- Heavy dashboard reads should use aggregate tables, not transactional tables.
