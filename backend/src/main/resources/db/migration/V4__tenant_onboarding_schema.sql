CREATE TABLE colleges (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    college_name varchar(180) NOT NULL,
    college_code varchar(60) NOT NULL UNIQUE,
    contact_email varchar(255),
    contact_phone varchar(32),
    status varchar(32) NOT NULL,
    activated_at timestamptz,
    suspended_at timestamptz,
    created_at timestamptz NOT NULL,
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    is_deleted boolean NOT NULL DEFAULT false,
    deleted_at timestamptz,
    deleted_by uuid
);

CREATE TABLE onboarding_requests (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    college_name varchar(180) NOT NULL,
    college_code varchar(60) NOT NULL,
    requester_name varchar(160) NOT NULL,
    requester_email varchar(255) NOT NULL,
    requester_phone varchar(32),
    request_status varchar(32) NOT NULL,
    reviewed_by uuid,
    reviewed_at timestamptz,
    review_note varchar(500),
    created_at timestamptz NOT NULL,
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    is_deleted boolean NOT NULL DEFAULT false,
    deleted_at timestamptz,
    deleted_by uuid
);

CREATE TABLE onboarding_invites (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    college_id uuid NOT NULL REFERENCES colleges(id),
    invitee_email varchar(255) NOT NULL,
    invitee_role_code varchar(64) NOT NULL,
    invite_token_hash varchar(255) NOT NULL UNIQUE,
    invite_status varchar(32) NOT NULL,
    expires_at timestamptz NOT NULL,
    accepted_at timestamptz,
    created_at timestamptz NOT NULL,
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    is_deleted boolean NOT NULL DEFAULT false,
    deleted_at timestamptz,
    deleted_by uuid
);

CREATE INDEX idx_colleges_status ON colleges(status);
CREATE INDEX idx_onboarding_requests_status ON onboarding_requests(request_status);
CREATE INDEX idx_onboarding_requests_email ON onboarding_requests(requester_email);
CREATE INDEX idx_onboarding_invites_college_id ON onboarding_invites(college_id);
CREATE INDEX idx_onboarding_invites_status ON onboarding_invites(invite_status);
CREATE INDEX idx_onboarding_invites_expires_at ON onboarding_invites(expires_at);
