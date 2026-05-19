import { create } from "zustand";
import type { AuthResponse, AuthUser } from "../features/auth/authTypes";

const ACCESS_TOKEN_KEY = "campus_ops_access_token";
const REFRESH_TOKEN_KEY = "campus_ops_refresh_token";

type AuthState = {
  accessToken: string | null;
  refreshToken: string | null;
  user: AuthUser | null;
  setSession: (response: AuthResponse) => void;
  clearSession: () => void;
};

export const useAuthStore = create<AuthState>((set) => ({
  accessToken: localStorage.getItem(ACCESS_TOKEN_KEY),
  refreshToken: localStorage.getItem(REFRESH_TOKEN_KEY),
  user: null,
  setSession: (response) => {
    localStorage.setItem(ACCESS_TOKEN_KEY, response.accessToken);
    localStorage.setItem(REFRESH_TOKEN_KEY, response.refreshToken);
    set({
      accessToken: response.accessToken,
      refreshToken: response.refreshToken,
      user: {
        userId: response.userId,
        collegeId: response.collegeId,
        email: response.email,
        activeRole: response.activeRole,
        roles: response.roles
      }
    });
  },
  clearSession: () => {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    set({ accessToken: null, refreshToken: null, user: null });
  }
}));
