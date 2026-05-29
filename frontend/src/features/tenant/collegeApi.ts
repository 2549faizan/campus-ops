import { apiRequest } from "../../services/api";
import type { ApiEnvelope } from "../auth/authTypes";
import type { College, CreateCollegePayload, Invite } from "./collegeTypes";

export function listColleges(token: string) {
  return apiRequest<ApiEnvelope<College[]>>("/api/v1/colleges", { token });
}

export function createCollege(token: string, body: CreateCollegePayload) {
  return apiRequest<ApiEnvelope<College>>("/api/v1/colleges", {
    method: "POST",
    token,
    body
  });
}

export function activateCollege(token: string, id: string) {
  return apiRequest<ApiEnvelope<College>>(`/api/v1/colleges/${id}/activate`, {
    method: "POST",
    token
  });
}

export function suspendCollege(token: string, id: string) {
  return apiRequest<ApiEnvelope<College>>(`/api/v1/colleges/${id}/suspend`, {
    method: "POST",
    token
  });
}

export function listInvites(token: string, collegeId: string) {
  return apiRequest<ApiEnvelope<Invite[]>>(`/api/v1/colleges/${collegeId}/invites`, { token });
}

export function createInvite(
  token: string,
  collegeId: string,
  body: { inviteeEmail: string; inviteeRoleCode: "DEAN" | "SUPER_ADMIN" }
) {
  return apiRequest<ApiEnvelope<Invite>>(`/api/v1/colleges/${collegeId}/invites`, {
    method: "POST",
    token,
    body
  });
}
