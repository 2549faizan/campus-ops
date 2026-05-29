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
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { FormEvent, useState } from "react";
import { apiRequest } from "./services/api";
import type { ApiEnvelope, AuthResponse, AuthUser } from "./features/auth/authTypes";
import { useAuthStore } from "./store/authStore";
import {
  activateCollege,
  createCollege,
  createInvite,
  listColleges,
  listInvites,
  suspendCollege
} from "./features/tenant/collegeApi";
import type { College, CreateCollegePayload } from "./features/tenant/collegeTypes";
import { COUNTRY_CODES } from "./features/tenant/countryCodes";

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
      accessToken={accessToken}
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
  accessToken,
  refreshToken,
  onLogout
}: {
  backendStatus: string;
  user: AuthUser | null;
  accessToken: string;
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
            <CollegeManager accessToken={accessToken} />
          </section>
          <section className="workspace-card">
            <h2>Phase 4 Progress</h2>
            <ul>
              <li>College APIs connected</li>
              <li>Tenant records visible</li>
              <li>Dean invitation flow next</li>
            </ul>
          </section>
        </div>
      </section>
    </main>
  );
}

function CollegeManager({ accessToken }: { accessToken: string }) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState<CreateCollegePayload>({
    collegeName: "",
    collegeCode: "",
    contactEmail: "",
    contactPhone: ""
  });
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [countryCode, setCountryCode] = useState("+91");

  const collegesQuery = useQuery({
    queryKey: ["colleges"],
    queryFn: async () => {
      const response = await listColleges(accessToken);
      return response.data;
    }
  });

  const refreshColleges = () => queryClient.invalidateQueries({ queryKey: ["colleges"] });

  const createMutation = useMutation({
    mutationFn: async () =>
      createCollege(accessToken, {
        ...form,
        contactPhone: form.contactPhone ? `${countryCode} ${form.contactPhone}` : ""
      }),
    onSuccess: (response) => {
      setForm({ collegeName: "", collegeCode: "", contactEmail: "", contactPhone: "" });
      setError(null);
      setSuccess(`${response.data.collegeName} created successfully.`);
      refreshColleges();
    },
    onError: (mutationError) => {
      setSuccess(null);
      setError(mutationError instanceof Error ? mutationError.message : "Could not create college");
    }
  });

  const activateMutation = useMutation({
    mutationFn: (college: College) => activateCollege(accessToken, college.id),
    onSuccess: refreshColleges
  });

  const suspendMutation = useMutation({
    mutationFn: (college: College) => suspendCollege(accessToken, college.id),
    onSuccess: refreshColleges
  });

  function updateField(field: keyof CreateCollegePayload, value: string) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSuccess(null);
    createMutation.mutate();
  }

  return (
    <div className="college-manager">
      <div className="section-heading">
        <div>
          <h2>College Setup</h2>
          <p>Create and manage tenant colleges.</p>
        </div>
      </div>

      <form className="college-form" onSubmit={handleSubmit}>
        <input
          aria-label="College name required"
          placeholder="College name *"
          value={form.collegeName}
          onChange={(event) => updateField("collegeName", event.target.value)}
          required
        />
        <input
          aria-label="College code required"
          placeholder="Code e.g. ABC_ENG *"
          value={form.collegeCode}
          onChange={(event) => updateField("collegeCode", event.target.value.toUpperCase())}
          required
        />
        <input
          aria-label="Contact email required"
          placeholder="Contact email *"
          type="email"
          value={form.contactEmail}
          onChange={(event) => updateField("contactEmail", event.target.value)}
          required
        />
        <select
          aria-label="Country code"
          value={countryCode}
          onChange={(event) => setCountryCode(event.target.value)}
        >
          {COUNTRY_CODES.map((country) => (
            <option key={`${country.code}-${country.label}`} value={country.code}>
              {country.label}
            </option>
          ))}
        </select>
          <input
            inputMode="numeric"
            maxLength={12}
            pattern="[0-9]{0,12}"
            placeholder="Phone"
            value={form.contactPhone}
            onChange={(event) =>
              updateField("contactPhone", event.target.value.replace(/\D/g, "").slice(0, 12))
            }
          />
        <button className="primary-action" disabled={createMutation.isPending} type="submit">
          {createMutation.isPending ? "Creating" : "Create College"}
        </button>
      </form>

      {success ? <div className="form-success">{success}</div> : null}
      {error ? <div className="form-error">{error}</div> : null}

      <div className="college-table">
        <div className="college-row header">
          <span>College</span>
          <span>Code</span>
          <span>Status</span>
          <span>Action</span>
        </div>
        {collegesQuery.data?.map((college) => (
          <CollegeRow
            accessToken={accessToken}
            activateCollege={() => activateMutation.mutate(college)}
            college={college}
            key={college.id}
            suspendCollege={() => suspendMutation.mutate(college)}
          />
        ))}
        {!collegesQuery.isLoading && collegesQuery.data?.length === 0 ? (
          <div className="empty-state">No colleges created yet.</div>
        ) : null}
      </div>
    </div>
  );
}

function CollegeRow({
  accessToken,
  college,
  activateCollege,
  suspendCollege
}: {
  accessToken: string;
  college: College;
  activateCollege: () => void;
  suspendCollege: () => void;
}) {
  const queryClient = useQueryClient();
  const [inviteEmail, setInviteEmail] = useState("");
  const [inviteRole, setInviteRole] = useState<"DEAN" | "SUPER_ADMIN">("DEAN");
  const [inviteMessage, setInviteMessage] = useState<string | null>(null);

  const invitesQuery = useQuery({
    queryKey: ["college-invites", college.id],
    queryFn: async () => {
      const response = await listInvites(accessToken, college.id);
      return response.data;
    }
  });

  const inviteMutation = useMutation({
    mutationFn: async () =>
      createInvite(accessToken, college.id, {
        inviteeEmail: inviteEmail,
        inviteeRoleCode: inviteRole
      }),
    onSuccess: () => {
      setInviteEmail("");
      setInviteMessage("Invite created successfully.");
      queryClient.invalidateQueries({ queryKey: ["college-invites", college.id] });
    },
    onError: (error) => {
      setInviteMessage(error instanceof Error ? error.message : "Could not create invite");
    }
  });

  function handleInvite(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setInviteMessage(null);
    inviteMutation.mutate();
  }

  return (
    <div className="college-entry">
      <div className="college-row">
        <span>{college.collegeName}</span>
        <span>{college.collegeCode}</span>
        <span className={`status-chip ${college.status.toLowerCase()}`}>{college.status}</span>
        <span className="row-actions">
          <button type="button" onClick={activateCollege}>
            Activate
          </button>
          <button type="button" onClick={suspendCollege}>
            Suspend
          </button>
        </span>
      </div>
      <form className="invite-form" onSubmit={handleInvite}>
        <input
          placeholder="Dean/Admin email"
          type="email"
          value={inviteEmail}
          onChange={(event) => setInviteEmail(event.target.value)}
          required
        />
        <select
          value={inviteRole}
          onChange={(event) => setInviteRole(event.target.value as "DEAN" | "SUPER_ADMIN")}
        >
          <option value="DEAN">Dean</option>
          <option value="SUPER_ADMIN">Admin</option>
        </select>
        <button type="submit" disabled={inviteMutation.isPending}>
          {inviteMutation.isPending ? "Inviting" : "Invite"}
        </button>
        <span className="invite-summary">
          {invitesQuery.data?.length ? `${invitesQuery.data.length} invite(s)` : "No invites"}
        </span>
      </form>
      {inviteMessage ? <div className="inline-message">{inviteMessage}</div> : null}
    </div>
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
