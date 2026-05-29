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
