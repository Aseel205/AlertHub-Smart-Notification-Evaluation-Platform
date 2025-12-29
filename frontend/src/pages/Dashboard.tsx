import { useEffect, useState } from "react";
import { Zap, BarChart3, RefreshCw, Activity, Clock, CheckCircle2, AlertTriangle } from "lucide-react";
import { DashboardLayout } from "@/components/layout/DashboardLayout";
import { StatCard } from "@/components/ui/stat-card";
import { Button } from "@/components/ui/button";
import { useAuth } from "@/contexts/AuthContext";
import { getActions, getMetrics, triggerScan, Action, Metric } from "@/lib/api";
import { useToast } from "@/hooks/use-toast";

export default function Dashboard() {
  const { user, hasRole } = useAuth();
  const { toast } = useToast();
  const [actions, setActions] = useState<Action[]>([]);
  const [metrics, setMetrics] = useState<Metric[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isScanning, setIsScanning] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setIsLoading(true);
    try {
      const [actionsData, metricsData] = await Promise.all([
        getActions(),
        getMetrics(),
      ]);
      setActions(actionsData || []);
      setMetrics(metricsData || []);
    } catch (error) {
      console.error("Failed to load data:", error);
    } finally {
      setIsLoading(false);
    }
  };

  const handleScan = async () => {
    setIsScanning(true);
    try {
      await triggerScan();
      toast({
        title: "Scan Initiated",
        description: "Manual scan has been triggered successfully.",
      });
    } catch (error) {
      toast({
        title: "Scan Failed",
        description: "Failed to trigger manual scan.",
        variant: "destructive",
      });
    } finally {
      setIsScanning(false);
    }
  };

  const activeActions = actions.filter((a) => a.isEnabled && !a.isDeleted);
  const recentActions = actions.slice(0, 5);

  return (
    <DashboardLayout
      title="Command Center"
      subtitle={`Welcome back, ${user?.username}`}
      actions={
        hasRole("triggerScan") && (
          <Button 
            onClick={handleScan} 
            disabled={isScanning} 
            className="gradient-primary hover:opacity-90"
            size="sm"
          >
            <RefreshCw className={`h-4 w-4 mr-2 ${isScanning ? "animate-spin" : ""}`} />
            TRIGGER SCAN
          </Button>
        )
      }
    >
      <div className="space-y-6">
        {/* Hero Stats */}
        <div className="rounded-xl gradient-dark p-6 border border-border glow-border">
          <div className="flex items-center gap-3 mb-4">
            <AlertTriangle className="h-5 w-5 text-primary" />
            <h2 className="text-sm font-bold text-foreground uppercase tracking-wider">System Overview</h2>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard
              title="Total Actions"
              value={actions.length}
              subtitle="Configured alerts"
              icon={Zap}
              variant="primary"
            />
            <StatCard
              title="Active Actions"
              value={activeActions.length}
              subtitle="Currently enabled"
              icon={CheckCircle2}
              variant="success"
            />
            <StatCard
              title="Total Metrics"
              value={metrics.length}
              subtitle="Tracking conditions"
              icon={BarChart3}
              variant="default"
            />
            <StatCard
              title="Your Roles"
              value={user?.roles.length || 0}
              subtitle="Assigned permissions"
              icon={Activity}
            />
          </div>
        </div>

        {/* Quick Access Cards */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Recent Actions */}
          <div className="rounded-xl border border-border bg-card p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="font-bold text-foreground uppercase tracking-wide text-sm">Recent Actions</h3>
              <Button variant="ghost" size="sm" className="text-primary hover:text-primary/80" asChild>
                <a href="/actions">View all →</a>
              </Button>
            </div>
            {isLoading ? (
              <div className="space-y-3">
                {[...Array(3)].map((_, i) => (
                  <div key={i} className="h-14 rounded-lg bg-muted animate-pulse" />
                ))}
              </div>
            ) : recentActions.length > 0 ? (
              <div className="space-y-2">
                {recentActions.map((action) => (
                  <div
                    key={action.id}
                    className="flex items-center justify-between p-4 rounded-lg bg-muted/50 hover:bg-muted border border-transparent hover:border-border transition-all"
                  >
                    <div className="flex items-center gap-3">
                      <div className={`w-2.5 h-2.5 rounded-full ${action.isEnabled ? "bg-success animate-pulse-soft" : "bg-muted-foreground"}`} />
                      <div>
                        <p className="text-sm font-semibold text-foreground">{action.name}</p>
                        <p className="text-xs text-muted-foreground uppercase tracking-wide">
                          {action.actionType} • {action.runOnDay}
                        </p>
                      </div>
                    </div>
                    <span className="text-xs font-mono text-primary">{action.runOnTime}</span>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-sm text-muted-foreground text-center py-8">No actions configured yet</p>
            )}
          </div>

          {/* Metrics Overview */}
          <div className="rounded-xl border border-border bg-card p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="font-bold text-foreground uppercase tracking-wide text-sm">Metrics Overview</h3>
              <Button variant="ghost" size="sm" className="text-primary hover:text-primary/80" asChild>
                <a href="/metrics">View all →</a>
              </Button>
            </div>
            {isLoading ? (
              <div className="space-y-3">
                {[...Array(3)].map((_, i) => (
                  <div key={i} className="h-14 rounded-lg bg-muted animate-pulse" />
                ))}
              </div>
            ) : metrics.length > 0 ? (
              <div className="space-y-2">
                {metrics.slice(0, 5).map((metric) => (
                  <div
                    key={metric.id}
                    className="flex items-center justify-between p-4 rounded-lg bg-muted/50 hover:bg-muted border border-transparent hover:border-border transition-all"
                  >
                    <div className="flex items-center gap-3">
                      <BarChart3 className="h-4 w-4 text-primary" />
                      <div>
                        <p className="text-sm font-semibold text-foreground">{metric.name}</p>
                        <p className="text-xs text-muted-foreground uppercase tracking-wide">
                          {metric.label.replace(/_/g, " ")}
                        </p>
                      </div>
                    </div>
                    <div className="text-right">
                      <p className="text-sm font-bold text-primary">≥ {metric.threshold}</p>
                      <p className="text-xs text-muted-foreground flex items-center gap-1 justify-end">
                        <Clock className="h-3 w-3" />
                        {metric.timeFrameHours}h
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-sm text-muted-foreground text-center py-8">No metrics configured yet</p>
            )}
          </div>
        </div>

        {/* Permissions */}
        <div className="rounded-xl border border-border bg-card p-6">
          <h3 className="font-bold text-foreground uppercase tracking-wide text-sm mb-4">Your Permissions</h3>
          <div className="flex flex-wrap gap-2">
            {user?.roles.map((role) => (
              <span
                key={role}
                className="inline-flex items-center px-3 py-1.5 rounded-md text-xs font-semibold bg-primary/10 text-primary border border-primary/30 uppercase tracking-wide"
              >
                {role}
              </span>
            ))}
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
}
