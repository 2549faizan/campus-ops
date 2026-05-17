import { Activity, Database, Layers3, ShieldCheck } from "lucide-react";
import { useQuery } from "@tanstack/react-query";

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

  return (
    <main className="app-shell">
      <section className="status-panel">
        <div className="brand-row">
          <div className="brand-mark">
            <Layers3 size={26} aria-hidden="true" />
          </div>
          <div>
            <p className="eyebrow">Phase 1 setup</p>
            <h1>Campus Operations</h1>
          </div>
        </div>

        <div className="status-grid">
          <div className="status-item">
            <Activity size={20} aria-hidden="true" />
            <div>
              <span>Backend</span>
              <strong>{statusLabel}</strong>
            </div>
          </div>
          <div className="status-item">
            <Database size={20} aria-hidden="true" />
            <div>
              <span>Database</span>
              <strong>PostgreSQL</strong>
            </div>
          </div>
          <div className="status-item">
            <ShieldCheck size={20} aria-hidden="true" />
            <div>
              <span>Next</span>
              <strong>Core foundation</strong>
            </div>
          </div>
        </div>

        <div className="phase-list" aria-label="Project phases">
          <span className="phase active">1 Setup</span>
          <span className="phase">2 Core</span>
          <span className="phase">3 Auth</span>
          <span className="phase">4 Tenant</span>
          <span className="phase">5 Academic</span>
          <span className="phase">6 Attendance</span>
          <span className="phase">7 Placement</span>
        </div>
      </section>
    </main>
  );
}
