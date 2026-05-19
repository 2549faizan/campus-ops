export type AuthUser = {
  userId: string;
  collegeId: string | null;
  email: string;
  activeRole: string;
  roles: string[];
};

export type AuthResponse = AuthUser & {
  accessToken: string;
  refreshToken: string;
};

export type ApiEnvelope<T> = {
  success: boolean;
  message: string;
  data: T;
};
