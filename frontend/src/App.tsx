import {
  Bell,
  BookOpenCheck,
  Building2,
  CalendarDays,
  LayoutDashboard,
  LogOut,
  ShieldCheck,
  UserRoundCheck
} from "lucide-react";
import { useQuery } from "@tanstack/react-query";
import { FormEvent, useState } from "react";
import { apiRequest } from "./services/api";
import type { ApiEnvelope, AuthResponse, AuthUser } from "./features/auth/authTypes";
import { useAuthStore } from "./store/authStore";

type HealthResponse = {
  success: boolean;
  message: string;
  data: {
    status: string;
    service: string;
    timestamp: string;
  };
};

async function fetchHealth(): Promise<HealthResponse> {
  const response = await fetch("/api/v1/health");

  if (!response.ok) {
    throw new Error("Backend health check failed");
  }

  return response.json();
}

export function App() {
  const { accessToken, refreshToken, user, setSession, clearSession } = useAuthStore();
  const { data, isError, isLoading } = useQuery({
    queryKey: ["health"],
    queryFn: fetchHealth,
    retry: 1
  });

  const statusLabel = isLoading
    ? "Checking"
    : isError
      ? "Offline"
      : data?.data.status ?? "Unknown";

  const meQuery = useQuery({
    queryKey: ["me", accessToken],
    queryFn: async () => {
      const response = await apiRequest<ApiEnvelope<AuthUser>>("/api/v1/auth/me", {
        token: accessToken
      });
      return response.data;
    },
    enabled: Boolean(accessToken)
  });

  if (!accessToken) {
    return <LoginScreen backendStatus={statusLabel} onLogin={setSession} />;
  }

  return (
    <SignedInShell
      backendStatus={statusLabel}
      user={user ?? meQuery.data ?? null}
      refreshToken={refreshToken}
      onLogout={clearSession}
    />
  );
}

function LoginScreen({
  backendStatus,
  onLogin
}: {
  backendStatus: string;
  onLogin: (response: AuthResponse) => void;
}) {
  const [email, setEmail] = useState("admin@campusops.local");
  const [password, setPassword] = useState("Admin@123");
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setIsSubmitting(true);

    try {
      const response = await apiRequest<ApiEnvelope<AuthResponse>>("/api/v1/auth/login", {
        method: "POST",
        body: { email, password, deviceLabel: "web-ui" }
      });
      onLogin(response.data);
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : "Login failed");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <main className="login-page">
      <section className="login-panel">
        <div className="login-copy">
          <div className="product-lockup">
            <div className="product-mark">
              <BookOpenCheck size={28} aria-hidden="true" />
            </div>
            <div>
              <p>CampusOS</p>
              <span>Campus Operations & Placement Intelligence</span>
            </div>
          </div>

          <div className="login-heading">
            <p>Phase 3 Auth</p>
            <h1>Operational command center access</h1>
            <span>Sign in to continue into the role-based workspace.</span>
          </div>

          <div className="signal-row">
            <span>SaaS Multi-tenant</span>
            <span>Role Based Access</span>
            <span>Secure JWT</span>
          </div>
        </div>

        <form className="login-card" onSubmit={handleSubmit}>
          <div>
            <p className="eyebrow">Backend {backendStatus}</p>
            <h2>Sign in</h2>
          </div>

          <label>
            Email
            <input value={email} onChange={(event) => setEmail(event.target.value)} type="email" />
          </label>

          <label>
            Password
            <input
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              type="password"
            />
          </label>

          {error ? <div className="form-error">{error}</div> : null}

          <button className="primary-action" disabled={isSubmitting} type="submit">
            <ShieldCheck size={18} aria-hidden="true" />
            {isSubmitting ? "Signing in" : "Sign in"}
          </button>
        </form>
      </section>
    </main>
  );
}

function SignedInShell({
  backendStatus,
  user,
  refreshToken,
  onLogout
}: {
  backendStatus: string;
  user: AuthUser | null;
  refreshToken: string | null;
  onLogout: () => void;
}) {
  async function handleLogout() {
    if (refreshToken) {
      await apiRequest("/api/v1/auth/logout", {
        method: "POST",
        body: { refreshToken }
      }).catch(() => null);
    }
    onLogout();
  }

  return (
    <main className="dashboard-shell">
      <aside className="sidebar">
        <div className="product-lockup compact">
          <div className="product-mark">
            <BookOpenCheck size={22} aria-hidden="true" />
          </div>
          <div>
            <p>CampusOS</p>
            <span>Placement Intelligence</span>
          </div>
        </div>

        <nav className="nav-list" aria-label="Core modules">
          <span className="active"><LayoutDashboard size={17} /> Dashboard</span>
          <span><CalendarDays size={17} /> Timetable</span>
          <span><UserRoundCheck size={17} /> Attendance</span>
          <span><BookOpenCheck size={17} /> Question Bank</span>
          <span><Building2 size={17} /> Placement</span>
          <span><Bell size={17} /> Notifications</span>
        </nav>

        <div className="user-card">
          <strong>{user?.activeRole ?? "Signed in"}</strong>
          <span>{user?.email ?? "Loading profile"}</span>
        </div>
      </aside>

      <section className="dashboard-main">
        <header className="dashboard-header">
          <div>
            <p className="eyebrow">Backend {backendStatus}</p>
            <h1>Super Admin Dashboard</h1>
          </div>
          <button className="icon-action" onClick={handleLogout} type="button" title="Logout">
            <LogOut size={18} aria-hidden="true" />
            Logout
          </button>
        </header>

        <div className="metric-grid">
          <Metric label="Active Role" value={user?.activeRole ?? "-"} />
          <Metric label="Assigned Roles" value={String(user?.roles.length ?? 0)} />
          <Metric label="Auth State" value="JWT Active" />
          <Metric label="Next Phase" value="Tenant" />
        </div>

        <div className="workspace-grid">
          <section className="workspace-card wide">
            <h2>Phase 3 UI Check</h2>
            <p>Login, token storage, protected API access, and logout are now ready for browser testing.</p>
          </section>
          <section className="workspace-card">
            <h2>Upcoming</h2>
            <ul>
              <li>Tenant onboarding</li>
              <li>College setup</li>
              <li>Dean invitation flow</li>
            </ul>
          </section>
        </div>
      </section>
    </main>
  );
}

function Metric({ label, value }: { label: string; value: string }) {
  return (
    <div className="metric-card">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}
