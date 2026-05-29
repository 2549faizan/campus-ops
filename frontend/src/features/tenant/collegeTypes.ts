export type CollegeStatus = "DRAFT" | "ACTIVE" | "SUSPENDED" | "ARCHIVED";

export type College = {
  id: string;
  collegeName: string;
  collegeCode: string;
  contactEmail: string | null;
  contactPhone: string | null;
  status: CollegeStatus;
  activatedAt: string | null;
  suspendedAt: string | null;
  createdAt: string;
};

export type CreateCollegePayload = {
  collegeName: string;
  collegeCode: string;
  contactEmail: string;
  contactPhone: string;
};

export type InviteStatus = "PENDING" | "ACCEPTED" | "EXPIRED" | "REVOKED";

export type Invite = {
  id: string;
  collegeId: string;
  inviteeEmail: string;
  inviteeRoleCode: "DEAN" | "SUPER_ADMIN";
  inviteStatus: InviteStatus;
  expiresAt: string;
  acceptedAt: string | null;
  createdAt: string;
};
